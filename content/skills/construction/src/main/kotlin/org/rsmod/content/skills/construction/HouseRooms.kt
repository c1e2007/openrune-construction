package org.rsmod.content.skills.construction

import org.rsmod.api.table.PohRoomRow
import org.rsmod.map.zone.ZoneKey

/**
 * The rooms houses can hold. [row] is the room's `poh_room` dbrow, which gives its cost, level,
 * template and hotspots, and [button] is its entry in the room creation menu. Only these rooms are
 * offered there; the menu hides the rest.
 */
internal enum class HouseRoomType(val id: Int, val row: String, val button: String) {
    Parlour(1, "dbrow.poh_dummy_parlour", "component.poh_add_room:parlour"),
    Garden(2, "dbrow.poh_dummy_garden", "component.poh_add_room:garden"),
    Kitchen(3, "dbrow.poh_dummy_kitchen", "component.poh_add_room:kitchen"),
    DiningRoom(4, "dbrow.poh_dummy_dining_room", "component.poh_add_room:dining_room"),
    Bedroom(5, "dbrow.poh_dummy_bedroom", "component.poh_add_room:bedroom"),
    GamesRoom(6, "dbrow.poh_dummy_games_room", "component.poh_add_room:games_room"),
    SkillHall(7, "dbrow.poh_dummy_hall1", "component.poh_add_room:skillhall"),

    /** A skill hall upstairs, whose staircase comes up from the hall below. */
    SkillHallUpper(8, "dbrow.poh_dummy_hall1a", "component.poh_add_room:skillhall"),
    QuestHall(9, "dbrow.poh_dummy_hall2", "component.poh_add_room:questhall"),
    QuestHallUpper(10, "dbrow.poh_dummy_hall2a", "component.poh_add_room:questhall"),
    Chapel(11, "dbrow.poh_dummy_chapel", "component.poh_add_room:chapel"),
    Workshop(12, "dbrow.poh_dummy_workshop", "component.poh_add_room:workshop"),
    Study(13, "dbrow.poh_dummy_study", "component.poh_add_room:study"),
    PortalChamber(14, "dbrow.poh_dummy_portalroom", "component.poh_add_room:portalroom"),
    ThroneRoom(15, "dbrow.poh_dummy_throneroom", "component.poh_add_room:throneroom"),
    Oubliette(16, "dbrow.poh_dummy_oubliette", "component.poh_add_room:oubliette"),
    DungeonCorridor(
        17,
        "dbrow.poh_dummy_dungeon_corridor",
        "component.poh_add_room:dungeon_corridor",
    ),
    DungeonJunction(18, "dbrow.poh_dummy_dungeon_cross", "component.poh_add_room:dungeon_cross"),
    DungeonStairs(19, "dbrow.poh_dummy_dungeon_stairs", "component.poh_add_room:dungeon_stairs"),
    TreasureRoom(
        20,
        "dbrow.poh_dummy_dungeon_treasure",
        "component.poh_add_room:dungeon_treasure",
    ),
    FormalGarden(21, "dbrow.poh_dummy_formal_garden", "component.poh_add_room:formal_garden"),
    CombatRoom(22, "dbrow.poh_dummy_combat_room", "component.poh_add_room:combat_room"),
    CostumeRoom(23, "dbrow.poh_dummy_costume_room", "component.poh_add_room:costume_room"),
    Menagerie(
        24,
        "dbrow.poh_dummy_menagerie_indoors",
        "component.poh_add_room:menagerie_indoors",
    ),
    MenagerieOutdoors(
        25,
        "dbrow.poh_dummy_menagerie_outdoors",
        "component.poh_add_room:menagerie_outdoors",
    ),
    SuperiorGarden(26, "dbrow.poh_dummy_superior_garden", "component.poh_add_room:superior_garden"),
    AchievementGallery(
        27,
        "dbrow.poh_dummy_achievement_gallery",
        "component.poh_add_room:achievement_gallery",
    ),
    PortalNexus(28, "dbrow.poh_dummy_portalnexus", "component.poh_add_room:portalnexus");

    val data: PohRoomRow by lazy { PohRoomRow.getRow(row) }

    /** The Construction level needed to build the room. */
    val level: Int
        get() = data.levelRequirement.firstOrNull()?.t1 ?: 1

    val cost: Int
        get() = data.cost

    /** Gardens have no roof, which also lets windows look out onto them. */
    val outdoor: Boolean
        get() = data.hasRoof == 0

    /** Every stat level the room needs, as `stat.name` to level. */
    val levels: List<Pair<String, Int>>
        get() = data.levelRequirement.map { statName(it.t0.internalName) to it.t1 }

    /** Rooms that can only go underground. */
    val dungeon: Boolean
        get() = data.floorRestriction == DUNGEON_ONLY

