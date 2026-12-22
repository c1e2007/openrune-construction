package org.rsmod.content.skills.construction

import org.rsmod.map.CoordGrid

/**
 * The portal chamber's directed portals. Its three portal spaces are slots 4 to 6, and the
 * chamber's slots 1 to 3 hold no hotspots, so each portal's destination is kept in the slot three
 * below it. A destination stays when its frame is removed, as on OSRS, so a frame built there again
 * comes back directed.
 */
internal object PortalChamber {
    /** A teleport a portal can be directed to, with the costs of directing it from the OSRS wiki. */
    class Destination(
        val name: String,
        /** The end of the directed portal locs' names, after `poh_portal_<frame>_`. */
        val portal: String,
        val level: Int,
        /** 100 times the spell's runes. */
        val runes: List<Pair<String, Int>>,
        /** Five times the spell's experience. */
        val xp: Double,
        val coords: CoordGrid,
        val quest: Pair<String, String>? = null,
        /** The other end of a portal whose Toggle swaps its two destinations, such as the GE. */
        val alternate: Alternate? = null,
    )

    class Alternate(val name: String, val coords: CoordGrid, val varbit: String, val looks: Pair<String, String>)

    val PORTAL_SLOTS = 4..6

    /** The frame materials by option index, as named in the portal locs. */
    private val FRAMES = listOf("teak", "mag", "marble")

    /** The toggled portals' looks use `mahogany` where the others use `mag`. */
    private val LOOK_FRAMES = listOf("teak", "mahogany", "marble")

    private const val DESERT_TREASURE = "quest_deserttreasure"
    private const val LUNAR_DIPLOMACY = "quest_lunardiplomacy"

