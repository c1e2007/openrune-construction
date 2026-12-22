package org.rsmod.content.skills.construction

import dev.openrune.ServerCacheManager
import dev.openrune.rscm.RSCM.asRSCM
import dev.openrune.rscm.RSCMType
import jakarta.inject.Inject
import jakarta.inject.Singleton
import kotlin.random.Random
import org.rsmod.api.combat.commons.CombatEffects
import org.rsmod.api.player.hit.modifier.NoopPlayerHitModifier
import org.rsmod.api.player.hit.queueHit
import org.rsmod.api.player.output.mes
import org.rsmod.api.player.stat.agilityLvl
import org.rsmod.api.player.stat.statSub
import org.rsmod.api.repo.npc.NpcRepository
import org.rsmod.game.entity.Npc
import org.rsmod.game.entity.Player
import org.rsmod.game.hit.HitType
import org.rsmod.map.CoordGrid

/**
 * Challenge mode, which the owner sets with the throne room lever. While it is on, every guard and
 * treasure room guardian built in the house stands up as a monster that attacks the player, and
 * dungeon traps go off when stepped on. Guards give no experience when killed and stay dead until
 * challenge mode is set again. https://oldschool.runescape.wiki/w/Dungeon_(Construction)
 */
@Singleton
class HouseDungeon @Inject constructor(private val houses: Houses, private val npcRepo: NpcRepository) :
    HouseListener {
    internal class Guard(val spot: FurnitureSpot, val npc: Npc, val guardian: Boolean)

    internal class Challenge(val guards: List<Guard>, val traps: Map<CoordGrid, Trap>) {
        var last: CoordGrid? = null
    }

    private val challenges = mutableMapOf<Player, Challenge>()

    init {
        houses.listeners += this
    }

    internal fun isOn(player: Player): Boolean = player in challenges

    /** Turns challenge mode on in [player]'s house. False when they aren't in it. */
    internal fun start(player: Player): Boolean {
        val house = houses.house(player) ?: return false
        if (player in challenges || house.buildMode) {
            return false
        }
        val guards = mutableListOf<Guard>()
        val traps = mutableMapOf<CoordGrid, Trap>()
        for ((spot, option) in house.layout.furniture) {
            val room = house.layout.room(spot.position) ?: continue
            val locs = FurnitureCatalog.option(room.type, spot.slot, option)?.locs?.values.orEmpty()
            val coords = house.hotspots[spot]?.firstOrNull()?.coords ?: continue
            for (loc in locs) {
                GUARDS[loc]?.let { npc ->
                    val guard = spawn(npc, coords) ?: return@let
                    houses.hideFurniture(player, spot)
                    guards += Guard(spot, guard, room.type == HouseRoomType.TreasureRoom)
                }
                Trap.of(loc)?.let { traps[coords] = it }
            }
        }
        challenges[player] = Challenge(guards, traps)
        player.softTimer(DUNGEON_TIMER, 1)
        return true
    }

    /** Turns challenge mode off, putting the guards back as furniture. */
    internal fun stop(player: Player) {
        val challenge = challenges.remove(player) ?: return
        player.clearSoftTimer(DUNGEON_TIMER)
        for (guard in challenge.guards) {
            despawn(guard.npc)
            houses.showFurniture(player, guard.spot)
        }
    }

    /**
     * Whether a treasure chest in the room at [position] may be opened: the room's guardian, if
     * one is built, has to have been killed in challenge mode.
     */
    internal fun guardianDefeated(player: Player, position: Int): Boolean {
        val house = houses.house(player) ?: return false
        val room = house.layout.room(position) ?: return false
        val spot = FurnitureSpot(position, GUARDIAN_SLOT)
        val option = house.layout.furniture[spot] ?: return true
        val built = FurnitureCatalog.option(room.type, spot.slot, option)?.locs?.values.orEmpty()
        if (built.none { it in GUARDS }) {
            return true
        }
        val guardian = challenges[player]?.guards?.firstOrNull { it.spot == spot } ?: return false
        return !guardian.npc.isSlotAssigned
    }

    /** Sets off any trap [player] has just stepped onto. Called every tick in challenge mode. */
    internal fun step(player: Player) {
        val challenge = challenges[player] ?: return
        if (!houses.isInside(player)) {
            stop(player)
            return
        }
        player.softTimer(DUNGEON_TIMER, 1)
        val from = challenge.last
        val coords = player.coords
        challenge.last = coords
        if (coords == from) {
            return
        }
        val trap = challenge.traps[coords] ?: return
        // UNVERIFIED: how often a trap fails to go off and how Agility helps to dodge one; OSRS
        // only says that either can happen.
        if (Random.nextInt(4) == 0 || Random.nextInt(200) < player.agilityLvl) {
            player.mes("You avoid the trap.")
            return
        }
        spring(player, trap, from)
    }

    private fun spring(player: Player, trap: Trap, from: CoordGrid?) {
        when (trap) {
            Trap.Spike -> {
                // UNVERIFIED: the spike trap's damage.
                hit(player, Random.nextInt(1, 6))
                player.mes("You are hit by a spike trap!")
                from?.let { houses.moveTo(player, it) }
            }
            Trap.Man -> {
                hit(player, Random.nextInt(9, 13))
                player.mes("You are caught by a man trap!")
            }
            Trap.Vine -> {
                player.mes("You are caught in a tangle vine!")
                CombatEffects.freeze(player, VINE_TICKS)
            }
            Trap.Marble -> {
                // UNVERIFIED: how far the marble trap lowers Agility.
                player.statSub("stat.agility", 3, 0)
                player.mes("You slip on the marble trap and feel less agile.")
            }
            Trap.Teleport -> {
                val house = houses.house(player) ?: return
                val oubliette = house.layout.rooms.firstOrNull { it.type == HouseRoomType.Oubliette }
                if (oubliette == null) {
                    // UNVERIFIED: what a teleport trap does with no oubliette to send to.
                    player.mes("The teleport trap fizzles.")
                    return
                }
                player.mes("You are teleported by a trap!")
                houses.moveTo(player, houses.roomCentre(house, oubliette.position))
            }
        }
    }

    private fun hit(player: Player, damage: Int) {
        player.queueHit(delay = 1, type = HitType.Typeless, damage = damage, modifier = NoopPlayerHitModifier)
    }

    override fun built(player: Player) {
        // A rebuilt house starts with challenge mode off; its old guards went with the old copy.
        val challenge = challenges.remove(player) ?: return
        player.clearSoftTimer(DUNGEON_TIMER)
        challenge.guards.forEach { despawn(it.npc) }
    }

    override fun left(player: Player) = built(player)

    private fun spawn(npc: String, coords: CoordGrid): Npc? {
        val type = ServerCacheManager.getNpc(npc.asRSCM(RSCMType.NPC)) ?: return null
        val guard = Npc(type, coords)
        npcRepo.add(guard, Int.MAX_VALUE)
        // A permanent spawn is made to respawn, but a killed guard stays dead.
        guard.respawns = false
        // Dungeon monsters give no experience.
        guard.combatXpMultiplier = 0
        ServerCacheManager.getHunt(AGGRESSIVE_MELEE)?.let(guard::setHuntMode)
        guard.setHunt(HUNT_RANGE)
        return guard
    }

    private fun despawn(npc: Npc) {
        if (npc.isSlotAssigned) {
            npcRepo.del(npc, Int.MAX_VALUE)
        }
    }

    internal enum class Trap(val loc: String) {
        Spike("loc.poh_trap_1"),
        Man("loc.poh_trap_2"),
        Vine("loc.poh_trap_3"),
        Marble("loc.poh_trap_4"),
        Teleport("loc.poh_trap_5");

        companion object {
            fun of(loc: String): Trap? = entries.firstOrNull { it.loc == loc }
        }
    }

    internal companion object {
        const val DUNGEON_TIMER = "timer.poh_dungeon"

        /** The treasure room's monster space. */
        const val GUARDIAN_SLOT = 2

        private const val AGGRESSIVE_MELEE = 6

        /** UNVERIFIED: how far a guard looks for players; OSRS says it attacks players in the room. */
        private const val HUNT_RANGE = 5

        /** The tangle vine holds its victim for about five seconds. */
        private const val VINE_TICKS = 8

        /** Each guard loc and the monster it becomes in challenge mode. */
        val GUARDS: Map<String, String> =
            listOf(
                    "poh_skeleton",
                    "poh_guarddog",
                    "poh_hobgoblin",
                    "poh_babyreddragon",
                    "poh_giantspider",
                    "poh_troll",
                    "poh_hellhound",
                    "poh_oub_monster1",
                    "poh_demon",
                    "poh_kalphite_soldier",
                    "poh_tok_xil",
                    "poh_dagganoth",
                    "poh_steel_dragon",
                    "poh_rune_dragon",
                )
                .associate { "loc.$it" to "npc.$it" }
    }
}