    /** Rooms that can only go on the ground floor. */
    val groundOnly: Boolean
        get() = data.floorRestriction == GROUND_ONLY

    /**
     * Rooms a house can hold only one of. The two menageries count as one: a house has either.
     */
    val single: Boolean
        get() = this in SINGLES

    /** Whether [other] is the same room as this for [single]. */
    fun sameAs(other: HouseRoomType): Boolean =
        other == this || (this in MENAGERIES && other in MENAGERIES)

    /** Whether the room menu offers this room; the upper halls are only built by stairs. */
    val offered: Boolean
        get() = this != SkillHallUpper && this != QuestHallUpper

    /** Halls and dungeon stairs rooms, which can hold a staircase. */
    val stairs: Boolean
        get() = this in STAIR_ROOMS

    /** The hall with stairs coming down into it from above, or up into it from below. */
    val upper: HouseRoomType?
        get() =
            when (this) {
                SkillHall -> SkillHallUpper
                QuestHall -> QuestHallUpper
                else -> null
            }

    companion object {
        private const val DUNGEON_ONLY = 1
        private const val GROUND_ONLY = 2

        private val SINGLES =
            setOf(CostumeRoom, Menagerie, MenagerieOutdoors, AchievementGallery, PortalNexus)
        private val MENAGERIES = setOf(Menagerie, MenagerieOutdoors)
        private val STAIR_ROOMS =
            setOf(SkillHall, SkillHallUpper, QuestHall, QuestHallUpper, DungeonStairs)

        fun of(id: Int): HouseRoomType? = entries.firstOrNull { it.id == id }

        private fun statName(name: String): String = if (name.startsWith("stat.")) name else "stat.$name"
    }
}

internal data class HouseRoom(val type: HouseRoomType, val position: Int, val rotation: Int)

/** What a player has built: their rooms, and the furniture option built on each hotspot slot. */
internal data class HouseLayout(val rooms: List<HouseRoom>, val furniture: Map<FurnitureSpot, Int>) {
    fun room(position: Int): HouseRoom? = rooms.firstOrNull { it.position == position }

    fun withRoom(room: HouseRoom): HouseLayout = copy(rooms = rooms + room)

    /** The layout without the room at [position] and anything built in it. */
    fun withoutRoom(position: Int): HouseLayout =
        HouseLayout(
            rooms.filterNot { it.position == position },
            furniture.filterKeys { it.position != position },
        )

    fun withFurniture(spot: FurnitureSpot, option: Int): HouseLayout =
        copy(furniture = furniture + (spot to option))

    fun withoutFurniture(spot: FurnitureSpot): HouseLayout = copy(furniture = furniture - spot)

    /** Exit portals in the room at [position], or in the whole house when null. */
    fun exitPortals(position: Int? = null): Int =
        furniture.count { (spot, option) ->
            (position == null || spot.position == position) &&
                spot.slot == 1 &&
                option == EXIT_PORTAL &&
                room(spot.position)?.type.let {
                    it == HouseRoomType.Garden || it == HouseRoomType.FormalGarden
                }
        }

    companion object {
        /** A new house: a garden with its exit portal, and a parlour to the north. */
        val NEW: HouseLayout =
            HouseLayout(
                rooms =
                    listOf(
                        HouseRoom(HouseRoomType.Garden, HouseGrid.START_ROOM, 0),
                        HouseRoom(HouseRoomType.Parlour, HouseGrid.START_ROOM + HouseGrid.ROOM_GRID, 0),
                    ),
                furniture = mapOf(FurnitureSpot(HouseGrid.START_ROOM, 1) to EXIT_PORTAL),
            )

        /** The exit portal is the first option of the garden centrepiece. */
        const val EXIT_PORTAL: Int = 0
    }
}

/** Hotspot [slot] (counted from 1, as in the hotspot loc names) of the room at [position]. */
internal data class FurnitureSpot(val position: Int, val slot: Int)

/**
 * Where houses copy their rooms from. Each style has its own copy of every room: the basic wood
 * rooms are on level 0 of the square starting at [BASE].
 */
internal object HouseTemplates {
    private const val BASE_X = 1856
    private const val BASE_Z = 7040

    private const val SQUARE = 64

    /** Grass around the ground floor, in [style]. */
    fun land(style: HouseStyle): ZoneKey =
        ZoneKey.fromAbsolute(BASE_X + style.square * SQUARE + 8, BASE_Z, style.templateLevel)

    /** [type]'s template room in [style]: each style has its own copy of every room. */
    fun room(type: HouseRoomType, style: HouseStyle): ZoneKey {
        val (x, z) = type.data.sourceOffset
        return ZoneKey.fromAbsolute(
            BASE_X + style.square * SQUARE + x,
            BASE_Z + z,
            style.templateLevel,
        )
    }
}
