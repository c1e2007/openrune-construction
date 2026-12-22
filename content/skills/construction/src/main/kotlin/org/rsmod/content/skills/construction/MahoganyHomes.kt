package org.rsmod.content.skills.construction

import org.rsmod.api.player.vars.VarPlayerIntMapSetter
import org.rsmod.api.player.vars.intVarp
import org.rsmod.game.entity.Player

/** The Mahogany Homes contract a player holds, packed as client, tier and last tier taken. */
internal var Player.mahoganyContract by intVarp("varp.mahogany_contract")

/** Carpenter points earned from Mahogany Homes contracts. */
internal var Player.carpenterPoints by intVarp("varp.mahogany_points")

/** Mahogany Homes contracts completed. */
internal var Player.mahoganyContracts by intVarp("varp.mahogany_contracts")

/**
 * The Mahogany Homes minigame's clients, their homes and the furniture each contract tier asks
 * them to have built or repaired.
 * - Each home's furniture is a hotspot loc, `con_contract_<house>_hotspot<n>`, whose look follows
 *   the varbit `con_contract_hotspot_<n>_display`: [DEFAULT], [BROKEN] then [FIXED] for repairs,
 *   and [EDITABLE], [EMPTY] then [BUILT] plus the tier for builds.
 * - A contract picks one of the client's fixed layouts for its tier.
 *
 * https://oldschool.runescape.wiki/w/Mahogany_Homes
 * https://oldschool.runescape.wiki/w/Mahogany_Homes/Mechanics
 */
internal object MahoganyHomes {
    const val DEFAULT = 0
    const val BROKEN = 1
    const val FIXED = 2
    const val EDITABLE = 3
    const val EMPTY = 4
    const val BUILT = 5

    const val STEEL_BAR = "obj.steel_bar"

    enum class Tier(
        val label: String,
        val level: Int,
        val plank: String,
        /** What the tier's furniture is called: "a Teak table". */
        val wood: String,
        val buildXp: Double,
        val repairXp: Double,
        val completionXp: Double,
        val points: Int,
    ) {
        Beginner("Beginner", 1, "obj.woodplank", "Wooden", 22.5, 127.5, 500.0, 2),
        Novice("Novice", 20, "obj.plank_oak", "Oak", 48.0, 160.0, 1250.0, 3),
        Adept("Adept", 50, "obj.plank_teak", "Teak", 72.0, 190.0, 2250.0, 4),
        Expert("Expert", 70, "obj.plank_mahogany", "Mahogany", 112.0, 240.0, 2750.0, 5),
    }

    /** Steel bar repairs give the same experience at every tier. */
    const val STEEL_REPAIR_XP = 120.0

    enum class Kind(
        val label: String,
        val planks: Int,
        val repair: Boolean = false,
        val steel: Boolean = false,
        val plural: Boolean = false,
    ) {
        Dresser("dresser", 2),
        Cupboard("cupboard", 2),
        Drawers("drawers", 2, plural = true),
        Table("table", 3),
        Cabinet("cabinet", 2),
        DoubleBed("double bed", 3),
        Bed("bed", 2),
        Bookcase("bookcase", 2),
        SmallTable("small table", 2),
        Shelves("shelves", 2, plural = true),
        LargeTable("large table", 3),
        DiningTable("large table", 4),
        Wardrobe("wardrobe", 2),
        Chair("chair", 1),
        Clock("grandfather clock", 1, repair = true),
        Mirror("mirror", 1, repair = true),
        HatStand("hat stand", 1, repair = true),
        Range("range", 1, repair = true, steel = true),
        Sink("sink", 1, repair = true, steel = true),
        Bath("bathtub", 1, repair = true, steel = true),
    }

    class Client(
        /** 1-based, as stored in [mahoganyContract]. */
        val id: Int,
        val name: String,
        val npc: String,
        val house: String,
        val female: Boolean,
        /** Where Amy says the client lives, after their name. */
        val where: String,
        val kinds: List<Kind>,
        val layouts: Map<Tier, List<Set<Int>>>,
    ) {
        val pronoun: String
            get() = if (female) "her" else "his"

        fun hotspot(index: Int): String = "loc.con_contract_${house}_hotspot$index"
    }

    fun display(index: Int): String = "varbit.con_contract_hotspot_${index}_display"

    fun state(player: Player, index: Int): Int = player.vars[display(index)]

    fun setState(player: Player, index: Int, state: Int) {
        VarPlayerIntMapSetter.set(player, display(index), state)
    }

    fun clearDisplay(player: Player) {
        VarPlayerIntMapSetter.set(player, DISPLAY_VARP, 0)
    }

