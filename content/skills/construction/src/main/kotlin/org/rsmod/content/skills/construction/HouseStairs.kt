package org.rsmod.content.skills.construction

/**
 * How the floors of a house join up. Halls and the dungeon stairs room hold a staircase on hotspot
 * slot 1; a staircase joins the room above or below when that room has one too. The dungeon
 * entrance in a garden leads down to the dungeon stairs room under it.
 */
internal object HouseStairs {
    /** The hotspot piece a staircase stands on. */
    const val STAIRS_PIECE = "_stairs"

    const val STAIRS_SLOT = 1
    const val CENTREPIECE_SLOT = 1

    /** The straight staircases, which go one way: up from the bottom, down from the top. */
    val UP_STAIRS = listOf("loc.poh_stairs_3", "loc.poh_stairs_4", "loc.poh_stairs_5")
    val DOWN_STAIRS = listOf("loc.poh_stairstop_3", "loc.poh_stairstop_4", "loc.poh_stairstop_5")

    /** Spiral staircases, which can go both ways. */
    val SPIRAL_STAIRS = listOf("loc.poh_spiralstairs", "loc.poh_spiralstairs_2")

    const val DUNGEON_ENTRANCE = "loc.poh_crude_garden_centrepiece5"

    /** The staircase option built in the room at [position], if any. */
    fun stairs(layout: HouseLayout, position: Int): Int? {
        val room = layout.room(position) ?: return null
        if (!room.type.stairs) {
            return null
        }
        val option = layout.furniture[FurnitureSpot(position, STAIRS_SLOT)] ?: return null
        val built = FurnitureCatalog.option(room.type, STAIRS_SLOT, option) ?: return null
        return option.takeIf { built.loc(STAIRS_PIECE) != null }
    }

    /** Whether the garden at [position] has the dungeon entrance built in it. */
    fun hasEntrance(layout: HouseLayout, position: Int): Boolean {
        val room = layout.room(position) ?: return false
        val option = layout.furniture[FurnitureSpot(position, CENTREPIECE_SLOT)] ?: return false
        val built = FurnitureCatalog.option(room.type, CENTREPIECE_SLOT, option) ?: return false
        return built.loc("") == DUNGEON_ENTRANCE
    }

    /**
     * Whether stairs in the room at [position] lead down. Upstairs halls lead down; a hall on the
     * ground floor leads down to a dungeon stairs room beneath it, and up otherwise; the dungeon
     * stairs room leads up.
     */
    fun leadsDown(layout: HouseLayout, position: Int): Boolean {
        val room = layout.room(position) ?: return false
        return when (HouseGrid.roomLevel(position)) {
            HouseGrid.UPPER_LEVEL -> true
            HouseGrid.GROUND_LEVEL ->
                layout.room(HouseGrid.roomBelow(position))?.type == HouseRoomType.DungeonStairs
            else -> room.type != HouseRoomType.DungeonStairs
        }
    }

    /** The loc a straight staircase [built] in [room] shows, facing the way it leads. */
    fun loc(layout: HouseLayout, room: HouseRoom, built: String): String {
        val up = UP_STAIRS.indexOf(built)
        val down = DOWN_STAIRS.indexOf(built)
        val leadsDown = leadsDown(layout, room.position)
        return when {
            up != -1 && leadsDown -> DOWN_STAIRS[up]
            down != -1 && !leadsDown -> UP_STAIRS[down]
            else -> built
        }
    }

    /**
     * Whether stairs in the room at [from] going [up] arrive somewhere: a room with stairs of its
     * own, or between the garden with the dungeon entrance and the dungeon stairs room beneath it.
     */
    fun connected(layout: HouseLayout, from: Int, up: Boolean): Boolean {
        val to = target(from, up) ?: return false
        if (!up && hasEntrance(layout, from)) {
            return layout.room(to)?.type == HouseRoomType.DungeonStairs
        }
        if (up && hasEntrance(layout, to)) {
            return layout.room(from)?.type == HouseRoomType.DungeonStairs
        }
        return stairs(layout, from) != null && stairs(layout, to) != null
    }

    /** The room position above or below [position], or null past the top or bottom floor. */
    fun target(position: Int, up: Boolean): Int? {
        val level = HouseGrid.roomLevel(position)
        return when {
            up && level < HouseGrid.UPPER_LEVEL -> HouseGrid.roomAbove(position)
            !up && level > HouseGrid.DUNGEON_LEVEL -> HouseGrid.roomBelow(position)
            else -> null
        }
    }

    /**
     * The rooms that can be built at the other end of stairs going [up] from [from] at [position]:
     * either upstairs hall above a ground floor hall, the dungeon stairs room below one or below
     * the garden's dungeon entrance, and either hall above the dungeon stairs room.
     */
    fun buildable(from: HouseRoomType, position: Int, up: Boolean): List<HouseRoomType> {
        val level = HouseGrid.roomLevel(position)
        return when {
            level == HouseGrid.UPPER_LEVEL -> emptyList()
            !up && level == HouseGrid.GROUND_LEVEL -> listOf(HouseRoomType.DungeonStairs)
            !up -> emptyList()
            from == HouseRoomType.DungeonStairs -> listOf(HouseRoomType.SkillHall, HouseRoomType.QuestHall)
            from.upper != null -> listOf(HouseRoomType.SkillHallUpper, HouseRoomType.QuestHallUpper)
            else -> emptyList()
        }
    }
}
