package org.rsmod.content.skills.construction

import org.rsmod.map.zone.ZoneKey

/**
 * A house is a [HOUSE_SIZE] square of zones: a [ROOM_GRID] square of rooms around [START_ROOM]
 * with a ring of grass. Rooms sit on [GROUND_LEVEL] and [UPPER_LEVEL], the dungeon on
 * [DUNGEON_LEVEL].
 */
internal object HouseGrid {
    const val ROOM_GRID = 7
    const val HOUSE_SIZE = ROOM_GRID + 2
    const val HOUSE_CENTRE = ROOM_GRID / 2
    const val DUNGEON_LEVEL = 0
    const val GROUND_LEVEL = 1
    const val UPPER_LEVEL = 2
    const val START_ROOM =
        HOUSE_CENTRE + HOUSE_CENTRE * ROOM_GRID + GROUND_LEVEL * ROOM_GRID * ROOM_GRID

    fun roomPosition(x: Int, z: Int, level: Int): Int =
        x + z * ROOM_GRID + level * ROOM_GRID * ROOM_GRID

    fun roomX(position: Int): Int = position % ROOM_GRID

    fun roomZ(position: Int): Int = position / ROOM_GRID % ROOM_GRID

    fun roomLevel(position: Int): Int = position / (ROOM_GRID * ROOM_GRID)

    fun roomAbove(position: Int): Int = position + ROOM_GRID * ROOM_GRID

    fun roomBelow(position: Int): Int = position - ROOM_GRID * ROOM_GRID

    /** The zone the room at [position] takes up in the house whose south-west zone is [base]. */
    fun roomZone(base: ZoneKey, position: Int): ZoneKey =
        base.translate(roomX(position) + 1, roomZ(position) + 1, roomLevel(position))

    /** The room position of [zone] in the house starting at [base], or null outside the grid. */
    fun roomPosition(base: ZoneKey, zone: ZoneKey): Int? {
        val x = zone.x - base.x - 1
        val z = zone.z - base.z - 1
        val level = zone.level - base.level
        if (x !in 0 until ROOM_GRID || z !in 0 until ROOM_GRID || level !in 0 until 4) {
            return null
        }
        return roomPosition(x, z, level)
    }
}
