package org.rsmod.content.skills.construction

import dev.openrune.ServerCacheManager
import dev.openrune.rscm.RSCM.asRSCM
import dev.openrune.rscm.RSCMType
import jakarta.inject.Inject
import jakarta.inject.Singleton
import kotlin.random.Random
import org.rsmod.api.player.output.mes
import org.rsmod.api.repo.npc.NpcRepository
import org.rsmod.game.entity.Npc
import org.rsmod.game.entity.Player
import org.rsmod.map.CoordGrid

/**
 * The games room's games that stand up as npcs: the attack stone, the hangman and the jester,
 * and the treasure fairy hiding somewhere in the house. Each player plays alone, as visitors
 * can't come in yet. https://oldschool.runescape.wiki/w/Games_room
 */
@Singleton
class GamesRoom @Inject constructor(private val houses: Houses, private val npcRepo: NpcRepository) :
    HouseListener {
    /** A game standing on [spot] of [owner]'s house. */
    internal sealed class Game(val owner: Player, val spot: FurnitureSpot?, val npc: Npc)

    internal class Stone(owner: Player, spot: FurnitureSpot, npc: Npc, val tier: String, val hitpoints: Int) :
        Game(owner, spot, npc) {
        var damage = 0
        var destroyed = false
    }

    internal class Hangman(owner: Player, spot: FurnitureSpot, npc: Npc) : Game(owner, spot, npc) {
        var word = ""
        val guessed = mutableSetOf<Char>()
        var wrong = 0

        val won: Boolean
            get() = word.all { it in guessed }

        val lost: Boolean
            get() = wrong >= HANGMAN_FORMS - 1

        fun shown(): String = word.map { if (it in guessed) it else '_' }.joinToString(" ")
    }

    internal class Jester(owner: Player, npc: Npc) : Game(owner, null, npc) {
        var emote: String? = null
        var copied = false
        var score = 0
        var wait = 0
    }

    internal class Fairy(owner: Player, npc: Npc) : Game(owner, null, npc) {
        var last: Int? = null
    }

    private val games = mutableListOf<Game>()

    init {
        houses.listeners += this
    }

    internal inline fun <reified T : Game> of(player: Player): T? =
        games.firstOrNull { it.owner == player && it is T } as T?

    internal fun gameOf(npc: Npc): Game? = games.firstOrNull { it.npc === npc }

    /** Stands [npcName] up on [coords] as a new game of [owner]'s, hiding [spot]'s furniture. */
    internal fun spawn(owner: Player, spot: FurnitureSpot?, npcName: String, coords: CoordGrid): Npc? {
        val type = ServerCacheManager.getNpc(npcName.asRSCM(RSCMType.NPC)) ?: return null
        spot?.let { houses.hideFurniture(owner, it) }
        val npc = Npc(type, coords)
        npcRepo.add(npc, Int.MAX_VALUE)
        npc.respawns = false
        return npc
    }

    internal fun add(game: Game) {
        games += game
    }

    /** Ends [game], putting its furniture back. */
    internal fun end(game: Game) {
        games.remove(game)
        despawn(game.npc)
        game.spot?.let { houses.showFurniture(game.owner, it) }
    }

    internal fun startWord(game: Hangman) {
        game.word = WORDS.random()
        game.guessed.clear()
        game.wrong = 0
        transmog(game.npc, hangmanForm(0))
    }

    internal fun transmog(npc: Npc, name: String) {
        val type = ServerCacheManager.getNpc(name.asRSCM(RSCMType.NPC)) ?: return
        npc.transmog(type, Int.MAX_VALUE)
    }

    /** Has every jester show its next emote once the last one has had time to be copied. */
    internal fun tick() {
        for (game in games.filterIsInstance<Jester>()) {
            if (--game.wait > 0) {
                continue
            }
            if (game.emote != null && !game.copied) {
                // UNVERIFIED: wording.
                game.owner.mes("You didn't copy the jester in time.")
            }
            val emote = JESTER_EMOTES.random()
            game.emote = emote
            game.copied = false
            game.wait = JESTER_TICKS
            game.npc.anim(emote)
        }
    }

    override fun built(player: Player) {
        val gone = games.filter { it.owner == player }
        games.removeAll(gone)
        gone.forEach { despawn(it.npc) }
    }

    override fun left(player: Player) = built(player)

    private fun despawn(npc: Npc) {
        if (npc.isSlotAssigned) {
            npcRepo.del(npc, Int.MAX_VALUE)
        }
    }

    internal companion object {
        const val GAME_SLOT = 2
        const val STONE_SLOT = 5

        /** The hangman's forms, from no armour to the whole suit that loses the game. */
        const val HANGMAN_FORMS = 10

        fun hangmanForm(wrong: Int): String = "npc.poh_hangman_armour${wrong + 1}"

        /** Ten copied emotes win a game of Mimic-the-Jester. */
        const val JESTER_WINS = 10

        /** UNVERIFIED: how long the jester waits between emotes. */
        private const val JESTER_TICKS = 8

        /**
         * The stone's 32 looks as it breaks, from whole to almost gone: its three digits count
         * the pieces knocked off each part.
         */
        val STONE_FORMS: List<String> =
            (0..1).flatMap { a -> (0..3).flatMap { b -> (0..3).map { c -> "$a$b$c" } } }

        /** The look of a stone that has taken [damage] of its [hitpoints]. */
        fun stoneForm(tier: String, damage: Int, hitpoints: Int): String {
            val index = (STONE_FORMS.size * damage / hitpoints).coerceIn(0, STONE_FORMS.lastIndex)
            return "npc.poh_tbt_${tier}_${STONE_FORMS[index]}"
        }

        /** The default emotes the jester performs. */
        val JESTER_EMOTES: List<String> =
            listOf(
                "seq.emote_yes",
                "seq.emote_no",
                "seq.emote_bow",
                "seq.emote_angry",
                "seq.emote_think",
                "seq.emote_wave",
                "seq.emote_shrug",
                "seq.emote_cheer",
                "seq.emote_beckon",
                "seq.emote_laugh",
                "seq.emote_jump_with_joy",
                "seq.emote_yawn",
                "seq.emote_dance",
                "seq.emote_cry",
                "seq.emote_blow_kiss",
                "seq.emote_panic",
            )

        /** Every word the hangman game picks from. https://oldschool.runescape.wiki/w/Hangman */
        val WORDS: List<String> =
            """
            ABYSSAL ADAMANTITE ALKHARID ARDOUGNE ASGARNIA AVANTOE BANSHEE BARROWS BASILISK BLOODVELD
            BOBTHECAT BRIMHAVEN BURTHORPE CADANTINE CAMELOT CANIFIS CATHERBY CHAOSDRUID CHAOSDWARF
            CHOMPYBIRD COCKATRICE CRANDOR DAGANNOTH DORGESHUUN DRAGON DRAYNOR DUSTDEVIL DWARFWEED
            EDGEVILLE ENTRANA FALADOR FELDIP FIREGIANT FREMENNIK GARGOYLE GOBLIN GRANDTREE GUAMLEAF
            GUTANOTH GUTHIX HELLHOUND HIGHWAYMAN HILLGIANT HOBGOBLIN ICEGIANT ICEQUEEN ICETROLL
            ICEWARRIOR ICEWOLF IRITLEAF ISAFDAR JOGRE KALPHITE KANDARIN KARAMJA KELDAGRIM KHAZARD
            KWUARM LANTADYME LLETYA LUMBRIDGE MARRENTILL MENAPHOS MISTHALIN MITHRIL MORTTON MORYTANIA
            MOSSGIANT NECHRYAEL NIGHTSHADE PALADIN PHASMATYS PORTSARIM PRIFDDINAS PYREFIEND RANARRWEED
            RELLEKKA RIMMINGTON RUNESCAPE RUNITE SARADOMIN SKELETON SNAPDRAGON SNAPEGRASS SOPHANEM
            SOULLESS SPIRITTREE TARROMIN TAVERLEY TERRORBIRD TIRANNWN TOADFLAX TORSTOL UGTHANKI UNICORN
            VARROCK YANILLE ZAMORAK
            """
                .split(Regex("\\s+"))
                .filter { it.isNotEmpty() }

        /** A random tile somewhere in [rooms]' middles, for the treasure fairy to hide on. */
        fun hidingPlace(rooms: List<CoordGrid>): CoordGrid? =
            rooms.randomOrNull()?.translate(Random.nextInt(-1, 2), Random.nextInt(-1, 2))
    }
}