    /** In order of Magic level. A portal keeps its destination's index, so add only at the end. */
    val DESTINATIONS: List<Destination> =
        listOf(
            Destination(
                "Varrock",
                "varrock",
                25,
                runes("air" to 300, "fire" to 100, "law" to 100),
                175.0,
                CoordGrid(3213, 3424, 0),
                alternate =
                    Alternate(
                        "Grand Exchange",
                        CoordGrid(3163, 3478, 0),
                        "varbit.varrock_ge_teleport",
                        "varrock_varrock1st" to "varrock_ge1st",
                    ),
            ),
            Destination(
                "Lumbridge",
                "lumbridge",
                31,
                runes("air" to 300, "earth" to 100, "law" to 100),
                205.0,
                CoordGrid(3221, 3218, 0),
            ),
            Destination(
                "Falador",
                "falador",
                37,
                runes("air" to 300, "water" to 100, "law" to 100),
                235.0,
                CoordGrid(2965, 3378, 0),
            ),
            Destination(
                "Camelot",
                "camelot",
                45,
                runes("air" to 500, "law" to 100),
                277.5,
                CoordGrid(2757, 3478, 0),
                alternate =
                    Alternate(
                        "Seers' Village",
                        CoordGrid(2726, 3484, 0),
                        "varbit.seers_camelot_teleport",
                        "camelot_camelot1st" to "camelot_seers1st",
                    ),
            ),
            Destination(
                "Kourend Castle",
                "kourend",
                48,
                runes("fire" to 100, "water" to 100, "law" to 200),
                290.0,
                CoordGrid(1641, 3673, 0),
                quest = "quest_clientofkourend" to "Client of Kourend",
            ),
            Destination(
                "Ardougne",
                "ardougne",
                51,
                runes("water" to 200, "law" to 200),
                305.0,
                CoordGrid(2661, 3302, 0),
                quest = "quest_plaguecity" to "Plague City",
            ),
            Destination(
                "Watchtower",
                "yanille",
                58,
                runes("earth" to 200, "law" to 200),
                340.0,
                // The Watchtower Teleport spell's landing, as the spell script uses it.
                CoordGrid(2933, 4712, 0),
                quest = "quest_watchtowerquest" to "Watchtower",
                alternate =
                    Alternate(
                        "Yanille",
                        CoordGrid(2544, 3095, 0),
                        "varbit.yanille_teleport_location",
                        "yanille_watchtower1st" to "yanille_yanille1st",
                    ),
            ),
            Destination(
                "Senntisten",
                "senntisten",
                60,
                runes("law" to 200, "soul" to 100),
                350.0,
                CoordGrid(3321, 3336, 0),
                quest = DESERT_TREASURE to "Desert Treasure I",
            ),
            Destination(
                "Trollheim",
                "trollheim",
                61,
                runes("fire" to 200, "law" to 200),
                340.0,
                CoordGrid(2890, 3679, 0),
                quest = "quest_eadgarsruse" to "Eadgar's Ruse",
            ),
            Destination(
                "Kharyrll",
                "kharyrll",
                66,
                runes("blood" to 100, "law" to 200),
                380.0,
                CoordGrid(3494, 3473, 0),
                quest = DESERT_TREASURE to "Desert Treasure I",
            ),
            Destination(
                "Lunar Isle",
                "lunarisle",
                69,
                runes("earth" to 200, "astral" to 200, "law" to 100),
                330.0,
                CoordGrid(2114, 3915, 0),
                quest = LUNAR_DIPLOMACY to "Lunar Diplomacy",
            ),
            Destination(
                "Waterbirth Island",
                "waterbirth",
                72,
                runes("water" to 100, "astral" to 200, "law" to 100),
                355.0,
                CoordGrid(2546, 3756, 0),
                quest = LUNAR_DIPLOMACY to "Lunar Diplomacy",
            ),
            Destination(
                "Fishing Guild",
                "fishingguild",
                85,
                runes("water" to 1000, "astral" to 300, "law" to 300),
                445.0,
                CoordGrid(2611, 3391, 0),
                quest = LUNAR_DIPLOMACY to "Lunar Diplomacy",
            ),
            Destination(
                "Catherby",
                "catherby",
                87,
                runes("water" to 1000, "astral" to 300, "law" to 300),
                460.0,
                CoordGrid(2801, 3449, 0),
                quest = LUNAR_DIPLOMACY to "Lunar Diplomacy",
            ),
            Destination(
                "Annakarl",
                "annakarl",
                90,
                runes("blood" to 200, "law" to 200),
                500.0,
                CoordGrid(3288, 3886, 0),
                quest = DESERT_TREASURE to "Desert Treasure I",
            ),
        )

    /** The slot that keeps the destination of the portal on [slot]. */
    fun destinationSlot(slot: Int): Int = slot - 3

    /** The destination of the portal on [slot] of [room], if it is a portal and has one. */
    fun destination(layout: HouseLayout, room: HouseRoom, slot: Int): Destination? {
        if (room.type != HouseRoomType.PortalChamber || slot !in PORTAL_SLOTS) {
            return null
        }
        val index = layout.furniture[FurnitureSpot(room.position, destinationSlot(slot))] ?: return null
        return DESTINATIONS.getOrNull(index)
    }

    /** The portal loc of frame [frame] (its option index) directed to [destination]. */
    fun portal(frame: Int, destination: Destination): String =
        "loc.poh_portal_${FRAMES[frame]}_${destination.portal}"

    /** The looks a toggled portal of frame [frame] shows, destination first then its alternate. */
    fun looks(frame: Int, alternate: Alternate): Pair<String, String> {
        val prefix = "loc.poh_portal_${LOOK_FRAMES[frame]}_"
        return (prefix + alternate.looks.first) to (prefix + alternate.looks.second)
    }

    /** Every loc players click on the directed portals of frame [frame]. */
    fun clickable(frame: Int): List<String> =
        DESTINATIONS.flatMap { destination ->
            val alternate = destination.alternate ?: return@flatMap listOf(portal(frame, destination))
            looks(frame, alternate).toList()
        }

    private fun runes(vararg runes: Pair<String, Int>): List<Pair<String, Int>> =
        runes.map { (name, count) -> "obj.${name}rune" to count }
}