    private const val DISPLAY_VARP = "varp.construction_contract_building_display"

    // The packed contract: bits 0-3 the client, 4-6 the tier, 7-9 the last tier taken.
    fun client(player: Player): Client? = CLIENTS.getOrNull((player.mahoganyContract and 0xF) - 1)

    fun tier(player: Player): Tier? = Tier.entries.getOrNull(((player.mahoganyContract shr 4) and 0x7) - 1)

    fun lastTier(player: Player): Tier? =
        Tier.entries.getOrNull(((player.mahoganyContract shr 7) and 0x7) - 1)

    fun setContract(player: Player, client: Client?, tier: Tier?) {
        val last = tier ?: lastTier(player)
        player.mahoganyContract =
            (client?.id ?: 0) or
                ((tier?.let { it.ordinal + 1 } ?: 0) shl 4) or
                ((last?.let { it.ordinal + 1 } ?: 0) shl 7)
    }

    /** The hotspots of [client]'s home still waiting for work. */
    fun outstanding(player: Player, client: Client): List<Int> =
        (1..client.kinds.size).filter { state(player, it) in OPEN_STATES }

    private val OPEN_STATES = setOf(BROKEN, EDITABLE, EMPTY)

    /** Starts [client]'s [layout]: repairs show broken, builds show the old piece to remove. */
    fun start(player: Player, client: Client, tier: Tier, layout: Set<Int>) {
        clearDisplay(player)
        for (index in layout) {
            val kind = client.kinds[index - 1]
            setState(player, index, if (kind.repair) BROKEN else EDITABLE)
        }
        setContract(player, client, tier)
    }

    private fun layouts(vararg tiers: List<Set<Int>>): Map<Tier, List<Set<Int>>> =
        Tier.entries.zip(tiers).toMap()

    private fun l(vararg sets: String): List<Set<Int>> = sets.map { parse(it) }

    /** "1,2,5-7" to {1, 2, 5, 6, 7}. */
    private fun parse(spec: String): Set<Int> =
        spec
            .split(',')
            .flatMap { part ->
                val range = part.split('-')
                if (range.size == 2) (range[0].toInt()..range[1].toInt()).toList()
                else listOf(part.toInt())
            }
            .toSet()

    private val K = Kind.entries.associateBy { it.name }

    private fun kinds(vararg names: String): List<Kind> = names.map { K.getValue(it) }

