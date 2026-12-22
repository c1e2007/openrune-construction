package org.rsmod.content.skills.construction

/**
 * Every hotspot loc in the room templates, by room: the slot it builds (counted from 1, in the
 * order of the room's `poh_room` hotspot list) and the piece of the furniture it holds, such as a
 * rug's corners. Hotspots whose slot has nothing in [FurnitureCatalog] are taken out of the house,
 * so players are only offered what can be built. The data is in [GeneratedFurniture].
 */
internal object HouseHotspots {
    private class Spot(val slot: Int, val piece: String)

    /** The chapel's window space, which is a plain window or wall until something is built. */
    const val CHAPEL_WINDOW = "loc.poh_chapelwindow_hotspot_rimmington"

    private val spots: Map<HouseRoomType, Map<String, Spot>> =
        GeneratedFurniture.hotspots.mapValues { (_, list) ->
            list.associate { it.loc to Spot(it.slot, it.piece) }
        }

    /** Every furniture hotspot loc of every room. */
    val FURNITURE: List<String> = spots.values.flatMap { it.keys }.distinct()

    /** The doorway hotspots of the basic wooden rooms and of the dungeon. */
    val DOORS: List<String> =
        listOf(
            "loc.poh_hotspot_doorl_rimmington",
            "loc.poh_hotspot_doorr_rimmington",
            "loc.poh_hotspot_door_dungeon",
        )

    /** The slot, counted from 1, of hotspot loc [name] in [room], or null when it isn't one. */
    fun slot(room: HouseRoomType, name: String): Int? = spots[room]?.get(name)?.slot

    /**
     * Which piece of the furniture hotspot loc [name] holds, such as `_corner`, `_side` and
     * `_middle` for rugs, `_left` and `_right` for benches, empty for single-piece hotspots.
     */
    fun piece(room: HouseRoomType, name: String): String? = spots[room]?.get(name)?.piece

    /** The hotspot locs of [room]. */
    fun of(room: HouseRoomType): Set<String> = spots[room].orEmpty().keys
}
