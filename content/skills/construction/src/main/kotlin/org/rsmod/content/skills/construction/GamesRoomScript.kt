package org.rsmod.content.skills.construction

import dev.openrune.rscm.RSCM.asRSCM
import dev.openrune.rscm.RSCMType
import dev.openrune.util.Wearpos
import jakarta.inject.Inject
import kotlin.math.abs
import kotlin.math.max
import kotlin.random.Random
import org.rsmod.api.combat.commons.ranged.RangedAmmunition
import org.rsmod.api.combat.commons.styles.AttackStyle
import org.rsmod.api.combat.manager.PlayerAttackManager
import org.rsmod.api.combat.weapon.styles.AttackStyles
import org.rsmod.api.game.process.GameLifecycle
import org.rsmod.api.player.events.PlayerEmoteEvent
import org.rsmod.api.player.hit.modifier.NoopPlayerHitModifier
import org.rsmod.api.player.hit.queueHit
import org.rsmod.api.player.output.mes
import org.rsmod.api.player.protect.ProtectedAccess
import org.rsmod.api.player.quiver
import org.rsmod.api.player.righthand
import org.rsmod.api.player.vars.intVarp
import org.rsmod.api.repo.loc.LocRepository
import org.rsmod.api.script.onEvent
import org.rsmod.api.script.onOpHeld1
import org.rsmod.api.script.onOpLoc1
import org.rsmod.api.script.onOpLocU
import org.rsmod.api.script.onOpNpc1
import org.rsmod.api.script.onOpNpc3
import org.rsmod.events.EventBus
import org.rsmod.game.entity.Npc
import org.rsmod.game.entity.Player
import org.rsmod.game.hit.HitType
import org.rsmod.game.loc.BoundLocInfo
import org.rsmod.game.type.getOrNull
import org.rsmod.map.CoordGrid
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

/** Coins kept in the games room's prize chest. */
internal var Player.housePrizes by intVarp("varp.poh_prize_chest")

/**
 * The games room. Players play the ranging games, smash the attack stone, guess the hangman's word,
 * mimic the jester, hunt the treasure fairy, and keep coins in the prize chest. The elemental
 * balance needs a second player, and visitors can't come in yet.
 * https://oldschool.runescape.wiki/w/Games_room
 */