    // UNVERIFIED: Amy's words for where each client lives; the wiki gives only their towns.
    val CLIENTS: List<Client> =
        listOf(
            Client(
                1,
                "Bob",
                "npc.con_contract_client_1",
                "varrock_north",
                false,
                "in north Varrock",
                kinds("DiningTable", "Clock", "Cabinet", "Cabinet", "Bookcase", "Bookcase", "Wardrobe", "Drawers"),
                layouts(
                    l("1,3,5-8", "1-4,7,8", "1-6"),
                    l("1-6", "1,3,5-8", "1-4,7,8"),
                    l("1,3,5-8", "1-8", "1-4,7,8"),
                    l("1-8", "1,3-8"),
                ),
            ),
            Client(
                2,
                "Jeff",
                "npc.con_contract_client_2",
                "varrock_mid",
                false,
                "in central Varrock, just north of Horvik's smithy",
                kinds("Table", "Bookcase", "Shelves", "DoubleBed", "Drawers", "Dresser", "Mirror", "Chair"),
                layouts(
                    l("3-8", "1-3,6-8", "1-5,7"),
                    l("3-8", "1-5,7", "1-3,6-8"),
                    l("1-8", "1-3,6-8", "1-5,7"),
                    l("1-8", "1-6,8"),
                ),
            ),
            Client(
                3,
                "Sarah",
                "npc.con_contract_client_3",
                "varrock_south",
                true,
                "in south Varrock",
                kinds("Table", "Bed", "Dresser", "SmallTable", "Range", "Shelves"),
                layouts(
                    l("1-6", "1-4,6"),
                    l("1-6", "1-4,6"),
                    l("1-6", "1-4,6"),
                    l("1-6", "1-4,6"),
                ),
            ),
            Client(
                4,
                "Tau",
                "npc.con_contract_client_4",
                "falador_southeast",
                true,
                "in south-east Falador",
                kinds("Sink", "Table", "Table", "Cupboard", "Shelves", "Shelves", "HatStand"),
                layouts(
                    l("1,3-6", "1,2,4-7", "1,2,4,5,7", "2-6"),
                    l("2-6", "1,2,4,5,7", "1,2,4-7"),
                    l("2-6", "2-7", "1,2,4-6"),
                    l("1-6", "2-7", "1-7"),
                ),
            ),
            Client(
                5,
                "Larry",
                "npc.con_contract_client_5",
                "falador_north",
                false,
                "in Falador, south of the Party Room",
                kinds("Range", "Drawers", "Drawers", "Table", "HatStand", "Table", "Clock"),
                layouts(
                    l("2-6", "1-5", "2-7"),
                    l("2-7", "1-5", "2-6"),
                    l("2-6", "1-3,5-7", "1-7"),
                    l("2-7", "1-7", "1-7"),
                ),
            ),
            Client(
                6,
                "Norman",
                "npc.falador_man4",
                "falador_south",
                false,
                "upstairs in south Falador",
                kinds("Range", "Clock", "Table", "DoubleBed", "Bookcase", "Drawers", "SmallTable"),
                layouts(
                    l("2-6", "1-4,6,7"),
                    l("1,3-6", "1-4,6,7", "2-6"),
                    l("1-7", "2-4,6,7", "1,3,5-7"),
                    l("1-7", "1,3-7", "2-7"),
                ),
            ),
            Client(
                7,
                "Noella",
                "npc.con_contract_client_6",
                "ardy_north",
                true,
                "in East Ardougne, just north of the market",
                kinds("Dresser", "Cupboard", "HatStand", "Mirror", "Drawers", "Table", "Table", "Clock"),
                layouts(
                    l("1-3,5,6,8", "1,2,4,6-8", "3-8"),
                    l("1-3,5,6,8", "3-8", "1,2,4,6-8"),
                    l("1,2,4-7", "1-8", "1-6"),
                    l("1,2,4-8", "1-8", "1-6,8"),
                ),
            ),
            Client(
                8,
                "Ross",
                "npc.con_contract_client_7",
                "ardy_west",
                false,
                "in west East Ardougne",
                kinds("Range", "Drawers", "Drawers", "DoubleBed", "HatStand", "Bed", "Mirror"),
                layouts(
                    l("1-5", "2-7", "2,3,5-7"),
                    l("2-7", "1-5", "2,3,5-7"),
                    l("1-3,5-7", "1-7", "1-5"),
                    l("2-7", "1-7", "1-6"),
                ),
            ),
            Client(
                9,
                "Jess",
                "npc.con_contract_client_8",
                "ardy_south",
                true,
                "upstairs in East Ardougne, above the pet shop",
                kinds("Drawers", "Drawers", "Cabinet", "Cabinet", "DoubleBed", "Table", "Clock", "Bath"),
                layouts(
                    l("1-4,7,8", "3-7", "1,2,5-7"),
                    l("1,2,5-7", "3-7", "1-4,7,8"),
                    l("1-5,7", "1-8", "1-5,7,8"),
                    l("1-6,8", "1-8", "1-7"),
                ),
            ),
            Client(
                10,
                "Mariah",
                "npc.con_contract_client_9",
                "hosidius_north",
                true,
                "in north Hosidius",
                kinds("LargeTable", "Sink", "Shelves", "Cupboard", "Bed", "SmallTable", "SmallTable", "HatStand"),
                layouts(
                    l("1-6", "4-8", "2-5,8"),
                    l("1-6", "4-8", "2-5,8"),
                    l("1,3,4,6-8", "1-8", "1-6"),
                    l("1-8", "1,3-8", "1-7"),
                ),
            ),
            Client(
                11,
                "Leela",
                "npc.con_contract_client_10",
                "hosidius_east",
                true,
                "in east Hosidius",
                kinds("SmallTable", "SmallTable", "Sink", "DoubleBed", "LargeTable", "Mirror", "Cupboard"),
                layouts(
                    l("4-7", "1-4,6", "3-7"),
                    l("3-7", "4-7", "1-4,6"),
                    l("1,2,4,6,7", "1-4,6,7", "3-7"),
                    l("1,2,4-7", "1-7", "1-5,7"),
                ),
            ),
            Client(
                12,
                "Barbara",
                "npc.con_contract_client_11",
                "hosidius_south",
                true,
                "in south Hosidius",
                kinds("Clock", "Range", "LargeTable", "Drawers", "Bed", "Chair", "Chair"),
                layouts(
                    l("1,3-5", "1,2,6,7", "2-5"),
                    l("2-5", "1,2,6,7", "1,3-5"),
                    l("2-7", "1,3-7", "1-7"),
                    l("1-7", "1,3-7", "2-7"),
                ),
            ),
        )

    val NORMAN: Client = CLIENTS.first { it.name == "Norman" }

    /** Ross's front door, which stays locked to anyone not working on his house. */
    const val ROSS_DOOR = "loc.con_contract_ardy_west_door_locked"
}
