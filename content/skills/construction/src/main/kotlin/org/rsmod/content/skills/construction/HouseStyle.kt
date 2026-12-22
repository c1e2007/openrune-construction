package org.rsmod.content.skills.construction

import dev.openrune.rscm.RSCM
import dev.openrune.rscm.RSCMType
import org.rsmod.api.player.vars.intVarBit
import org.rsmod.game.entity.Player

private var Player.houseStyleId by intVarBit("varbit.poh_house_style")

internal fun Player.houseStyle(): HouseStyle = HouseStyle.of(houseStyleId)

internal fun Player.setHouseStyle(style: HouseStyle) {
    houseStyleId = style.id
}

/**
 * The house styles an estate agent can redecorate a house in, with the level and fee from the OSRS
 * wiki. Each style has its own copy of every room template: [square] counts map squares east of
 * the basic wood rooms and [level] is the level they sit on, as read from the cache's map. [town]
 * is the suffix the cache gives the style's own hotspots and furniture, such as its chapel window
 * space and its windows. Walls, windows and doors fill the doorways and window spaces outside
 * build mode; which door of each pair is the left one follows the cache's house styles.
 *
 * Styles that need an event, a Leagues or Deadman reward, or Mahogany Homes blueprints are left out
 * until that content exists.
 */
internal enum class HouseStyle(
    val id: Int,
    val displayName: String,
    val level: Int,
    val cost: Int,
    val square: Int,
    val templateLevel: Int,
    val town: String,
    val wall: String,
    val window: String,
    val leftDoor: String,
    val rightDoor: String,
) {
    BasicWood(
        0,
        "Basic wood",
        1,
        5_000,
        0,
        0,
        "rimmington",
        "loc.village_wall",
        "loc.village_wall_window",
        "loc.village_door_l",
        "loc.village_door_r",
    ),
    BasicStone(
        1,
        "Basic stone",
        10,
        5_000,
        0,
        1,
        "lumbridge",
        "loc.brickwall_nosharelight",
        "loc.brickwall_window",
        "loc.poordoor_double_inner",
        "loc.poordoor_doubler_inner",
    ),
    WhitewashedStone(
        2,
        "Whitewashed stone",
        20,
        7_500,
        0,
        2,
        "pollnivneach",
        "loc.desertwall",
        "loc.desert_wall_window",
        "loc.desert_door_l",
        "loc.desert_door_r",
    ),
    FremennikWood(
        3,
        "Fremennik-style wood",
        30,
        10_000,
        0,
        3,
        "rellekka",
        "loc.viking_longhall_wall_inner",
        "loc.viking_longhall_wall_window_inner",
        "loc.rellekka_poh_doubledoor",
        "loc.rellekka_poh_doubledoorl",
    ),
    TropicalWood(
        4,
        "Tropical wood",
        40,
        15_000,
        1,
        0,
        "brimhaven",
        "loc.poh_timberwall",
        "loc.timberwall_with_window_2",
        "loc.timberwall_door",
        "loc.timberwall_doorl",
    ),
    FancyStone(
        5,
        "Fancy stone",
        50,
        25_000,
        1,
        1,
        "yanille",
        "loc.yanille_poh_wall",
        "loc.yanille_poh_wall_window",
        "loc.yanille_poh_double_door",
        "loc.yanille_poh_double_doorl",
    ),

    // UNVERIFIED: which Canifis and Civitas door is the left one; neither style is in the older data.
    Canifis(
        10,
        "Canifis",
        60,
        10_000,
        2,
        3,
        "canifis",
        "loc.canifis_poh_wall_plain",
        "loc.canifis_poh_wall_window_inner",
        "loc.canifis_poh_doubledoor",
        "loc.canifis_poh_doubledoorl",
    ),
    Civitas(
        11,
        "Civitas",
        70,
        35_000,
        2,
        2,
        "civitas",
        "loc.civitas_poh_wall_default",
        "loc.civitas_poh_wall_window",
        "loc.civitas_poh_door_l",
        "loc.civitas_poh_door_r",
    );

    /**
     * [loc] as this style builds it: the basic wood furniture that comes in a version for each
     * style, such as chapel windows and throne room floor decoration, swapped for this style's.
     */
    fun restyle(loc: String): String {
        if (this == BasicWood || !loc.contains(BASIC_TOWN)) {
            return loc
        }
        val styled = loc.replace(BASIC_TOWN, town)
        return if (exists(styled)) styled else loc
    }

    companion object {
        const val BASIC_TOWN = "rimmington"

        /** Hotspots whose loc name ends in the style's town. */
        private val STYLED_HOTSPOTS =
            listOf(
                "loc.poh_chapelwindow_hotspot_",
                "loc.poh_throne_room_3_",
                "loc.poh_hotspot_doorl_",
                "loc.poh_hotspot_doorr_",
            )

        fun of(id: Int): HouseStyle = entries.firstOrNull { it.id == id } ?: BasicWood

        /** The basic wood name of a style's own hotspot [name], which the room data is keyed by. */
        fun canonical(name: String): String {
            val prefix = STYLED_HOTSPOTS.firstOrNull { name.startsWith(it) } ?: return name
            val suffix = name.removePrefix(prefix)
            return if (entries.any { it.town == suffix }) prefix + BASIC_TOWN else name
        }

        /**
         * The basic wood name of [name], one of a style's own hotspots or furniture pieces, which
         * the room and furniture data are keyed by. Other names come back unchanged.
         */
        fun basic(name: String): String {
            canonical(name).let { if (it != name) return it }
            for (style in entries) {
                if (style == BasicWood || !name.contains(style.town)) {
                    continue
                }
                val basic = name.replace(style.town, BASIC_TOWN)
                if (exists(basic)) {
                    return basic
                }
            }
            return name
        }

        /** Every style's version of the basic wood hotspot or furniture [name]. */
        fun variants(name: String): List<String> {
            if (!name.contains(BASIC_TOWN)) {
                return listOf(name)
            }
            return entries.map { name.replace(BASIC_TOWN, it.town) }.filter(::exists).distinct()
        }

        private fun exists(loc: String): Boolean =
            RSCM.getRSCMOrNull(loc, RSCMType.LOC) != null
    }
}