class GamesRoomScript
@Inject
constructor(
    private val houses: Houses,
    private val games: GamesRoom,
    private val locRepo: LocRepository,
    private val attacks: PlayerAttackManager,
    private val styles: AttackStyles,
    private val eventBus: EventBus,
) : PluginScript() {
    override fun ScriptContext.startup() {
        for (chest in PRIZE_CHESTS) {
            onOpLoc1(chest.closed) { openPrizes(it.loc, chest) }
            onOpLocU(chest.closed, COINS) { addPrizes(chest) }
            onOpLocU(chest.open, COINS) { addPrizes(chest) }
        }
        for (game in RANGING_GAMES) {
            onOpLoc1(game.loc) { playRanging(game) }
        }
        for (tier in STONES) {
            onOpLoc1("loc.poh_tbt_${tier}_new") { setUpStone(it.loc, tier) }
            for (form in GamesRoom.STONE_FORMS) {
                onOpNpc1("npc.poh_tbt_${tier}_$form") { hitStone(it.npc) }
            }
        }
        for (orb in 1..3) {
            onOpLoc1("loc.poh_elemental_orb_$orb") {
                // UNVERIFIED: wording; OSRS needs two players for the elemental balance.
                mes("You need another player to play elemental balance with.")
            }
        }
        onOpLoc1("loc.poh_hangman_chest") { startHangman(it.loc) }
        for (wrong in 0 until GamesRoom.HANGMAN_FORMS) {
            onOpNpc1(GamesRoom.hangmanForm(wrong)) { guess(it.npc) }
            onOpNpc3(GamesRoom.hangmanForm(wrong)) { banish(it.npc) }
        }
        onOpLoc1("loc.poh_mime_jester") { startJester(it.loc) }
        onOpNpc1(JESTER) { banish(it.npc) }
        onEvent<PlayerEmoteEvent> { copyJester(player, seq.id) }
        onEvent<GameLifecycle.LateCycle> { games.tick() }
        onOpLoc1("loc.poh_fairy_house") { startHunt() }
        onOpLoc1("loc.poh_fairy_house_open") { startHunt() }
        onOpHeld1(STONE) { feelStone() }
    }

    private suspend fun ProtectedAccess.openPrizes(loc: BoundLocInfo, chest: PrizeChest) {
        arriveDelay()
        anim("seq.human_openchest")
        locRepo.change(loc, chest.open, Int.MAX_VALUE)
        delay(1)
        val coins = player.housePrizes
        if (coins <= 0) {
            // UNVERIFIED: wording.
            mes("The prize chest is empty.")
        } else {
            val take = choice2("Take the $coins coins.", true, "Leave them.", false) ?: false
            if (take) {
                if (invAdd(inv, COINS, coins).failure) {
                    mes("You don't have enough inventory space.")
                } else {
                    player.housePrizes = 0
                }
            }
        }
        locRepo.change(loc, chest.closed, Int.MAX_VALUE)
    }

    private suspend fun ProtectedAccess.addPrizes(chest: PrizeChest) {
        arriveDelay()
        val room = chest.limit - player.housePrizes
        if (room <= 0) {
            // UNVERIFIED: wording.
            mes("The prize chest can't hold any more coins.")
            return
        }
        val wanted = countDialog("How many coins would you like to put in the chest?")
        val count = minOf(wanted, inv.count(COINS), room)
        if (count <= 0 || invDel(inv, COINS, count).failure) {
            return
        }
        player.housePrizes += count
        mes("You put $count coins in the prize chest.")
    }

    /**
     * Ten throws at the hoop, dartboard or archery target. Each scores by a roll on the Ranged
     * level and gives Ranged experience; darts and arrows are used up whether they score or not.
     */
    private suspend fun ProtectedAccess.playRanging(game: RangingGame) {
        arriveDelay()
        var score = 0
        repeat(THROWS) { throw_ ->
            if (!useAmmo(game, first = throw_ == 0)) {
                return@repeat
            }
            anim(game.anim)
            delay(THROW_TICKS)
            if (statRandom("stat.ranged", game.low, game.high, invisibleBoost = 0)) {
                score++
                statAdvance("stat.ranged", game.xp)
            }
        }
        // UNVERIFIED: the scoreboard shows players' scores; here the game ends with a message.
        mes("You scored $score out of $THROWS.")
    }

    /** Uses up the throw's dart or arrow. False, with a message, when the player has none. */
    private fun ProtectedAccess.useAmmo(game: RangingGame, first: Boolean): Boolean {
        when (game.ammo) {
            Ammo.None -> return true
            Ammo.Thrown -> {
                val weapon = getOrNull(player.righthand)
                if (weapon == null || !weapon.isCategoryType("category.throwing_weapon")) {
                    if (first) {
                        // UNVERIFIED: wording.
                        mes("You need to wield darts, throwing knives or throwing axes to play darts.")
                    }
                    return false
                }
                RangedAmmunition.detractAmmo(player, Wearpos.RightHand, weapon, 1, eventBus)
                return true
            }
            Ammo.Bow -> {
                val weapon = getOrNull(player.righthand)
                val bow =
                    weapon != null &&
                        (weapon.isCategoryType("category.bow") || weapon.isCategoryType("category.crossbow"))
                if (!bow) {
                    if (first) {
                        // UNVERIFIED: wording.
                        mes("You need to wield a bow or crossbow to shoot at the target.")
                    }
                    return false
                }
                val ammo = getOrNull(player.quiver)
                if (!RangedAmmunition.attemptAmmoUsage(player, weapon, ammo) || ammo == null) {
                    return false
                }
                RangedAmmunition.detractAmmo(player, Wearpos.Quiver, ammo, 1, eventBus)
                return true
            }
        }
    }

    private suspend fun ProtectedAccess.setUpStone(loc: BoundLocInfo, tier: String) {
        arriveDelay()
        if (houses.inBuildMode(player)) {
            return
        }
        val position = houses.positionOf(player, loc.coords) ?: return
        val spot = FurnitureSpot(position, GamesRoom.STONE_SLOT)
        if (games.of<GamesRoom.Stone>(player) != null) {
            return
        }
        val npc = games.spawn(player, spot, "npc.poh_tbt_${tier}_000", loc.coords) ?: return
        games.add(GamesRoom.Stone(player, spot, npc, tier, max(1, npc.baseHitpointsLvl)))
    }

    /**
     * A melee hit on the stone, which doesn't fight back. The stone takes up to the player's max
     * hit, gives a fortieth of the usual experience in the skill of their attack style, and may
     * chip and hit them back. https://oldschool.runescape.wiki/w/Clay_attack_stone
     */
    private suspend fun ProtectedAccess.hitStone(npc: Npc) {
        val stone = games.gameOf(npc) as? GamesRoom.Stone ?: return
        if (stone.owner != player || stone.destroyed) {
            return
        }
        anim("seq.human_unarmedpunch")
        val damage = attacks.rollMeleeMaxHit(player, npc, null, null, 1.0)
        stone.damage += damage
        val skill = styleSkill(styles.get(player))
        statAdvance(skill, damage * COMBAT_XP_PER_DAMAGE * STONE_XP_SHARE)
        // UNVERIFIED: how often the stone chips and how hard the chip hits.
        if (Random.nextInt(CHIP_CHANCE) == 0) {
            player.queueHit(
                delay = 1,
                type = HitType.Typeless,
                damage = Random.nextInt(1, 3),
                modifier = NoopPlayerHitModifier,
            )
            mes("A chip of stone flies off and hits you!")
        }
        if (stone.damage >= stone.hitpoints) {
            stone.destroyed = true
            games.transmog(npc, "npc.poh_tbt_${stone.tier}_destroyed")
            // UNVERIFIED: wording.
            mes("You smash the stone to pieces!")
            delay(STONE_RESET_TICKS)
            games.end(stone)
            return
        }
        games.transmog(npc, GamesRoom.stoneForm(stone.tier, stone.damage, stone.hitpoints))
        delay(2)
    }

    private fun styleSkill(style: AttackStyle?): String =
        when (style) {
            AttackStyle.AggressiveMelee -> "stat.strength"
            AttackStyle.DefensiveMelee -> "stat.defence"
            else -> "stat.attack"
        }

    private suspend fun ProtectedAccess.startHangman(loc: BoundLocInfo) {
        arriveDelay()
        if (houses.inBuildMode(player) || games.of<GamesRoom.Hangman>(player) != null) {
            return
        }
        val position = houses.positionOf(player, loc.coords) ?: return
        val spot = FurnitureSpot(position, GamesRoom.GAME_SLOT)
        val npc = games.spawn(player, spot, GamesRoom.hangmanForm(0), loc.coords) ?: return
        val game = GamesRoom.Hangman(player, spot, npc)
        games.add(game)
        games.startWord(game)
        mes("Guess the word: ${game.shown()}")
    }

    /**
     * A guess at the hangman's word: one letter, or up to five of the letters left, all of which
     * must be in the word for any to show. A wrong guess adds a piece of armour to the hangman.
     */
    private suspend fun ProtectedAccess.guess(npc: Npc) {
        val game = games.gameOf(npc) as? GamesRoom.Hangman ?: return
        if (game.owner != player) {
            return
        }
        if (game.won || game.lost) {
            games.startWord(game)
            mes("Guess the word: ${game.shown()}")
            return
        }
        val input = stringDialog("Guess a letter, or up to five letters:").uppercase().filter(Char::isLetter)
        val letters = input.toSet().filter { it !in game.guessed }
        if (letters.isEmpty() || letters.size > MAX_GUESS) {
            return
        }
        if (letters.all { it in game.word }) {
            game.guessed += letters
        } else {
            game.wrong++
            npc.anim("seq.hangman_hangs")
            games.transmog(npc, GamesRoom.hangmanForm(game.wrong))
        }
        when {
            game.won -> mes("You guessed the word: ${game.word}!")
            game.lost -> mes("The hangman is fully armoured. The word was ${game.word}.")
            else -> mes(game.shown())
        }
    }

    private fun ProtectedAccess.banish(npc: Npc) {
        val game = games.gameOf(npc) ?: return
        if (game.owner == player) {
            games.end(game)
        }
    }

    private suspend fun ProtectedAccess.startJester(loc: BoundLocInfo) {
        arriveDelay()
        if (houses.inBuildMode(player) || games.of<GamesRoom.Jester>(player) != null) {
            return
        }
        val npc = games.spawn(player, null, JESTER, loc.coords) ?: return
        games.add(GamesRoom.Jester(player, npc).apply { wait = 2 })
        // UNVERIFIED: wording.
        mes("Copy the jester's emotes. Ten right in a row wins!")
    }

    private fun copyJester(player: Player, seq: Int) {
        val game = games.of<GamesRoom.Jester>(player) ?: return
        val emote = game.emote ?: return
        if (game.copied) {
            return
        }
        val copied = seq == emote.asRSCM(RSCMType.SEQ) || seq == "${emote}_loop".asRSCM(RSCMType.SEQ)
        game.copied = true
        if (!copied) {
            game.score = 0
            player.mesWrong()
            return
        }
        game.score++
        if (game.score >= GamesRoom.JESTER_WINS) {
            // UNVERIFIED: wording.
            player.mesTo("You copied ten of the jester's emotes. You win!")
            games.end(game)
            return
        }
        player.mesTo("That's ${game.score}!")
    }

    private fun Player.mesWrong() = mesTo("That's not what the jester did!")

    private fun Player.mesTo(text: String) = mes(text)

    private suspend fun ProtectedAccess.startHunt() {
        arriveDelay()
        if (houses.inBuildMode(player) || games.of<GamesRoom.Fairy>(player) != null) {
            mes("The treasure fairy is already hiding somewhere in your house.")
            return
        }
        val house = houses.house(player) ?: return
        val level = player.coords.level
        val rooms =
            house.layout.rooms
                .map { houses.roomCentre(house, it.position) }
                .filter { it.level == level && distance(it, player.coords) > HOT }
        val spot = GamesRoom.hidingPlace(rooms) ?: return
        val npc = games.spawn(player, null, FAIRY, spot) ?: return
        games.add(GamesRoom.Fairy(player, npc))
        if (inv.count(STONE) == 0) {
            invAdd(inv, STONE, 1)
        }
        // UNVERIFIED: wording.
        mes("The treasure fairy flies off to hide. Feel the stone to find her.")
    }

    /** Tells the player whether they're nearer the fairy than when they last felt the stone. */
    private suspend fun ProtectedAccess.feelStone() {
        val game = games.of<GamesRoom.Fairy>(player)
        if (game == null || !houses.isInside(player)) {
            // UNVERIFIED: wording, and the stone going when no hunt is on.
            mes("The stone is cold and lifeless.")
            invDel(inv, STONE, inv.count(STONE))
            return
        }
        val distance = distance(player.coords, game.npc.coords)
        if (distance <= FOUND) {
            mes("You've found the treasure fairy!")
            games.end(game)
            invDel(inv, STONE, inv.count(STONE))
            return
        }
        val last = game.last
        game.last = distance
        // UNVERIFIED: wording.
        when {
            distance <= HOT -> mes("The stone is hot!")
            last == null -> mes("The stone is cold.")
            distance < last -> mes("The stone is getting warmer.")
            distance > last -> mes("The stone is getting colder.")
            else -> mes("The stone feels the same as before.")
        }
    }

    private fun distance(a: CoordGrid, b: CoordGrid): Int =
        if (a.level != b.level) Int.MAX_VALUE else max(abs(a.x - b.x), abs(a.z - b.z))

    internal class PrizeChest(val closed: String, val open: String, val limit: Int)

    internal enum class Ammo {
        None,
        Thrown,
        Bow,
    }

    /**
     * A ranging game: what the player throws or shoots with, the low and high chances (out of
     * 256) of scoring at level 1 and 99 Ranged, and the experience for each score.
     */
    internal class RangingGame(
        val loc: String,
        val anim: String,
        val ammo: Ammo,
        val low: Int,
        val high: Int,
        val xp: Double,
    )

    internal companion object {
        const val COINS = "obj.coins"
        const val STONE = "obj.poh_treasure_hunt_stone"
        const val JESTER = "npc.poh_mimic"
        const val FAIRY = "npc.poh_treasure_hunt_fairy"

        private const val THROWS = 10
        private const val THROW_TICKS = 3
        private const val MAX_GUESS = 5
        private const val FOUND = 1
        private const val HOT = 3

        private const val COMBAT_XP_PER_DAMAGE = 4.0
        private const val STONE_XP_SHARE = 0.025

        /** UNVERIFIED. */
        private const val CHIP_CHANCE = 8

        private const val STONE_RESET_TICKS = 3

        val STONES = listOf("clay", "limestone", "marble")

        /** The prize chests and the coins each holds. https://oldschool.runescape.wiki/w/Games_room */
        val PRIZE_CHESTS: List<PrizeChest> =
            listOf(
                PrizeChest("loc.poh_prize_chest_oak_closed", "loc.poh_prize_chest_oak_open", 20_000),
                PrizeChest("loc.poh_prize_chest_teak_closed", "loc.poh_prize_chest_teak_open", 50_000),
                PrizeChest("loc.poh_prize_chest_mag_closed", "loc.poh_prize_chest_mag_open", 100_000),
            )

        /** Scoring chances fitted to the OSRS wiki's charts of Jagex's rates. */
        val RANGING_GAMES: List<RangingGame> =
            listOf(
                RangingGame("loc.poh_stick+hoop1", "seq.human_throw_hoop1", Ammo.None, 75, 241, 2.5),
                RangingGame("loc.poh_dartboard2", "seq.human_throw_dart1", Ammo.Thrown, 75, 241, 7.5),
                RangingGame("loc.poh_archery_target1", "seq.human_throw_arrow1", Ammo.Bow, 150, 240, 10.0),
            )
    }
}
