// Generated from the cache's poh_room, poh_hotspot and furniture dbrows: which hotspot locs each
// room template holds, and the locs and experience of each furniture option. Experience comes from
// the OSRS wiki. Do not edit by hand; HouseHotspots and FurnitureCatalog read it.
@file:Suppress("ktlint")

package org.rsmod.content.skills.construction

internal object GeneratedFurniture {
    /** Hotspot locs by room: the loc name, its slot (counted from 1) and the piece it holds. */
    val hotspots: Map<HouseRoomType, List<HotspotSpot>> by lazy {
        buildMap {
            put(HouseRoomType.Parlour, hotspotsParlour())
            put(HouseRoomType.Garden, hotspotsGarden())
            put(HouseRoomType.Kitchen, hotspotsKitchen())
            put(HouseRoomType.DiningRoom, hotspotsDiningRoom())
            put(HouseRoomType.Bedroom, hotspotsBedroom())
            put(HouseRoomType.GamesRoom, hotspotsGamesRoom())
            put(HouseRoomType.SkillHall, hotspotsSkillHall())
            put(HouseRoomType.SkillHallUpper, hotspotsSkillHallUpper())
            put(HouseRoomType.QuestHall, hotspotsQuestHall())
            put(HouseRoomType.QuestHallUpper, hotspotsQuestHallUpper())
            put(HouseRoomType.Chapel, hotspotsChapel())
            put(HouseRoomType.Workshop, hotspotsWorkshop())
            put(HouseRoomType.Study, hotspotsStudy())
            put(HouseRoomType.PortalChamber, hotspotsPortalChamber())
            put(HouseRoomType.ThroneRoom, hotspotsThroneRoom())
            put(HouseRoomType.Oubliette, hotspotsOubliette())
            put(HouseRoomType.DungeonCorridor, hotspotsDungeonCorridor())
            put(HouseRoomType.DungeonJunction, hotspotsDungeonJunction())
            put(HouseRoomType.DungeonStairs, hotspotsDungeonStairs())
            put(HouseRoomType.TreasureRoom, hotspotsTreasureRoom())
            put(HouseRoomType.FormalGarden, hotspotsFormalGarden())
            put(HouseRoomType.CombatRoom, hotspotsCombatRoom())
            put(HouseRoomType.CostumeRoom, hotspotsCostumeRoom())
            put(HouseRoomType.Menagerie, hotspotsMenagerie())
            put(HouseRoomType.MenagerieOutdoors, hotspotsMenagerieOutdoors())
            put(HouseRoomType.SuperiorGarden, hotspotsSuperiorGarden())
            put(HouseRoomType.AchievementGallery, hotspotsAchievementGallery())
            put(HouseRoomType.PortalNexus, hotspotsPortalNexus())
        }
    }

    /** Options by room and slot, in builddata order; null where nothing can be built. */
    val options: Map<Pair<HouseRoomType, Int>, List<FurnitureOption?>> by lazy {
        buildMap {
            putAll(optionsGarden())
            putAll(optionsKitchen())
            putAll(optionsDiningRoom())
            putAll(optionsBedroom())
            putAll(optionsGamesRoom())
            putAll(optionsSkillHall())
            putAll(optionsSkillHallUpper())
            putAll(optionsQuestHall())
            putAll(optionsQuestHallUpper())
            putAll(optionsWorkshop())
            putAll(optionsStudy())
            putAll(optionsThroneRoom())
            putAll(optionsOubliette())
            putAll(optionsDungeonCorridor())
            putAll(optionsDungeonJunction())
            putAll(optionsDungeonStairs())
            putAll(optionsTreasureRoom())
            putAll(optionsFormalGarden())
            putAll(optionsCombatRoom())
            putAll(optionsCostumeRoom())
            putAll(optionsMenagerie())
            putAll(optionsMenagerieOutdoors())
            putAll(optionsSuperiorGarden())
            putAll(optionsAchievementGallery())
            putAll(optionsPortalNexus())
        }
    }

    private fun hotspotsParlour(): List<HotspotSpot> =
        listOf(
            spot("poh_parlour_1", 1, ""),
            spot("poh_parlour_2", 2, ""),
            spot("poh_parlour_3", 3, ""),
            spot("poh_parlour_4_corner", 4, "_corner"),
            spot("poh_parlour_4_middle", 4, "_middle"),
            spot("poh_parlour_4_side", 4, "_side"),
            spot("poh_parlour_5", 5, ""),
            spot("poh_parlour_6", 6, ""),
            spot("poh_parlour_7", 7, ""),
        )

    private fun hotspotsGarden(): List<HotspotSpot> =
        listOf(
            spot("poh_crude_garden_1", 1, ""),
            spot("poh_crude_garden_2", 2, ""),
            spot("poh_crude_garden_3", 3, ""),
            spot("poh_crude_garden_4", 4, ""),
            spot("poh_crude_garden_5", 5, ""),
            spot("poh_crude_garden_6", 6, ""),
            spot("poh_crude_garden_7", 7, ""),
            spot("poh_garden_8", 8, ""),
        )

    private fun hotspotsKitchen(): List<HotspotSpot> =
        listOf(
            spot("poh_kitchen_1", 1, ""),
            spot("poh_kitchen_2", 2, ""),
            spot("poh_kitchen_2_crockery", 2, "_crockery"),
            spot("poh_kitchen_3", 3, ""),
            spot("poh_kitchen_4", 4, ""),
            spot("poh_kitchen_5", 5, ""),
            spot("poh_kitchen_6", 6, ""),
            spot("poh_kitchen_7", 7, ""),
            spot("poh_kitchen_8", 8, ""),
        )

    private fun hotspotsDiningRoom(): List<HotspotSpot> =
        listOf(
            spot("poh_dining_room_1", 1, ""),
            spot("poh_dining_room_2", 2, ""),
            spot("poh_dining_room_3", 3, ""),
            spot("poh_dining_room_4", 4, ""),
            spot("poh_dining_room_5", 5, ""),
            spot("poh_dining_room_6", 6, ""),
            spot("poh_dining_room_7", 7, ""),
        )

    private fun hotspotsBedroom(): List<HotspotSpot> =
        listOf(
            spot("poh_bedroom_1_doublebed", 1, ""),
            spot("poh_bedroom_2", 2, ""),
            spot("poh_bedroom_3", 3, ""),
            spot("poh_bedroom_4", 4, ""),
            spot("poh_bedroom_5_corner", 5, "_corner"),
            spot("poh_bedroom_5_middle", 5, "_middle"),
            spot("poh_bedroom_5_side", 5, "_side"),
            spot("poh_bedroom_6", 6, ""),
            spot("poh_bedroom_7", 7, ""),
        )

    private fun hotspotsGamesRoom(): List<HotspotSpot> =
        listOf(
            spot("poh_games_room_2", 2, ""),
            spot("poh_games_room_4", 4, ""),
            spot("poh_games_room_5", 5, ""),
            spot("poh_games_room_6", 6, ""),
            spot("poh_games_room_7", 7, ""),
        )

    private fun hotspotsSkillHall(): List<HotspotSpot> =
        listOf(
            spot("poh_hall1_1_corner", 1, "_corner"),
            spot("poh_hall1_1_middle", 1, "_middle"),
            spot("poh_hall1_1_side", 1, "_side"),
            spot("poh_hall1_1_stairs_up", 1, "_stairs"),
            spot("poh_hall1_2", 2, ""),
            spot("poh_hall1_4", 4, ""),
            spot("poh_hall1_5", 5, ""),
            spot("poh_hall1_6", 6, ""),
            spot("poh_hall1_7", 7, ""),
        )

    private fun hotspotsSkillHallUpper(): List<HotspotSpot> =
        listOf(
            spot("poh_hall1_1_corner", 1, "_corner"),
            spot("poh_hall1_1_middle", 1, "_middle"),
            spot("poh_hall1_1_side", 1, "_side"),
            spot("poh_hall1_1_stairs_top", 1, "_stairs"),
            spot("poh_hall1_2", 2, ""),
            spot("poh_hall1_4", 4, ""),
            spot("poh_hall1_5", 5, ""),
            spot("poh_hall1_6", 6, ""),
            spot("poh_hall1_7", 7, ""),
        )

    private fun hotspotsQuestHall(): List<HotspotSpot> =
        listOf(
            spot("poh_hall2_1_corner", 1, "_corner"),
            spot("poh_hall2_1_middle", 1, "_middle"),
            spot("poh_hall2_1_side", 1, "_side"),
            spot("poh_hall2_1_stairs_up", 1, "_stairs"),
            spot("poh_hall2_2", 2, ""),
            spot("poh_hall2_3", 3, ""),
            spot("poh_hall2_4", 4, ""),
            spot("poh_hall2_5", 5, ""),
            spot("poh_hall2_6", 6, ""),
            spot("poh_hall2_7", 7, ""),
        )

    private fun hotspotsQuestHallUpper(): List<HotspotSpot> =
        listOf(
            spot("poh_hall2_1_corner", 1, "_corner"),
            spot("poh_hall2_1_middle", 1, "_middle"),
            spot("poh_hall2_1_side", 1, "_side"),
            spot("poh_hall2_1_stairs_top", 1, "_stairs"),
            spot("poh_hall2_2", 2, ""),
            spot("poh_hall2_3", 3, ""),
            spot("poh_hall2_4", 4, ""),
            spot("poh_hall2_5", 5, ""),
            spot("poh_hall2_6", 6, ""),
            spot("poh_hall2_7", 7, ""),
        )

    private fun hotspotsChapel(): List<HotspotSpot> =
        listOf(
            spot("poh_chapel_1", 1, ""),
            spot("poh_chapel_2", 2, ""),
            spot("poh_chapel_3", 3, ""),
            spot("poh_chapelwindow_hotspot_rimmington", 4, ""),
            spot("poh_chapel_5_corner", 5, "_corner"),
            spot("poh_chapel_5_middle", 5, "_middle"),
            spot("poh_chapel_5_side", 5, "_side"),
            spot("poh_chapel_6", 6, ""),
            spot("poh_chapel_7", 7, ""),
        )

    private fun hotspotsWorkshop(): List<HotspotSpot> =
        listOf(
            spot("poh_workshop_1", 1, ""),
            spot("poh_workshop_1_stool", 1, "_stool"),
            spot("poh_workshop_2", 2, ""),
            spot("poh_workshop_2_stool", 2, "_stool"),
            spot("poh_workshop_3a", 3, "_a"),
            spot("poh_workshop_3b", 3, "_b"),
            spot("poh_workshop_3c", 3, "_c"),
            spot("poh_workshop_3d", 3, "_d"),
            spot("poh_workshop_3e", 3, "_e"),
            spot("poh_workshop_4", 4, ""),
            spot("poh_workshop_5", 5, ""),
        )

    private fun hotspotsStudy(): List<HotspotSpot> =
        listOf(
            spot("poh_study_1", 1, ""),
            spot("poh_study_2", 2, ""),
            spot("poh_study_4", 4, ""),
            spot("poh_study_5", 5, ""),
            spot("poh_study_6", 6, ""),
            spot("poh_study_7", 7, ""),
        )

    private fun hotspotsPortalChamber(): List<HotspotSpot> =
        listOf(
            spot("poh_teleroom_1", 4, ""),
            spot("poh_teleroom_2", 5, ""),
            spot("poh_teleroom_3", 6, ""),
            spot("poh_teleroom_7", 7, ""),
        )

    private fun hotspotsThroneRoom(): List<HotspotSpot> =
        listOf(
            spot("poh_throne_room_1", 1, ""),
            spot("poh_throne_room_3_rimmington", 2, ""),
            spot("poh_throne_room_3_q", 3, ""),
            spot("poh_throne_room_4", 4, ""),
            spot("poh_throne_room_5", 5, ""),
            spot("poh_throne_room_6", 6, ""),
            spot("poh_throne_room_7", 7, ""),
        )

    private fun hotspotsOubliette(): List<HotspotSpot> =
        listOf(
            spot("poh_oubliette_1", 1, "_middle"),
            spot("poh_oubliette_1_corner", 1, "_corner"),
            spot("poh_oubliette_1_side", 1, "_side"),
            spot("poh_oubliette_1_type8", 1, "_type8"),
            spot("poh_oubliette_1_type8_ogre", 1, "_type8_ogre"),
            spot("poh_oubliette_2_door", 2, "_door"),
            spot("poh_oubliette_2_front", 2, "_front"),
            spot("poh_oubliette_3", 3, ""),
            spot("poh_oubliette_4", 4, ""),
            spot("poh_oubliette_5", 5, ""),
            spot("poh_dungeon_7", 7, ""),
        )

    private fun hotspotsDungeonCorridor(): List<HotspotSpot> =
        listOf(
            spot("poh_dungeon_1", 1, ""),
            spot("poh_dungeon_2", 2, ""),
            spot("poh_dungeon_3", 3, ""),
            spot("poh_dungeon_4l", 4, "_l"),
            spot("poh_dungeon_4r", 4, "_r"),
            spot("poh_dungeon_5l", 5, "_l"),
            spot("poh_dungeon_5r", 5, "_r"),
            spot("poh_dungeon_6", 6, ""),
            spot("poh_dungeon_7", 7, ""),
        )

    private fun hotspotsDungeonJunction(): List<HotspotSpot> =
        listOf(
            spot("poh_dungeon_1", 1, ""),
            spot("poh_dungeon_2", 2, ""),
            spot("poh_dungeon_3", 3, ""),
            spot("poh_dungeon_4l", 4, "_l"),
            spot("poh_dungeon_4r", 4, "_r"),
            spot("poh_dungeon_5l", 5, "_l"),
            spot("poh_dungeon_5r", 5, "_r"),
            spot("poh_dungeon_6", 6, ""),
            spot("poh_dungeon_7", 7, ""),
        )

    private fun hotspotsDungeonStairs(): List<HotspotSpot> =
        listOf(
            spot("poh_hall1_1_corner", 1, "_corner"),
            spot("poh_hall1_1_middle", 1, "_middle"),
            spot("poh_hall1_1_side", 1, "_side"),
            spot("poh_hall1_1_stairs_up", 1, "_stairs"),
            spot("poh_dungeon_stairs_2", 2, ""),
            spot("poh_dungeon_stairs_3", 3, ""),
            spot("poh_dungeon_4l", 4, "_l"),
            spot("poh_dungeon_4r", 4, "_r"),
            spot("poh_dungeon_5l", 5, "_l"),
            spot("poh_dungeon_5r", 5, "_r"),
            spot("poh_dungeon_6", 6, ""),
            spot("poh_dungeon_7", 7, ""),
        )

    private fun hotspotsTreasureRoom(): List<HotspotSpot> =
        listOf(
            spot("poh_dungeon_treasure_1", 1, ""),
            spot("poh_dungeon_treasure_2", 2, ""),
            spot("poh_dungeon_4l", 4, "_l"),
            spot("poh_dungeon_4r", 4, "_r"),
            spot("poh_dungeon_treasure_5", 5, ""),
            spot("poh_dungeon_6", 6, ""),
            spot("poh_dungeon_7", 7, ""),
        )

    private fun hotspotsFormalGarden(): List<HotspotSpot> =
        listOf(
            spot("poh_posh_garden_1", 1, ""),
            spot("poh_posh_garden_4", 2, ""),
            spot("poh_posh_garden_5cor", 3, "_cor"),
            spot("poh_posh_garden_5end", 3, "_end"),
            spot("poh_posh_garden_5mid", 3, "_mid"),
            spot("poh_posh_garden_2", 4, ""),
            spot("poh_posh_garden_3", 5, ""),
            spot("poh_posh_garden_6", 6, ""),
            spot("poh_posh_garden_7", 7, ""),
            spot("poh_garden_8", 8, ""),
        )

    private fun hotspotsCombatRoom(): List<HotspotSpot> =
        listOf(
            spot("poh_gr_1_floor_middle", 1, "_floor_middle"),
            spot("poh_gr_1_floor_n", 1, "_floor_n"),
            spot("poh_gr_1_floor_ne", 1, "_floor_ne"),
            spot("poh_gr_1_floor_nw", 1, "_floor_nw"),
            spot("poh_gr_1_floor_s", 1, "_floor_s"),
            spot("poh_gr_1_floor_se", 1, "_floor_se"),
            spot("poh_gr_1_floor_side", 1, "_floor_side"),
            spot("poh_gr_1_floor_sw", 1, "_floor_sw"),
            spot("poh_gr_1_wall_agility", 1, "_wall_agility"),
            spot("poh_gr_1_wall_bluecorner", 1, "_wall_bluecorner"),
            spot("poh_gr_1_wall_cobat_corner", 1, "_wall_cobat_corner"),
            spot("poh_gr_1_wall_combat", 1, "_wall_combat"),
            spot("poh_gr_1_wall_combat_agility", 1, "_wall_combat_agility"),
            spot("poh_gr_1_wall_combat_agility_corner", 1, "_wall_combat_agility_corner"),
            spot("poh_gr_1_wall_everything", 1, "_wall_everything"),
            spot("poh_gr_1_wall_ranging", 1, "_wall_ranging"),
            spot("poh_gr_1_wall_ranging_agility", 1, "_wall_ranging_agility"),
            spot("poh_gr_1_wall_ranging_combat", 1, "_wall_ranging_combat"),
            spot("poh_gr_1_wall_redcorner", 1, "_wall_redcorner"),
            spot("poh_combat_room_4", 4, ""),
            spot("poh_combat_room_5", 5, ""),
            spot("poh_combat_room_6", 6, ""),
        )

    private fun hotspotsCostumeRoom(): List<HotspotSpot> =
        listOf(
            spot("poh_cos_room_cape_rack_hotspot", 1, ""),
            spot("poh_cos_room_magic_wardrobe_hotspot", 2, ""),
            spot("poh_cos_room_toy_box_hotspot", 4, ""),
            spot("poh_cos_room_tresure_chest_hotspot", 5, ""),
            spot("poh_cos_room_fancy_dress_box_hotspot", 6, ""),
            spot("poh_cos_room_armour_case_hotspot", 7, ""),
        )

    private fun hotspotsMenagerie(): List<HotspotSpot> =
        listOf(
            spot("poh_menagerie_pethouse_hotspot", 1, ""),
            spot("poh_menagerie_scratchingpost_hotspot", 4, ""),
            spot("poh_menagerie_combatring_hotspot", 5, ""),
            spot("poh_menagerie_combatring_mat_hotspot", 5, "_mat"),
            spot("poh_menagerie_petlist_hotspot", 6, ""),
            spot("poh_menagerie_petfeeder_hotspot", 7, ""),
        )

    private fun hotspotsMenagerieOutdoors(): List<HotspotSpot> =
        listOf(
            spot("poh_menagerie_pethouse_hotspot", 1, ""),
            spot("poh_menagerie_habitat_feature", 3, ""),
            spot("poh_menagerie_habitat_ground_corner", 3, "_corner"),
            spot("poh_menagerie_habitat_ground_middle", 3, "_middle"),
            spot("poh_menagerie_habitat_ground_side", 3, "_side"),
            spot("poh_menagerie_scratchingpost_hotspot", 4, ""),
            spot("poh_menagerie_combatring_hotspot", 5, ""),
            spot("poh_menagerie_combatring_mat_hotspot", 5, "_mat"),
            spot("poh_menagerie_petlist_hotspot", 6, ""),
            spot("poh_menagerie_petfeeder_hotspot", 7, ""),
        )

    private fun hotspotsSuperiorGarden(): List<HotspotSpot> =
        listOf(
            spot("poh_superior_garden_hotspot_treering", 1, ""),
            spot("poh_superior_garden_hotspot_topiary", 2, ""),
            spot("poh_superior_garden_hotspot_pool", 3, ""),
            spot("poh_superior_garden_hotspot_theme_edge", 4, "_edge"),
            spot("poh_superior_garden_hotspot_theme_feature", 4, ""),
            spot("poh_superior_garden_hotspot_theme_innercorner", 4, "_innercorner"),
            spot("poh_superior_garden_hotspot_theme_outercorner", 4, "_outercorner"),
            spot("poh_superior_garden_hotspot_theme_path_1", 4, "_path_1"),
            spot("poh_superior_garden_hotspot_theme_path_2", 4, "_path_2"),
            spot("poh_superior_garden_hotspot_theme_path_3", 4, "_path_3"),
            spot("poh_superior_garden_hotspot_theme_pathcorner", 4, "_pathcorner"),
            spot("poh_superior_garden_hotspot_fence_middle", 5, "_middle"),
            spot("poh_superior_garden_hotspot_fence_post", 5, "_post"),
            spot("poh_superior_garden_hotspot_fence_post_m", 5, "_post_m"),
            spot("poh_superior_garden_hotspot_seating_a_left", 6, "_left"),
            spot("poh_superior_garden_hotspot_seating_a_right", 6, "_right"),
            spot("poh_superior_garden_hotspot_seating_b_left", 7, "_left"),
            spot("poh_superior_garden_hotspot_seating_b_right", 7, "_right"),
        )

    private fun hotspotsAchievementGallery(): List<HotspotSpot> =
        listOf(
            spot("poh_achievement_hotspot_altar", 1, ""),
            spot("poh_achievement_hotspot_log", 2, ""),
            spot("poh_achievement_hotspot_jewellerybox", 3, ""),
            spot("poh_achievement_hotspot_lair", 4, ""),
            spot("poh_achievement_hotspot_display", 5, ""),
            spot("poh_achievement_hotspot_questlist", 6, ""),
        )

    private fun hotspotsPortalNexus(): List<HotspotSpot> =
        listOf(
            spot("poh_telenexus_1", 1, ""),
            spot("poh_telenexus_2_corner", 2, "_corner"),
            spot("poh_telenexus_2_middle", 2, "_middle"),
            spot("poh_telenexus_2_side", 2, "_side"),
            spot("poh_telenexus_3", 3, ""),
            spot("poh_nexus_4_amulet", 4, ""),
            spot("poh_nexus_5_amulet", 5, ""),
        )

    private fun optionsGarden(): Map<Pair<HouseRoomType, Int>, List<FurnitureOption?>> =
        mapOf(
            (HouseRoomType.Garden to 1) to listOf(
                opt(100, mapOf("" to "loc.poh_exit_portal")),
                opt(100, mapOf("" to "loc.poh_crude_garden_centrepiece2")),
                opt(100, mapOf("" to "loc.poh_crude_garden_centrepiece3")),
                opt(150, mapOf("" to "loc.poh_crude_garden_centrepiece4")),
                opt(500, mapOf("" to "loc.poh_crude_garden_centrepiece5")),
                opt(500, mapOf("" to "loc.poh_crude_garden_centrepiece5"), hidden = true),
                opt(500, mapOf("" to "loc.poh_crude_garden_centrepiece5"), hidden = true),
                opt(0, mapOf("" to "loc.poh_greenman_statue_rot0")),
                null,
            ),
            (HouseRoomType.Garden to 2) to listOf(
                opt(31, mapOf("" to "loc.poh_big_tree1_4")),
                opt(44, mapOf("" to "loc.poh_big_tree2_4")),
                opt(70, mapOf("" to "loc.poh_big_tree3_4")),
                opt(100, mapOf("" to "loc.poh_big_tree4_4")),
                opt(122, mapOf("" to "loc.poh_big_tree5_4")),
                opt(141, mapOf("" to "loc.poh_big_tree6_4")),
                opt(223, mapOf("" to "loc.poh_big_tree7_4")),
            ),
            (HouseRoomType.Garden to 3) to listOf(
                opt(31, mapOf("" to "loc.poh_small_tree1_5")),
                opt(44, mapOf("" to "loc.poh_small_tree2_5")),
                opt(70, mapOf("" to "loc.poh_small_tree3_5")),
                opt(100, mapOf("" to "loc.poh_small_tree4_5")),
                opt(122, mapOf("" to "loc.poh_small_tree5_5")),
                opt(141, mapOf("" to "loc.poh_small_tree6_5")),
                opt(223, mapOf("" to "loc.poh_small_tree7_5")),
            ),
            (HouseRoomType.Garden to 4) to listOf(
                opt(31, mapOf("" to "loc.poh_plantbig1a")),
                opt(70, mapOf("" to "loc.poh_plantbig1b")),
                opt(100, mapOf("" to "loc.poh_plantbig1c")),
                opt(1, mapOf("" to "loc.hw20_poh_pumpkin_build2")),
                opt(0, mapOf("" to "loc.forestry_poh_beehive01_rot2")),
                opt(0, mapOf("" to "loc.forestry_poh_beehive02_rot2")),
                opt(0, mapOf("" to "loc.poh_greenman_statue_rot0")),
            ),
            (HouseRoomType.Garden to 5) to listOf(
                opt(31, mapOf("" to "loc.poh_plantbig2a")),
                opt(70, mapOf("" to "loc.poh_plantbig2b")),
                opt(100, mapOf("" to "loc.poh_plantbig2c")),
                opt(1, mapOf("" to "loc.hw20_poh_pumpkin_build2")),
                opt(0, mapOf("" to "loc.forestry_poh_beehive01_rot2")),
                opt(0, mapOf("" to "loc.forestry_poh_beehive02_rot2")),
                opt(0, mapOf("" to "loc.poh_greenman_statue_rot0")),
            ),
            (HouseRoomType.Garden to 6) to listOf(
                opt(31, mapOf("" to "loc.poh_plantbsmall1a")),
                opt(70, mapOf("" to "loc.poh_plantbsmall1b")),
                opt(100, mapOf("" to "loc.poh_plantbsmall1c")),
            ),
            (HouseRoomType.Garden to 7) to listOf(
                opt(31, mapOf("" to "loc.poh_plantbsmall2a")),
                opt(70, mapOf("" to "loc.poh_plantbsmall2b")),
                opt(100, mapOf("" to "loc.poh_plantbsmall2c")),
            ),
            (HouseRoomType.Garden to 8) to listOf(
                opt(651, mapOf("" to "loc.poh_tipjar")),
            ),
        )

    private fun optionsKitchen(): Map<Pair<HouseRoomType, Int>, List<FurnitureOption?>> =
        mapOf(
            (HouseRoomType.Kitchen to 3) to listOf(
                opt(87, mapOf("" to "loc.poh_barrel_1")),
                opt(91, mapOf("" to "loc.poh_barrel_2")),
                opt(184, mapOf("" to "loc.poh_barrel_3")),
                opt(184, mapOf("" to "loc.poh_barrel_4")),
                opt(224, mapOf("" to "loc.poh_barrel_5")),
                opt(224, mapOf("" to "loc.poh_barrel_6")),
            ),
            (HouseRoomType.Kitchen to 4) to listOf(
                opt(15, mapOf("" to "loc.poh_pet_1")),
                opt(58, mapOf("" to "loc.poh_pet_2")),
                opt(58, mapOf("" to "loc.poh_pet_3")),
            ),
            (HouseRoomType.Kitchen to 8) to listOf(
                opt(374, mapOf("" to "loc.poh_kitchen_rack_1")),
            ),
        )

    private fun optionsDiningRoom(): Map<Pair<HouseRoomType, Int>, List<FurnitureOption?>> =
        mapOf(
            (HouseRoomType.DiningRoom to 6) to listOf(
                opt(120, mapOf("" to "loc.poh_wall_deco_2")),
                opt(180, mapOf("" to "loc.poh_wall_deco_3")),
                opt(1020, mapOf("" to "loc.poh_wall_deco_1")),
                opt(0, mapOf("" to "loc.poh_greenman_wall_decoration")),
            ),
            (HouseRoomType.DiningRoom to 7) to listOf(
                opt(64, mapOf("" to "loc.poh_bellpull_1")),
                opt(120, mapOf("" to "loc.poh_bellpull_2")),
                opt(420, mapOf("" to "loc.poh_bellpull_3")),
            ),
        )

    private fun optionsBedroom(): Map<Pair<HouseRoomType, Int>, List<FurnitureOption?>> =
        mapOf(
            (HouseRoomType.Bedroom to 7) to listOf(
                opt(142, mapOf("" to "loc.poh_clock_1")),
                opt(202, mapOf("" to "loc.poh_clock_2")),
                opt(602, mapOf("" to "loc.poh_clock_3")),
                opt(595, mapOf("" to "loc.poh_servant_moneybag")),
            ),
        )

    private fun optionsGamesRoom(): Map<Pair<HouseRoomType, Int>, List<FurnitureOption?>> =
        mapOf(
            (HouseRoomType.GamesRoom to 2) to listOf(
                opt(360, mapOf("" to "loc.poh_mime_jester")),
                opt(800, mapOf("" to "loc.poh_fairy_house")),
                opt(1200, mapOf("" to "loc.poh_hangman_chest")),
            ),
            (HouseRoomType.GamesRoom to 4) to listOf(
                opt(240, mapOf("" to "loc.poh_prize_chest_oak_closed")),
                opt(660, mapOf("" to "loc.poh_prize_chest_teak_closed")),
                opt(860, mapOf("" to "loc.poh_prize_chest_mag_closed")),
            ),
            (HouseRoomType.GamesRoom to 5) to listOf(
                opt(100, mapOf("" to "loc.poh_tbt_clay_new")),
                opt(200, mapOf("" to "loc.poh_tbt_limestone_new")),
                opt(2000, mapOf("" to "loc.poh_tbt_marble_new")),
            ),
            (HouseRoomType.GamesRoom to 6) to listOf(
                opt(176, mapOf("" to "loc.poh_elemental_orb_1")),
                opt(252, mapOf("" to "loc.poh_elemental_orb_2")),
                opt(356, mapOf("" to "loc.poh_elemental_orb_3")),
            ),
            (HouseRoomType.GamesRoom to 7) to listOf(
                opt(120, mapOf("" to "loc.poh_stick+hoop1")),
                opt(290, mapOf("" to "loc.poh_dartboard2")),
                opt(600, mapOf("" to "loc.poh_archery_target1")),
            ),
        )

    private fun optionsSkillHall(): Map<Pair<HouseRoomType, Int>, List<FurnitureOption?>> =
        mapOf(
            (HouseRoomType.SkillHall to 1) to listOf(
                opt(60, mapOf("_corner" to "loc.poh_rugcorner2", "_middle" to "loc.poh_rugmiddle2", "_side" to "loc.poh_rugside2")),
                opt(360, mapOf("_corner" to "loc.poh_rugcorner3", "_middle" to "loc.poh_rugmiddle3", "_side" to "loc.poh_rugside3")),
                opt(680, mapOf("_stairs" to "loc.poh_stairs_3")),
                opt(980, mapOf("_stairs" to "loc.poh_stairs_4")),
                opt(1040, mapOf("_stairs" to "loc.poh_spiralstairs")),
                opt(3200, mapOf("_stairs" to "loc.poh_stairs_5")),
                opt(4400, mapOf("_stairs" to "loc.poh_spiralstairs_2")),
                opt(283, mapOf("_corner" to "loc.poh_deadman_rugcorner", "_middle" to "loc.poh_deadman_rugmiddle", "_side" to "loc.poh_deadman_rugside")),
                opt(82, mapOf("_corner" to "loc.poh_league5_rugcorner", "_middle" to "loc.poh_league5_rugmiddle", "_side" to "loc.poh_league5_rugside")),
            ),
            (HouseRoomType.SkillHall to 2) to listOf(
                opt(211, mapOf("" to "loc.poh_trophy_crawlinghand_teak"), hidden = true),
                opt(224, mapOf("" to "loc.poh_trophy_cockatrice_teak"), hidden = true),
                opt(243, mapOf("" to "loc.poh_trophy_basilisk_teak"), hidden = true),
                opt(357, mapOf("" to "loc.poh_trophy_kurask_gilded"), hidden = true),
                opt(389, mapOf("" to "loc.poh_trophy_abyssal_gilded"), hidden = true),
                opt(1103, mapOf("" to "loc.poh_trophy_kbd_gilded"), hidden = true),
                opt(1103, mapOf("" to "loc.poh_trophy_kalphitequeen_gilded"), hidden = true),
                opt(0, mapOf("" to "loc.poh_trophy_vorkath_gilded"), hidden = true),
                opt(0, mapOf("" to "loc.poh_trophy_alchemical_hydra_gilded"), hidden = true),
                opt(0, mapOf("" to "loc.poh_trophy_crawlinghand_mahogany"), hidden = true),
                opt(0, mapOf("" to "loc.poh_trophy_cockatrice_mahogany"), hidden = true),
                opt(0, mapOf("" to "loc.poh_trophy_basilisk_mahogany"), hidden = true),
                opt(0, mapOf("" to "loc.poh_trophy_crawlinghand_gilded"), hidden = true),
                opt(0, mapOf("" to "loc.poh_trophy_cockatrice_gilded"), hidden = true),
                opt(0, mapOf("" to "loc.poh_trophy_basilisk_gilded"), hidden = true),
                opt(0, mapOf("" to "loc.poh_trophy_kurask_gilded"), hidden = true),
                opt(0, mapOf("" to "loc.poh_trophy_abyssal_gilded"), hidden = true),
                opt(180, mapOf("" to "loc.poh_trophy_head_blank_teak")),
                opt(280, mapOf("" to "loc.poh_trophy_head_blank_mahogany")),
                opt(600, mapOf("" to "loc.poh_trophy_head_blank_gilded")),
            ),
            (HouseRoomType.SkillHall to 4) to listOf(
                opt(151, mapOf("" to "loc.poh_trophy_bass_oak"), hidden = true),
                opt(230, mapOf("" to "loc.poh_trophy_swordfish_teak"), hidden = true),
                opt(350, mapOf("" to "loc.poh_trophy_shark_mahogany"), hidden = true),
                opt(0, mapOf("" to "loc.poh_trophy_harpoonfish_teak"), hidden = true),
                opt(120, mapOf("" to "loc.poh_trophy_fish_blank_oak")),
                opt(180, mapOf("" to "loc.poh_trophy_fish_blank_teak")),
                opt(280, mapOf("" to "loc.poh_trophy_fish_blank_mahogany")),
                opt(0, mapOf("" to "loc.poh_trophy_bass_teak"), hidden = true),
                opt(0, mapOf("" to "loc.poh_trophy_bass_mahogany"), hidden = true),
                opt(0, mapOf("" to "loc.poh_trophy_swordfish_mahogany"), hidden = true),
                opt(0, mapOf("" to "loc.poh_trophy_harpoonfish_mahogany"), hidden = true),
                opt(281, mapOf("" to "loc.poh_trophy_giant_krill_teak"), hidden = true),
                opt(0, mapOf("" to "loc.poh_trophy_giant_krill_mahogany"), hidden = true),
                opt(0, mapOf("" to "loc.poh_trophy_haddock_teak"), hidden = true),
                opt(0, mapOf("" to "loc.poh_trophy_haddock_mahogany"), hidden = true),
                opt(0, mapOf("" to "loc.poh_trophy_yellowfin_teak"), hidden = true),
                opt(0, mapOf("" to "loc.poh_trophy_yellowfin_mahogany"), hidden = true),
                opt(0, mapOf("" to "loc.poh_trophy_halibut_mahogany"), hidden = true),
                opt(0, mapOf("" to "loc.poh_trophy_bluefin_mahogany"), hidden = true),
                opt(0, mapOf("" to "loc.poh_trophy_marlin_mahogany"), hidden = true),
            ),
            (HouseRoomType.SkillHall to 5) to listOf(
                opt(135, mapOf("" to "loc.poh_armour_mithril_5")),
                opt(150, mapOf("" to "loc.poh_armour_adamant_5")),
                opt(165, mapOf("" to "loc.poh_armour_rune_5")),
            ),
            (HouseRoomType.SkillHall to 6) to listOf(
                opt(135, mapOf("" to "loc.poh_armour_castlewars_red_6")),
                opt(150, mapOf("" to "loc.poh_armour_castlewars_white_6")),
                opt(165, mapOf("" to "loc.poh_armour_castlewars_gold_6")),
            ),
            (HouseRoomType.SkillHall to 7) to listOf(
                opt(190, mapOf("" to "loc.poh_display_case_rune1_6")),
                opt(212, mapOf("" to "loc.poh_display_case_rune2_6")),
                opt(247, mapOf("" to "loc.poh_display_case_rune3_6")),
            ),
        )

    private fun optionsSkillHallUpper(): Map<Pair<HouseRoomType, Int>, List<FurnitureOption?>> =
        mapOf(
            (HouseRoomType.SkillHallUpper to 1) to listOf(
                opt(60, mapOf("_corner" to "loc.poh_rugcorner2", "_middle" to "loc.poh_rugmiddle2", "_side" to "loc.poh_rugside2")),
                opt(360, mapOf("_corner" to "loc.poh_rugcorner3", "_middle" to "loc.poh_rugmiddle3", "_side" to "loc.poh_rugside3")),
                opt(680, mapOf("_stairs" to "loc.poh_stairstop_3")),
                opt(980, mapOf("_stairs" to "loc.poh_stairstop_4")),
                opt(1040, mapOf("_stairs" to "loc.poh_spiralstairs")),
                opt(3200, mapOf("_stairs" to "loc.poh_stairstop_5")),
                opt(4400, mapOf("_stairs" to "loc.poh_spiralstairs_2")),
                opt(283, mapOf("_corner" to "loc.poh_deadman_rugcorner", "_middle" to "loc.poh_deadman_rugmiddle", "_side" to "loc.poh_deadman_rugside")),
                opt(82, mapOf("_corner" to "loc.poh_league5_rugcorner", "_middle" to "loc.poh_league5_rugmiddle", "_side" to "loc.poh_league5_rugside")),
            ),
            (HouseRoomType.SkillHallUpper to 2) to listOf(
                opt(211, mapOf("" to "loc.poh_trophy_crawlinghand_teak"), hidden = true),
                opt(224, mapOf("" to "loc.poh_trophy_cockatrice_teak"), hidden = true),
                opt(243, mapOf("" to "loc.poh_trophy_basilisk_teak"), hidden = true),
                opt(357, mapOf("" to "loc.poh_trophy_kurask_gilded"), hidden = true),
                opt(389, mapOf("" to "loc.poh_trophy_abyssal_gilded"), hidden = true),
                opt(1103, mapOf("" to "loc.poh_trophy_kbd_gilded"), hidden = true),
                opt(1103, mapOf("" to "loc.poh_trophy_kalphitequeen_gilded"), hidden = true),
                opt(0, mapOf("" to "loc.poh_trophy_vorkath_gilded"), hidden = true),
                opt(0, mapOf("" to "loc.poh_trophy_alchemical_hydra_gilded"), hidden = true),
                opt(0, mapOf("" to "loc.poh_trophy_crawlinghand_mahogany"), hidden = true),
                opt(0, mapOf("" to "loc.poh_trophy_cockatrice_mahogany"), hidden = true),
                opt(0, mapOf("" to "loc.poh_trophy_basilisk_mahogany"), hidden = true),
                opt(0, mapOf("" to "loc.poh_trophy_crawlinghand_gilded"), hidden = true),
                opt(0, mapOf("" to "loc.poh_trophy_cockatrice_gilded"), hidden = true),
                opt(0, mapOf("" to "loc.poh_trophy_basilisk_gilded"), hidden = true),
                opt(0, mapOf("" to "loc.poh_trophy_kurask_gilded"), hidden = true),
                opt(0, mapOf("" to "loc.poh_trophy_abyssal_gilded"), hidden = true),
                opt(180, mapOf("" to "loc.poh_trophy_head_blank_teak")),
                opt(280, mapOf("" to "loc.poh_trophy_head_blank_mahogany")),
                opt(600, mapOf("" to "loc.poh_trophy_head_blank_gilded")),
            ),
            (HouseRoomType.SkillHallUpper to 4) to listOf(
                opt(151, mapOf("" to "loc.poh_trophy_bass_oak"), hidden = true),
                opt(230, mapOf("" to "loc.poh_trophy_swordfish_teak"), hidden = true),
                opt(350, mapOf("" to "loc.poh_trophy_shark_mahogany"), hidden = true),
                opt(0, mapOf("" to "loc.poh_trophy_harpoonfish_teak"), hidden = true),
                opt(120, mapOf("" to "loc.poh_trophy_fish_blank_oak")),
                opt(180, mapOf("" to "loc.poh_trophy_fish_blank_teak")),
                opt(280, mapOf("" to "loc.poh_trophy_fish_blank_mahogany")),
                opt(0, mapOf("" to "loc.poh_trophy_bass_teak"), hidden = true),
                opt(0, mapOf("" to "loc.poh_trophy_bass_mahogany"), hidden = true),
                opt(0, mapOf("" to "loc.poh_trophy_swordfish_mahogany"), hidden = true),
                opt(0, mapOf("" to "loc.poh_trophy_harpoonfish_mahogany"), hidden = true),
                opt(281, mapOf("" to "loc.poh_trophy_giant_krill_teak"), hidden = true),
                opt(0, mapOf("" to "loc.poh_trophy_giant_krill_mahogany"), hidden = true),
                opt(0, mapOf("" to "loc.poh_trophy_haddock_teak"), hidden = true),
                opt(0, mapOf("" to "loc.poh_trophy_haddock_mahogany"), hidden = true),
                opt(0, mapOf("" to "loc.poh_trophy_yellowfin_teak"), hidden = true),
                opt(0, mapOf("" to "loc.poh_trophy_yellowfin_mahogany"), hidden = true),
                opt(0, mapOf("" to "loc.poh_trophy_halibut_mahogany"), hidden = true),
                opt(0, mapOf("" to "loc.poh_trophy_bluefin_mahogany"), hidden = true),
                opt(0, mapOf("" to "loc.poh_trophy_marlin_mahogany"), hidden = true),
            ),
            (HouseRoomType.SkillHallUpper to 5) to listOf(
                opt(135, mapOf("" to "loc.poh_armour_mithril_5")),
                opt(150, mapOf("" to "loc.poh_armour_adamant_5")),
                opt(165, mapOf("" to "loc.poh_armour_rune_5")),
            ),
            (HouseRoomType.SkillHallUpper to 6) to listOf(
                opt(135, mapOf("" to "loc.poh_armour_castlewars_red_6")),
                opt(150, mapOf("" to "loc.poh_armour_castlewars_white_6")),
                opt(165, mapOf("" to "loc.poh_armour_castlewars_gold_6")),
            ),
            (HouseRoomType.SkillHallUpper to 7) to listOf(
                opt(190, mapOf("" to "loc.poh_display_case_rune1_6")),
                opt(212, mapOf("" to "loc.poh_display_case_rune2_6")),
                opt(247, mapOf("" to "loc.poh_display_case_rune3_6")),
            ),
        )

    private fun optionsQuestHall(): Map<Pair<HouseRoomType, Int>, List<FurnitureOption?>> =
        mapOf(
            (HouseRoomType.QuestHall to 1) to listOf(
                opt(60, mapOf("_corner" to "loc.poh_rugcorner2", "_middle" to "loc.poh_rugmiddle2", "_side" to "loc.poh_rugside2")),
                opt(360, mapOf("_corner" to "loc.poh_rugcorner3", "_middle" to "loc.poh_rugmiddle3", "_side" to "loc.poh_rugside3")),
                opt(680, mapOf("_stairs" to "loc.poh_stairs_3")),
                opt(980, mapOf("_stairs" to "loc.poh_stairs_4")),
                opt(1040, mapOf("_stairs" to "loc.poh_spiralstairs")),
                opt(3200, mapOf("_stairs" to "loc.poh_stairs_5")),
                opt(4400, mapOf("_stairs" to "loc.poh_spiralstairs_2")),
                opt(283, mapOf("_corner" to "loc.poh_deadman_rugcorner", "_middle" to "loc.poh_deadman_rugmiddle", "_side" to "loc.poh_deadman_rugside")),
                opt(82, mapOf("_corner" to "loc.poh_league5_rugcorner", "_middle" to "loc.poh_league5_rugmiddle", "_side" to "loc.poh_league5_rugside")),
            ),
            (HouseRoomType.QuestHall to 2) to listOf(
                opt(211, mapOf("" to "loc.poh_portrait_kingarthur_1")),
                opt(211, mapOf("" to "loc.poh_portrait_elena_1")),
                opt(211, mapOf("" to "loc.poh_portrait_giantdwarf_1")),
                opt(311, mapOf("" to "loc.poh_portrait_prince+princess_1")),
            ),
            (HouseRoomType.QuestHall to 3) to listOf(
                opt(314, mapOf("" to "loc.poh_landscape_lumbridge_1")),
                opt(314, mapOf("" to "loc.poh_landscape_desert_1")),
                opt(314, mapOf("" to "loc.poh_landscape_morytania_1")),
                opt(464, mapOf("" to "loc.poh_landscape_karamja_1")),
                opt(464, mapOf("" to "loc.poh_landscape_istafar_1")),
            ),
            (HouseRoomType.QuestHall to 4) to listOf(
                opt(280, mapOf("" to "loc.poh_trophy_antidragonbreath_4")),
                opt(290, mapOf("" to "loc.poh_trophy_amuletofglory_4")),
                opt(300, mapOf("" to "loc.poh_trophy_legendscape_4")),
                opt(370, mapOf("" to "loc.poh_trophy_mythical_cape")),
            ),
            (HouseRoomType.QuestHall to 5) to listOf(
                opt(187, mapOf("" to "loc.poh_trophy_silverlight_5")),
                opt(194, mapOf("" to "loc.poh_trophy_excalibur_5")),
                opt(202, mapOf("" to "loc.poh_trophy_darklight_5")),
            ),
            (HouseRoomType.QuestHall to 6) to listOf(
                opt(211, mapOf("" to "loc.poh_wall_map_freearea")),
                opt(451, mapOf("" to "loc.poh_wall_map_world")),
                opt(591, mapOf("" to "loc.poh_wall_map_world+underground")),
            ),
            (HouseRoomType.QuestHall to 7) to listOf(
                opt(115, mapOf("" to "loc.poh_bookcase1")),
                opt(180, mapOf("" to "loc.poh_bookcase2")),
                opt(420, mapOf("" to "loc.poh_bookcase3")),
            ),
        )

    private fun optionsQuestHallUpper(): Map<Pair<HouseRoomType, Int>, List<FurnitureOption?>> =
        mapOf(
            (HouseRoomType.QuestHallUpper to 1) to listOf(
                opt(60, mapOf("_corner" to "loc.poh_rugcorner2", "_middle" to "loc.poh_rugmiddle2", "_side" to "loc.poh_rugside2")),
                opt(360, mapOf("_corner" to "loc.poh_rugcorner3", "_middle" to "loc.poh_rugmiddle3", "_side" to "loc.poh_rugside3")),
                opt(680, mapOf("_stairs" to "loc.poh_stairstop_3")),
                opt(980, mapOf("_stairs" to "loc.poh_stairstop_4")),
                opt(1040, mapOf("_stairs" to "loc.poh_spiralstairs")),
                opt(3200, mapOf("_stairs" to "loc.poh_stairstop_5")),
                opt(4400, mapOf("_stairs" to "loc.poh_spiralstairs_2")),
                opt(283, mapOf("_corner" to "loc.poh_deadman_rugcorner", "_middle" to "loc.poh_deadman_rugmiddle", "_side" to "loc.poh_deadman_rugside")),
                opt(82, mapOf("_corner" to "loc.poh_league5_rugcorner", "_middle" to "loc.poh_league5_rugmiddle", "_side" to "loc.poh_league5_rugside")),
            ),
            (HouseRoomType.QuestHallUpper to 2) to listOf(
                opt(211, mapOf("" to "loc.poh_portrait_kingarthur_1")),
                opt(211, mapOf("" to "loc.poh_portrait_elena_1")),
                opt(211, mapOf("" to "loc.poh_portrait_giantdwarf_1")),
                opt(311, mapOf("" to "loc.poh_portrait_prince+princess_1")),
            ),
            (HouseRoomType.QuestHallUpper to 3) to listOf(
                opt(314, mapOf("" to "loc.poh_landscape_lumbridge_1")),
                opt(314, mapOf("" to "loc.poh_landscape_desert_1")),
                opt(314, mapOf("" to "loc.poh_landscape_morytania_1")),
                opt(464, mapOf("" to "loc.poh_landscape_karamja_1")),
                opt(464, mapOf("" to "loc.poh_landscape_istafar_1")),
            ),
            (HouseRoomType.QuestHallUpper to 4) to listOf(
                opt(280, mapOf("" to "loc.poh_trophy_antidragonbreath_4")),
                opt(290, mapOf("" to "loc.poh_trophy_amuletofglory_4")),
                opt(300, mapOf("" to "loc.poh_trophy_legendscape_4")),
                opt(370, mapOf("" to "loc.poh_trophy_mythical_cape")),
            ),
            (HouseRoomType.QuestHallUpper to 5) to listOf(
                opt(187, mapOf("" to "loc.poh_trophy_silverlight_5")),
                opt(194, mapOf("" to "loc.poh_trophy_excalibur_5")),
                opt(202, mapOf("" to "loc.poh_trophy_darklight_5")),
            ),
            (HouseRoomType.QuestHallUpper to 6) to listOf(
                opt(211, mapOf("" to "loc.poh_wall_map_freearea")),
                opt(451, mapOf("" to "loc.poh_wall_map_world")),
                opt(591, mapOf("" to "loc.poh_wall_map_world+underground")),
            ),
            (HouseRoomType.QuestHallUpper to 7) to listOf(
                opt(115, mapOf("" to "loc.poh_bookcase1")),
                opt(180, mapOf("" to "loc.poh_bookcase2")),
                opt(420, mapOf("" to "loc.poh_bookcase3")),
            ),
        )

    private fun optionsWorkshop(): Map<Pair<HouseRoomType, Int>, List<FurnitureOption?>> =
        mapOf(
            (HouseRoomType.Workshop to 1) to listOf(
                opt(145, mapOf("" to "loc.poh_workbench_1", "_stool" to "loc.poh_stool_1")),
                opt(300, mapOf("" to "loc.poh_workbench_2", "_stool" to "loc.poh_stool_1")),
                opt(440, mapOf("" to "loc.poh_workbench_3", "_stool" to "loc.poh_stool_1")),
                opt(750, mapOf("" to "loc.poh_workbench_4", "_stool" to "loc.poh_stool_1"), upgrade = true),
                opt(1000, mapOf("" to "loc.poh_workbench_5", "_stool" to "loc.poh_stool_1"), upgrade = true),
            ),
            (HouseRoomType.Workshop to 2) to listOf(
                opt(240, mapOf("" to "loc.poh_clockmaking_1", "_stool" to "loc.poh_stool_2")),
                opt(100, mapOf("" to "loc.poh_clockmaking_2", "_stool" to "loc.poh_stool_2"), upgrade = true),
                opt(175, mapOf("" to "loc.poh_clockmaking_3", "_stool" to "loc.poh_stool_2"), upgrade = true),
                opt(240, mapOf("" to "loc.poh_clockmaking_4", "_stool" to "loc.poh_stool_2"), upgrade = true),
            ),
            (HouseRoomType.Workshop to 3) to listOf(
                opt(120, mapOf("_a" to "loc.poh_tools1")),
                opt(120, mapOf("_a" to "loc.poh_tools1", "_b" to "loc.poh_tools2"), upgrade = true),
                opt(120, mapOf("_a" to "loc.poh_tools1", "_b" to "loc.poh_tools2", "_c" to "loc.poh_tools3"), upgrade = true),
                opt(120, mapOf("_a" to "loc.poh_tools1", "_b" to "loc.poh_tools2", "_c" to "loc.poh_tools3", "_d" to "loc.poh_tools4"), upgrade = true),
                opt(120, mapOf("_a" to "loc.poh_tools1", "_b" to "loc.poh_tools2", "_c" to "loc.poh_tools3", "_d" to "loc.poh_tools4", "_e" to "loc.poh_tools5"), upgrade = true),
            ),
            (HouseRoomType.Workshop to 4) to listOf(
                opt(120, mapOf("" to "loc.poh_repair_1")),
                opt(260, mapOf("" to "loc.poh_repair_2")),
                opt(500, mapOf("" to "loc.poh_repair_3")),
            ),
            (HouseRoomType.Workshop to 5) to listOf(
                opt(120, mapOf("" to "loc.poh_repair_4")),
                opt(240, mapOf("" to "loc.poh_repair_5")),
                opt(510, mapOf("" to "loc.poh_repair_6")),
            ),
        )

    private fun optionsStudy(): Map<Pair<HouseRoomType, Int>, List<FurnitureOption?>> =
        mapOf(
            (HouseRoomType.Study to 1) to listOf(
                opt(60, mapOf("" to "loc.poh_lectern_1")),
                opt(120, mapOf("" to "loc.poh_lectern_2")),
                opt(120, mapOf("" to "loc.poh_lectern_3")),
                opt(180, mapOf("" to "loc.poh_lectern_4")),
                opt(180, mapOf("" to "loc.poh_lectern_5")),
                opt(580, mapOf("" to "loc.poh_lectern_6")),
                opt(580, mapOf("" to "loc.poh_lectern_7")),
                opt(1800, mapOf("" to "loc.poh_lectern_8")),
            ),
            (HouseRoomType.Study to 2) to listOf(
                opt(180, mapOf("" to "loc.poh_globe_1")),
                opt(270, mapOf("" to "loc.poh_globe_2")),
                opt(570, mapOf("" to "loc.poh_globe_3")),
                opt(570, mapOf("" to "loc.poh_globe_4")),
                opt(960, mapOf("" to "loc.poh_globe_5")),
                opt(1320, mapOf("" to "loc.poh_globe_6")),
                opt(1420, mapOf("" to "loc.poh_globe_7")),
            ),
            (HouseRoomType.Study to 4) to listOf(
                opt(280, mapOf("" to "loc.poh_crystalball_1")),
                opt(580, mapOf("" to "loc.poh_crystalball_2")),
                opt(890, mapOf("" to "loc.poh_crystalball_3")),
            ),
            (HouseRoomType.Study to 5) to listOf(
                opt(30, mapOf("" to "loc.poh_wallchart_1")),
                opt(45, mapOf("" to "loc.poh_wallchart_2")),
                opt(60, mapOf("" to "loc.poh_wallchart_3")),
                opt(16, mapOf("" to "loc.poh_wallchart_4")),
            ),
            (HouseRoomType.Study to 6) to listOf(
                opt(121, mapOf("" to "loc.poh_telescope_1")),
                opt(181, mapOf("" to "loc.poh_telescope_2")),
                opt(580, mapOf("" to "loc.poh_telescope_3")),
            ),
            (HouseRoomType.Study to 7) to listOf(
                opt(115, mapOf("" to "loc.poh_bookcase1")),
                opt(180, mapOf("" to "loc.poh_bookcase2")),
                opt(420, mapOf("" to "loc.poh_bookcase3")),
            ),
        )

    private fun optionsThroneRoom(): Map<Pair<HouseRoomType, Int>, List<FurnitureOption?>> =
        mapOf(
            (HouseRoomType.ThroneRoom to 1) to listOf(
                opt(800, mapOf("" to "loc.poh_throne_1")),
                opt(1450, mapOf("" to "loc.poh_throne_2")),
                opt(2200, mapOf("" to "loc.poh_throne_3")),
                opt(2600, mapOf("" to "loc.poh_throne_4")),
                opt(7003, mapOf("" to "loc.poh_throne_5")),
                opt(15000, mapOf("" to "loc.poh_throne_6")),
                opt(25000, mapOf("" to "loc.poh_throne_7")),
                opt(31, mapOf("" to "loc.poh_throne_8"), hidden = true),
            ),
            (HouseRoomType.ThroneRoom to 2) to listOf(
                opt(700, mapOf("" to "loc.poh_floordecor_rimmington")),
                opt(1100, mapOf("" to "loc.poh_cage_throneroom")),
                opt(770, mapOf("" to "loc.poh_floordecor_rimmington")),
                opt(2700, mapOf("" to "loc.poh_magic_cage_lesser")),
                opt(4700, mapOf("" to "loc.poh_magic_cage_greater")),
            ),
            (HouseRoomType.ThroneRoom to 3) to listOf(
                opt(120, mapOf("" to "loc.poh_wall_deco_2")),
                opt(180, mapOf("" to "loc.poh_wall_deco_3")),
                opt(1020, mapOf("" to "loc.poh_wall_deco_1")),
                opt(120, mapOf("" to "loc.poh_round_shield_dragon")),
                opt(360, mapOf("" to "loc.poh_square_shield_dragon")),
                opt(420, mapOf("" to "loc.poh_kite_shield_dragon")),
                opt(420, mapOf("" to "loc.poh_kite_shield_dragon"), hidden = true),
                opt(0, mapOf("" to "loc.poh_greenman_wall_decoration")),
            ),
            (HouseRoomType.ThroneRoom to 4) to listOf(
                opt(300, mapOf("" to "loc.poh_lever_oak_4")),
                opt(450, mapOf("" to "loc.poh_lever_teak_4")),
                opt(700, mapOf("" to "loc.poh_lever_mag_4")),
            ),
            (HouseRoomType.ThroneRoom to 5) to listOf(
                opt(360, mapOf("" to "loc.poh_diningchairs_5")),
                opt(560, mapOf("" to "loc.poh_diningchairs_6")),
                opt(1760, mapOf("" to "loc.poh_diningchairs_7")),
            ),
            (HouseRoomType.ThroneRoom to 6) to listOf(
                opt(360, mapOf("" to "loc.poh_diningchairs_5")),
                opt(560, mapOf("" to "loc.poh_diningchairs_6")),
                opt(1760, mapOf("" to "loc.poh_diningchairs_7")),
            ),
            (HouseRoomType.ThroneRoom to 7) to listOf(
                opt(300, mapOf("" to "loc.poh_trapdoor_oak_7")),
                opt(450, mapOf("" to "loc.poh_trapdoor_teak_7")),
                opt(700, mapOf("" to "loc.poh_trapdoor_mag_7")),
            ),
        )

    private fun optionsOubliette(): Map<Pair<HouseRoomType, Int>, List<FurnitureOption?>> =
        mapOf(
            (HouseRoomType.Oubliette to 1) to listOf(
                opt(623, mapOf("_corner" to "loc.poh_oubliette_spikes_corner", "_middle" to "loc.poh_oubliette_spikes_mid", "_side" to "loc.poh_oubliette_spikes_side")),
                opt(326, mapOf("_corner" to "loc.poh_oubliette_pool_corner", "_middle" to "loc.poh_oubliette_pool_mid", "_side" to "loc.poh_oubliette_pool_side")),
                opt(357, mapOf("_middle" to "loc.poh_oubliette_floor_fire")),
                opt(387, mapOf("_type8_ogre" to "loc.poh_oub_monster1")),
            ),
            (HouseRoomType.Oubliette to 2) to listOf(
                opt(640, mapOf("_door" to "loc.poh_cage_dungeon_oak_door", "_front" to "loc.poh_cage_dungeon_oak")),
                opt(800, mapOf("_door" to "loc.poh_cage_dungeon_oak+steel_door", "_front" to "loc.poh_cage_dungeon_oak+steel")),
                opt(400, mapOf("_door" to "loc.poh_cage_dungeon_steel_door", "_front" to "loc.poh_cage_dungeon_steel")),
                opt(500, mapOf("_door" to "loc.poh_cage_dungeon_steel+spikes_door", "_front" to "loc.poh_cage_dungeon_steel+spikes")),
                opt(603, mapOf("_door" to "loc.poh_cage_dungeon_bones_door", "_front" to "loc.poh_cage_dungeon_bones")),
            ),
            (HouseRoomType.Oubliette to 3) to listOf(
                opt(223, mapOf("" to "loc.poh_skeleton")),
                opt(273, mapOf("" to "loc.poh_guarddog")),
                opt(316, mapOf("" to "loc.poh_hobgoblin")),
                opt(387, mapOf("" to "loc.poh_babyreddragon")),
                opt(447, mapOf("" to "loc.poh_giantspider")),
                opt(1000, mapOf("" to "loc.poh_troll")),
                opt(2236, mapOf("" to "loc.poh_hellhound")),
            ),
            (HouseRoomType.Oubliette to 4) to listOf(
                opt(243, mapOf("" to "loc.poh_dungeon_candle")),
                opt(244, mapOf("" to "loc.poh_dungeon_torch")),
                opt(246, mapOf("" to "loc.poh_dungeon_skulltorch")),
            ),
            (HouseRoomType.Oubliette to 5) to listOf(
                opt(300, mapOf("" to "loc.poh_dungeon_ladder_oak")),
                opt(450, mapOf("" to "loc.poh_dungeon_ladder_teak")),
                opt(700, mapOf("" to "loc.poh_dungeon_ladder_mag")),
            ),
            (HouseRoomType.Oubliette to 7) to listOf(
                opt(4, mapOf("" to "loc.poh_dungeon_walldecor_blood")),
                opt(120, mapOf("" to "loc.poh_dungeon_walldecor_pipe")),
                opt(3, mapOf("" to "loc.poh_dungeon_walldecor_skeleton")),
            ),
        )

    private fun optionsDungeonCorridor(): Map<Pair<HouseRoomType, Int>, List<FurnitureOption?>> =
        mapOf(
            (HouseRoomType.DungeonCorridor to 1) to listOf(
                opt(223, mapOf("" to "loc.poh_skeleton")),
                opt(273, mapOf("" to "loc.poh_guarddog")),
                opt(316, mapOf("" to "loc.poh_hobgoblin")),
                opt(387, mapOf("" to "loc.poh_babyreddragon")),
                opt(447, mapOf("" to "loc.poh_giantspider")),
                opt(1000, mapOf("" to "loc.poh_troll")),
                opt(2236, mapOf("" to "loc.poh_hellhound")),
            ),
            (HouseRoomType.DungeonCorridor to 2) to listOf(
                opt(223, mapOf("" to "loc.poh_trap_1")),
                opt(273, mapOf("" to "loc.poh_trap_2")),
                opt(316, mapOf("" to "loc.poh_trap_3")),
                opt(387, mapOf("" to "loc.poh_trap_4")),
                opt(447, mapOf("" to "loc.poh_trap_5")),
            ),
            (HouseRoomType.DungeonCorridor to 3) to listOf(
                opt(223, mapOf("" to "loc.poh_trap_1")),
                opt(273, mapOf("" to "loc.poh_trap_2")),
                opt(316, mapOf("" to "loc.poh_trap_3")),
                opt(387, mapOf("" to "loc.poh_trap_4")),
                opt(447, mapOf("" to "loc.poh_trap_5")),
            ),
            (HouseRoomType.DungeonCorridor to 4) to listOf(
                opt(600, mapOf("_l" to "loc.poh_dungeon_ldoor_oak", "_r" to "loc.poh_dungeon_rdoor_oak")),
                opt(800, mapOf("_l" to "loc.poh_dungeon_ldoor_steel", "_r" to "loc.poh_dungeon_rdoor_steel")),
                opt(2000, mapOf("_l" to "loc.poh_dungeon_ldoor_marble", "_r" to "loc.poh_dungeon_rdoor_marble")),
            ),
            (HouseRoomType.DungeonCorridor to 5) to listOf(
                opt(600, mapOf("_l" to "loc.poh_dungeon_ldoor_oak", "_r" to "loc.poh_dungeon_rdoor_oak")),
                opt(800, mapOf("_l" to "loc.poh_dungeon_ldoor_steel", "_r" to "loc.poh_dungeon_rdoor_steel")),
                opt(2000, mapOf("_l" to "loc.poh_dungeon_ldoor_marble", "_r" to "loc.poh_dungeon_rdoor_marble")),
            ),
            (HouseRoomType.DungeonCorridor to 6) to listOf(
                opt(243, mapOf("" to "loc.poh_dungeon_candle")),
                opt(244, mapOf("" to "loc.poh_dungeon_torch")),
                opt(246, mapOf("" to "loc.poh_dungeon_skulltorch")),
            ),
            (HouseRoomType.DungeonCorridor to 7) to listOf(
                opt(4, mapOf("" to "loc.poh_dungeon_walldecor_blood")),
                opt(120, mapOf("" to "loc.poh_dungeon_walldecor_pipe")),
                opt(3, mapOf("" to "loc.poh_dungeon_walldecor_skeleton")),
            ),
        )

    private fun optionsDungeonJunction(): Map<Pair<HouseRoomType, Int>, List<FurnitureOption?>> =
        mapOf(
            (HouseRoomType.DungeonJunction to 1) to listOf(
                opt(223, mapOf("" to "loc.poh_skeleton")),
                opt(273, mapOf("" to "loc.poh_guarddog")),
                opt(316, mapOf("" to "loc.poh_hobgoblin")),
                opt(387, mapOf("" to "loc.poh_babyreddragon")),
                opt(447, mapOf("" to "loc.poh_giantspider")),
                opt(1000, mapOf("" to "loc.poh_troll")),
                opt(2236, mapOf("" to "loc.poh_hellhound")),
            ),
            (HouseRoomType.DungeonJunction to 2) to listOf(
                opt(223, mapOf("" to "loc.poh_trap_1")),
                opt(273, mapOf("" to "loc.poh_trap_2")),
                opt(316, mapOf("" to "loc.poh_trap_3")),
                opt(387, mapOf("" to "loc.poh_trap_4")),
                opt(447, mapOf("" to "loc.poh_trap_5")),
            ),
            (HouseRoomType.DungeonJunction to 3) to listOf(
                opt(223, mapOf("" to "loc.poh_trap_1")),
                opt(273, mapOf("" to "loc.poh_trap_2")),
                opt(316, mapOf("" to "loc.poh_trap_3")),
                opt(387, mapOf("" to "loc.poh_trap_4")),
                opt(447, mapOf("" to "loc.poh_trap_5")),
            ),
            (HouseRoomType.DungeonJunction to 4) to listOf(
                opt(600, mapOf("_l" to "loc.poh_dungeon_ldoor_oak", "_r" to "loc.poh_dungeon_rdoor_oak")),
                opt(800, mapOf("_l" to "loc.poh_dungeon_ldoor_steel", "_r" to "loc.poh_dungeon_rdoor_steel")),
                opt(2000, mapOf("_l" to "loc.poh_dungeon_ldoor_marble", "_r" to "loc.poh_dungeon_rdoor_marble")),
            ),
            (HouseRoomType.DungeonJunction to 5) to listOf(
                opt(600, mapOf("_l" to "loc.poh_dungeon_ldoor_oak", "_r" to "loc.poh_dungeon_rdoor_oak")),
                opt(800, mapOf("_l" to "loc.poh_dungeon_ldoor_steel", "_r" to "loc.poh_dungeon_rdoor_steel")),
                opt(2000, mapOf("_l" to "loc.poh_dungeon_ldoor_marble", "_r" to "loc.poh_dungeon_rdoor_marble")),
            ),
            (HouseRoomType.DungeonJunction to 6) to listOf(
                opt(243, mapOf("" to "loc.poh_dungeon_candle")),
                opt(244, mapOf("" to "loc.poh_dungeon_torch")),
                opt(246, mapOf("" to "loc.poh_dungeon_skulltorch")),
            ),
            (HouseRoomType.DungeonJunction to 7) to listOf(
                opt(4, mapOf("" to "loc.poh_dungeon_walldecor_blood")),
                opt(120, mapOf("" to "loc.poh_dungeon_walldecor_pipe")),
                opt(3, mapOf("" to "loc.poh_dungeon_walldecor_skeleton")),
            ),
        )

    private fun optionsDungeonStairs(): Map<Pair<HouseRoomType, Int>, List<FurnitureOption?>> =
        mapOf(
            (HouseRoomType.DungeonStairs to 1) to listOf(
                opt(60, mapOf("_corner" to "loc.poh_rugcorner2", "_middle" to "loc.poh_rugmiddle2", "_side" to "loc.poh_rugside2")),
                opt(360, mapOf("_corner" to "loc.poh_rugcorner3", "_middle" to "loc.poh_rugmiddle3", "_side" to "loc.poh_rugside3")),
                opt(680, mapOf("_stairs" to "loc.poh_stairs_3")),
                opt(980, mapOf("_stairs" to "loc.poh_stairs_4")),
                opt(1040, mapOf("_stairs" to "loc.poh_spiralstairs")),
                opt(3200, mapOf("_stairs" to "loc.poh_stairs_5")),
                opt(4400, mapOf("_stairs" to "loc.poh_spiralstairs_2")),
                opt(283, mapOf("_corner" to "loc.poh_deadman_rugcorner", "_middle" to "loc.poh_deadman_rugmiddle", "_side" to "loc.poh_deadman_rugside")),
                opt(82, mapOf("_corner" to "loc.poh_league5_rugcorner", "_middle" to "loc.poh_league5_rugmiddle", "_side" to "loc.poh_league5_rugside")),
            ),
            (HouseRoomType.DungeonStairs to 2) to listOf(
                opt(223, mapOf("" to "loc.poh_skeleton")),
                opt(273, mapOf("" to "loc.poh_guarddog")),
                opt(316, mapOf("" to "loc.poh_hobgoblin")),
                opt(387, mapOf("" to "loc.poh_babyreddragon")),
                opt(447, mapOf("" to "loc.poh_giantspider")),
                opt(1000, mapOf("" to "loc.poh_troll")),
                opt(2236, mapOf("" to "loc.poh_hellhound")),
            ),
            (HouseRoomType.DungeonStairs to 3) to listOf(
                opt(223, mapOf("" to "loc.poh_skeleton")),
                opt(273, mapOf("" to "loc.poh_guarddog")),
                opt(316, mapOf("" to "loc.poh_hobgoblin")),
                opt(387, mapOf("" to "loc.poh_babyreddragon")),
                opt(447, mapOf("" to "loc.poh_giantspider")),
                opt(1000, mapOf("" to "loc.poh_troll")),
                opt(2236, mapOf("" to "loc.poh_hellhound")),
            ),
            (HouseRoomType.DungeonStairs to 4) to listOf(
                opt(600, mapOf("_l" to "loc.poh_dungeon_ldoor_oak", "_r" to "loc.poh_dungeon_rdoor_oak")),
                opt(800, mapOf("_l" to "loc.poh_dungeon_ldoor_steel", "_r" to "loc.poh_dungeon_rdoor_steel")),
                opt(2000, mapOf("_l" to "loc.poh_dungeon_ldoor_marble", "_r" to "loc.poh_dungeon_rdoor_marble")),
            ),
            (HouseRoomType.DungeonStairs to 5) to listOf(
                opt(600, mapOf("_l" to "loc.poh_dungeon_ldoor_oak", "_r" to "loc.poh_dungeon_rdoor_oak")),
                opt(800, mapOf("_l" to "loc.poh_dungeon_ldoor_steel", "_r" to "loc.poh_dungeon_rdoor_steel")),
                opt(2000, mapOf("_l" to "loc.poh_dungeon_ldoor_marble", "_r" to "loc.poh_dungeon_rdoor_marble")),
            ),
            (HouseRoomType.DungeonStairs to 6) to listOf(
                opt(243, mapOf("" to "loc.poh_dungeon_candle")),
                opt(244, mapOf("" to "loc.poh_dungeon_torch")),
                opt(246, mapOf("" to "loc.poh_dungeon_skulltorch")),
            ),
            (HouseRoomType.DungeonStairs to 7) to listOf(
                opt(4, mapOf("" to "loc.poh_dungeon_walldecor_blood")),
                opt(120, mapOf("" to "loc.poh_dungeon_walldecor_pipe")),
                opt(3, mapOf("" to "loc.poh_dungeon_walldecor_skeleton")),
            ),
        )

    private fun optionsTreasureRoom(): Map<Pair<HouseRoomType, Int>, List<FurnitureOption?>> =
        mapOf(
            (HouseRoomType.TreasureRoom to 1) to listOf(
                opt(143, mapOf("" to "loc.poh_treasure_woodencrate")),
                opt(340, mapOf("" to "loc.poh_treasure_oak_chest")),
                opt(530, mapOf("" to "loc.poh_treasure_teak_chest")),
                opt(1000, mapOf("" to "loc.poh_treasure_mag_chest")),
                opt(1000, mapOf("" to "loc.poh_treasure_magic_chest")),
            ),
            (HouseRoomType.TreasureRoom to 2) to listOf(
                opt(707, mapOf("" to "loc.poh_demon")),
                opt(866, mapOf("" to "loc.poh_kalphite_soldier")),
                opt(2236, mapOf("" to "loc.poh_tok_xil")),
                opt(2738, mapOf("" to "loc.poh_dagganoth")),
                opt(3162, mapOf("" to "loc.poh_steel_dragon")),
                opt(5000, mapOf("" to "loc.poh_rune_dragon")),
            ),
            (HouseRoomType.TreasureRoom to 4) to listOf(
                opt(600, mapOf("_l" to "loc.poh_dungeon_ldoor_oak", "_r" to "loc.poh_dungeon_rdoor_oak")),
                opt(800, mapOf("_l" to "loc.poh_dungeon_ldoor_steel", "_r" to "loc.poh_dungeon_rdoor_steel")),
                opt(2000, mapOf("_l" to "loc.poh_dungeon_ldoor_marble", "_r" to "loc.poh_dungeon_rdoor_marble")),
            ),
            (HouseRoomType.TreasureRoom to 5) to listOf(
                opt(120, mapOf("" to "loc.poh_round_shield_dragon")),
                opt(360, mapOf("" to "loc.poh_square_shield_dragon")),
                opt(420, mapOf("" to "loc.poh_kite_shield_dragon")),
            ),
            (HouseRoomType.TreasureRoom to 6) to listOf(
                opt(243, mapOf("" to "loc.poh_dungeon_candle")),
                opt(244, mapOf("" to "loc.poh_dungeon_torch")),
                opt(246, mapOf("" to "loc.poh_dungeon_skulltorch")),
            ),
            (HouseRoomType.TreasureRoom to 7) to listOf(
                opt(4, mapOf("" to "loc.poh_dungeon_walldecor_blood")),
                opt(120, mapOf("" to "loc.poh_dungeon_walldecor_pipe")),
                opt(3, mapOf("" to "loc.poh_dungeon_walldecor_skeleton")),
            ),
        )

    private fun optionsFormalGarden(): Map<Pair<HouseRoomType, Int>, List<FurnitureOption?>> =
        mapOf(
            (HouseRoomType.FormalGarden to 1) to listOf(
                opt(100, mapOf("" to "loc.poh_exit_portal")),
                opt(1200, mapOf("" to "loc.poh_posh_garden_centrepiece2")),
                opt(500, mapOf("" to "loc.poh_crude_garden_centrepiece5")),
                opt(500, mapOf("" to "loc.poh_posh_garden_centrepiece3")),
                opt(1000, mapOf("" to "loc.poh_posh_garden_centrepiece4")),
                opt(1500, mapOf("" to "loc.poh_posh_garden_centrepiece5")),
                opt(500, mapOf("" to "loc.poh_crude_garden_centrepiece5"), hidden = true),
                opt(0, mapOf("" to "loc.poh_greenman_statue_rot0")),
                null,
            ),
            (HouseRoomType.FormalGarden to 2) to listOf(
                opt(100, mapOf("" to "loc.poh_fencing1")),
                opt(280, mapOf("" to "loc.poh_fencing2")),
                opt(200, mapOf("" to "loc.poh_fencing3")),
                opt(220, mapOf("" to "loc.poh_fencing4")),
                opt(640, mapOf("" to "loc.poh_fencing5")),
                opt(940, mapOf("" to "loc.poh_fencing6")),
                opt(4000, mapOf("" to "loc.poh_fencing7")),
            ),
            (HouseRoomType.FormalGarden to 3) to listOf(
                opt(70, mapOf("_cor" to "loc.poh_hedgecorner1", "_end" to "loc.poh_hedgeend1", "_mid" to "loc.poh_hedgemiddle1")),
                opt(100, mapOf("_cor" to "loc.poh_hedgecorner2", "_end" to "loc.poh_hedgeend2", "_mid" to "loc.poh_hedgemiddle2")),
                opt(122, mapOf("_cor" to "loc.poh_hedgecorner3", "_end" to "loc.poh_hedgeend3", "_mid" to "loc.poh_hedgemiddle3")),
                opt(141, mapOf("_cor" to "loc.poh_hedgecorner4", "_end" to "loc.poh_hedgeend4", "_mid" to "loc.poh_hedgemiddle4")),
                opt(158, mapOf("_cor" to "loc.poh_hedgecorner5", "_end" to "loc.poh_hedgeend5", "_mid" to "loc.poh_hedgemiddle5")),
                opt(223, mapOf("_cor" to "loc.poh_hedgecorner6", "_end" to "loc.poh_hedgeend6", "_mid" to "loc.poh_hedgemiddle6")),
                opt(316, mapOf("_cor" to "loc.poh_hedgecorner7", "_end" to "loc.poh_hedgeend7", "_mid" to "loc.poh_hedgemiddle7")),
            ),
            (HouseRoomType.FormalGarden to 4) to listOf(
                opt(70, mapOf("" to "loc.poh_flowera1_big")),
                opt(100, mapOf("" to "loc.poh_flowera2_big")),
                opt(122, mapOf("" to "loc.poh_flowera3_big")),
                opt(1, mapOf("" to "loc.hw20_poh_pumpkin_build2")),
                opt(0, mapOf("" to "loc.forestry_poh_beehive01_rot2")),
                opt(0, mapOf("" to "loc.forestry_poh_beehive02_rot2")),
            ),
            (HouseRoomType.FormalGarden to 5) to listOf(
                opt(70, mapOf("" to "loc.poh_flowerb1_big")),
                opt(100, mapOf("" to "loc.poh_flowerb2_big")),
                opt(122, mapOf("" to "loc.poh_flowerb3_big")),
                opt(1, mapOf("" to "loc.hw20_poh_pumpkin_build2")),
                opt(0, mapOf("" to "loc.forestry_poh_beehive01_rot2")),
                opt(0, mapOf("" to "loc.forestry_poh_beehive02_rot2")),
            ),
            (HouseRoomType.FormalGarden to 6) to listOf(
                opt(70, mapOf("" to "loc.poh_flowera1_small")),
                opt(100, mapOf("" to "loc.poh_flowera2_small")),
                opt(122, mapOf("" to "loc.poh_flowera3_small")),
            ),
            (HouseRoomType.FormalGarden to 7) to listOf(
                opt(70, mapOf("" to "loc.poh_flowerb1_small")),
                opt(100, mapOf("" to "loc.poh_flowerb2_small")),
                opt(122, mapOf("" to "loc.poh_flowerb3_small")),
            ),
            (HouseRoomType.FormalGarden to 8) to listOf(
                opt(651, mapOf("" to "loc.poh_tipjar")),
            ),
        )

    private fun optionsCombatRoom(): Map<Pair<HouseRoomType, Int>, List<FurnitureOption?>> =
        mapOf(
            (HouseRoomType.CombatRoom to 4) to listOf(
                opt(120, mapOf("" to "loc.poh_weapons_rack_gloves")),
                opt(180, mapOf("" to "loc.poh_weapons_rack_gloves+woodenstuff")),
                opt(440, mapOf("" to "loc.poh_weapons_rack_gloves+woodenstuff+pugels")),
            ),
            (HouseRoomType.CombatRoom to 5) to listOf(
                opt(120, mapOf("" to "loc.poh_wall_deco_2")),
                opt(180, mapOf("" to "loc.poh_wall_deco_3")),
                opt(1020, mapOf("" to "loc.poh_wall_deco_1")),
                opt(0, mapOf("" to "loc.poh_greenman_wall_decoration")),
            ),
            (HouseRoomType.CombatRoom to 6) to listOf(
                opt(660, mapOf("" to "loc.poh_combat_dummy")),
                opt(220, mapOf("" to "loc.poh_combat_dummy_undeadslayer"), upgrade = true),
                opt(300, mapOf("" to "loc.poh_combat_dummy_upgraded_1_undead"), upgrade = true),
            ),
        )

    private fun optionsCostumeRoom(): Map<Pair<HouseRoomType, Int>, List<FurnitureOption?>> =
        mapOf(
            (HouseRoomType.CostumeRoom to 1) to listOf(
                opt(240, mapOf("" to "loc.poh_cos_room_cape_rack_oak")),
                opt(360, mapOf("" to "loc.poh_cos_room_cape_rack_teak"), upgrade = true),
                opt(560, mapOf("" to "loc.poh_cos_room_cape_rack_mahogany"), upgrade = true),
                opt(860, mapOf("" to "loc.poh_cos_room_cape_rack_mahogany_gilded"), upgrade = true),
                opt(500, mapOf("" to "loc.poh_cos_room_cape_rack_marble"), upgrade = true),
                opt(1000, mapOf("" to "loc.poh_cos_room_cape_rack_magic_stone"), upgrade = true),
            ),
            (HouseRoomType.CostumeRoom to 2) to listOf(
                opt(240, mapOf("" to "loc.poh_cos_room_magic_wardrobe_oak")),
                opt(360, mapOf("" to "loc.poh_cos_room_magic_wardrobe_carved_oak"), upgrade = true),
                opt(360, mapOf("" to "loc.poh_cos_room_magic_wardrobe_teak"), upgrade = true),
                opt(540, mapOf("" to "loc.poh_cos_room_magic_wardrobe_carved_teak"), upgrade = true),
                opt(560, mapOf("" to "loc.poh_cos_room_magic_wardrobe_mahogany"), upgrade = true),
                opt(860, mapOf("" to "loc.poh_cos_room_magic_wardrobe_mahogany_gilded"), upgrade = true),
                opt(500, mapOf("" to "loc.poh_cos_room_magic_wardrobe_marble"), upgrade = true),
            ),
            (HouseRoomType.CostumeRoom to 4) to listOf(
                opt(120, mapOf("" to "loc.poh_cos_room_toy_box_oak")),
                opt(180, mapOf("" to "loc.poh_cos_room_toy_box_teak")),
                opt(280, mapOf("" to "loc.poh_cos_room_toy_box_mahogany")),
            ),
            (HouseRoomType.CostumeRoom to 5) to listOf(
                opt(120, mapOf("" to "loc.poh_cos_room_tresure_chest_oak")),
                opt(180, mapOf("" to "loc.poh_cos_room_tresure_chest_teak"), upgrade = true),
                opt(280, mapOf("" to "loc.poh_cos_room_tresure_chest_mahogany"), upgrade = true),
            ),
            (HouseRoomType.CostumeRoom to 6) to listOf(
                opt(120, mapOf("" to "loc.poh_cos_room_fancy_dress_box_oak")),
                opt(180, mapOf("" to "loc.poh_cos_room_fancy_dress_box_teak"), upgrade = true),
                opt(280, mapOf("" to "loc.poh_cos_room_fancy_dress_box_mahogany"), upgrade = true),
            ),
            (HouseRoomType.CostumeRoom to 7) to listOf(
                opt(180, mapOf("" to "loc.poh_cos_room_armour_case_oak")),
                opt(270, mapOf("" to "loc.poh_cos_room_armour_case_teak"), upgrade = true),
                opt(420, mapOf("" to "loc.poh_cos_room_armour_case_mahogany"), upgrade = true),
            ),
        )

    private fun optionsMenagerie(): Map<Pair<HouseRoomType, Int>, List<FurnitureOption?>> =
        mapOf(
            (HouseRoomType.Menagerie to 1) to listOf(
                opt(240, mapOf("" to "loc.poh_menagerie_pethouse_1")),
                opt(360, mapOf("" to "loc.poh_menagerie_pethouse_2"), upgrade = true),
                opt(560, mapOf("" to "loc.poh_menagerie_pethouse_3"), upgrade = true),
                opt(1560, mapOf("" to "loc.poh_menagerie_pethouse_4"), upgrade = true),
                opt(160, mapOf("" to "loc.poh_menagerie_pethouse_5"), upgrade = true),
                opt(158, mapOf("" to "loc.poh_menagerie_pethouse_6"), upgrade = true),
            ),
            (HouseRoomType.Menagerie to 4) to listOf(
                opt(124, mapOf("" to "loc.poh_menagerie_scratchingpost_1")),
                opt(204, mapOf("" to "loc.poh_menagerie_scratchingpost_2")),
                opt(304, mapOf("" to "loc.poh_menagerie_scratchingpost_3")),
            ),
            (HouseRoomType.Menagerie to 5) to listOf(
                opt(139, mapOf("" to "loc.poh_menagerie_combatring_1", "_mat" to "loc.poh_menagerie_combatring_mat")),
                opt(199, mapOf("" to "loc.poh_menagerie_combatring_2", "_mat" to "loc.poh_menagerie_combatring_mat")),
                opt(299, mapOf("" to "loc.poh_menagerie_combatring_3", "_mat" to "loc.poh_menagerie_combatring_mat")),
            ),
            (HouseRoomType.Menagerie to 6) to listOf(
                opt(198, mapOf("" to "loc.poh_menagerie_petlist_1")),
            ),
            (HouseRoomType.Menagerie to 7) to listOf(
                opt(182, mapOf("" to "loc.poh_menagerie_petfeeder_1")),
                opt(272, mapOf("" to "loc.poh_menagerie_petfeeder_2")),
                opt(862, mapOf("" to "loc.poh_menagerie_petfeeder_3")),
            ),
        )

    private fun optionsMenagerieOutdoors(): Map<Pair<HouseRoomType, Int>, List<FurnitureOption?>> =
        mapOf(
            (HouseRoomType.MenagerieOutdoors to 1) to listOf(
                opt(240, mapOf("" to "loc.poh_menagerie_pethouse_1")),
                opt(360, mapOf("" to "loc.poh_menagerie_pethouse_2"), upgrade = true),
                opt(560, mapOf("" to "loc.poh_menagerie_pethouse_3"), upgrade = true),
                opt(1560, mapOf("" to "loc.poh_menagerie_pethouse_4"), upgrade = true),
                opt(160, mapOf("" to "loc.poh_menagerie_pethouse_5"), upgrade = true),
                opt(158, mapOf("" to "loc.poh_menagerie_pethouse_6"), upgrade = true),
            ),
            (HouseRoomType.MenagerieOutdoors to 3) to listOf(
                opt(37, mapOf("" to "loc.poh_menagerie_habitat_feature_1", "_corner" to "loc.poh_menagerie_habitat_ground_corner_1", "_middle" to "loc.poh_menagerie_habitat_ground_middle_1", "_side" to "loc.poh_menagerie_habitat_ground_side_1")),
                opt(51, mapOf("" to "loc.poh_menagerie_habitat_feature_2", "_corner" to "loc.poh_menagerie_habitat_ground_corner_2", "_middle" to "loc.poh_menagerie_habitat_ground_middle_2", "_side" to "loc.poh_menagerie_habitat_ground_side_2")),
                opt(181, mapOf("" to "loc.poh_menagerie_habitat_feature_3", "_corner" to "loc.poh_menagerie_habitat_ground_corner_3", "_middle" to "loc.poh_menagerie_habitat_ground_middle_3", "_side" to "loc.poh_menagerie_habitat_ground_side_3")),
                opt(271, mapOf("" to "loc.poh_menagerie_habitat_feature_4", "_corner" to "loc.poh_menagerie_habitat_ground_corner_4", "_middle" to "loc.poh_menagerie_habitat_ground_middle_4", "_side" to "loc.poh_menagerie_habitat_ground_side_4")),
                opt(46, mapOf("" to "loc.poh_menagerie_habitat_feature_5", "_corner" to "loc.poh_menagerie_habitat_ground_corner_5", "_middle" to "loc.poh_menagerie_habitat_ground_middle_5", "_side" to "loc.poh_menagerie_habitat_ground_side_5")),
            ),
            (HouseRoomType.MenagerieOutdoors to 4) to listOf(
                opt(124, mapOf("" to "loc.poh_menagerie_scratchingpost_1")),
                opt(204, mapOf("" to "loc.poh_menagerie_scratchingpost_2")),
                opt(304, mapOf("" to "loc.poh_menagerie_scratchingpost_3")),
            ),
            (HouseRoomType.MenagerieOutdoors to 5) to listOf(
                opt(139, mapOf("" to "loc.poh_menagerie_combatring_1", "_mat" to "loc.poh_menagerie_combatring_mat")),
                opt(199, mapOf("" to "loc.poh_menagerie_combatring_2", "_mat" to "loc.poh_menagerie_combatring_mat")),
                opt(299, mapOf("" to "loc.poh_menagerie_combatring_3", "_mat" to "loc.poh_menagerie_combatring_mat")),
            ),
            (HouseRoomType.MenagerieOutdoors to 6) to listOf(
                opt(198, mapOf("" to "loc.poh_menagerie_petlist_1")),
            ),
            (HouseRoomType.MenagerieOutdoors to 7) to listOf(
                opt(182, mapOf("" to "loc.poh_menagerie_petfeeder_1")),
                opt(272, mapOf("" to "loc.poh_menagerie_petfeeder_2")),
                opt(862, mapOf("" to "loc.poh_menagerie_petfeeder_3")),
            ),
        )

    private fun optionsSuperiorGarden(): Map<Pair<HouseRoomType, Int>, List<FurnitureOption?>> =
        mapOf(
            (HouseRoomType.SuperiorGarden to 1) to listOf(
                opt(350, mapOf("" to "loc.poh_spirit_tree")),
                opt(535, mapOf("" to "loc.poh_fairy_ring")),
                opt(885, mapOf("" to "loc.poh_spirit_ring")),
                opt(3000, mapOf("" to "loc.poh_wilderness_obelisk")),
                opt(31, mapOf("" to "loc.league_5_poh_spirit_tree"), hidden = true),
                opt(31, mapOf("" to "loc.league_5_poh_spirit_ring"), hidden = true),
            ),
            (HouseRoomType.SuperiorGarden to 2) to listOf(
                opt(141, mapOf("" to "loc.poh_topiary_null")),
            ),
            (HouseRoomType.SuperiorGarden to 4) to listOf(
                opt(474, mapOf("" to "loc.poh_theme_zen_hero", "_edge" to "loc.poh_theme_zen_edge", "_innercorner" to "loc.poh_theme_zen_inner_corner", "_outercorner" to "loc.poh_theme_zen_outer_corner", "_path_1" to "loc.poh_theme_zen_path", "_path_2" to "loc.poh_theme_zen_path", "_path_3" to "loc.poh_theme_zen_path", "_pathcorner" to "loc.poh_theme_zen_path_corner")),
                opt(316, mapOf("" to "loc.poh_theme_zanaris_hero", "_edge" to "loc.poh_theme_zanaris_edge", "_innercorner" to "loc.poh_theme_zanaris_inner_corner", "_outercorner" to "loc.poh_theme_zanaris_outer_corner", "_path_1" to "loc.poh_theme_zanaris_path", "_path_2" to "loc.poh_theme_zanaris_path", "_path_3" to "loc.poh_theme_zanaris_path", "_pathcorner" to "loc.poh_theme_zanaris_path_corner")),
                opt(4464, mapOf("" to "loc.poh_theme_tzhaar_hero", "_edge" to "loc.poh_theme_tzhaar_edge", "_innercorner" to "loc.poh_theme_tzhaar_inner_corner", "_outercorner" to "loc.poh_theme_tzhaar_outer_corner", "_path_1" to "loc.poh_theme_tzhaar_path_1", "_path_2" to "loc.poh_theme_tzhaar_path_2", "_path_3" to "loc.poh_theme_tzhaar_path_3", "_pathcorner" to "loc.poh_theme_tzhaar_path_4")),
            ),
            (HouseRoomType.SuperiorGarden to 5) to listOf(
                opt(240, mapOf("_middle" to "loc.poh_redwood_fence_middle", "_post" to "loc.poh_redwood_fence_post", "_post_m" to "loc.poh_redwood_fence_post_m")),
                opt(4000, mapOf("_middle" to "loc.poh_fencing7", "_post" to "loc.poh_fencing7", "_post_m" to "loc.poh_fencing7")),
                opt(2741, mapOf("_middle" to "loc.poh_obsidian_fence_middle", "_post" to "loc.poh_obsidian_fence_post", "_post_m" to "loc.poh_obsidian_fence_post_m")),
            ),
        )

    private fun optionsAchievementGallery(): Map<Pair<HouseRoomType, Int>, List<FurnitureOption?>> =
        mapOf(
            (HouseRoomType.AchievementGallery to 2) to listOf(
                opt(504, mapOf("" to "loc.poh_adventure_log_1")),
                opt(1100, mapOf("" to "loc.poh_adventure_log_2")),
                opt(1160, mapOf("" to "loc.poh_adventure_log_3")),
            ),
            (HouseRoomType.AchievementGallery to 4) to listOf(
                opt(1483, mapOf("" to "loc.poh_display_blank")),
            ),
            (HouseRoomType.AchievementGallery to 5) to listOf(
                opt(5300, mapOf("" to "loc.poh_mounted_emblem")),
                opt(800, mapOf("" to "loc.poh_mounted_coins")),
                opt(800, mapOf("" to "loc.poh_mounted_capestand_blank")),
            ),
            (HouseRoomType.AchievementGallery to 6) to listOf(
                opt(310, mapOf("" to "loc.poh_quest_list")),
            ),
        )

    private fun optionsPortalNexus(): Map<Pair<HouseRoomType, Int>, List<FurnitureOption?>> =
        mapOf(
            (HouseRoomType.PortalNexus to 1) to listOf(
                opt(2000, mapOf("" to "loc.poh_nexus_portal_1")),
                opt(2600, mapOf("" to "loc.poh_nexus_portal_2"), upgrade = true),
                opt(2600, mapOf("" to "loc.poh_nexus_portal_3"), upgrade = true),
                opt(31, mapOf("" to "loc.poh_nexus_portal_league_5"), hidden = true),
            ),
            (HouseRoomType.PortalNexus to 2) to listOf(
                opt(30, mapOf("_corner" to "loc.poh_rugcorner1", "_middle" to "loc.poh_rugmiddle1", "_side" to "loc.poh_rugside1")),
                opt(60, mapOf("_corner" to "loc.poh_rugcorner2", "_middle" to "loc.poh_rugmiddle2", "_side" to "loc.poh_rugside2")),
                opt(360, mapOf("_corner" to "loc.poh_rugcorner3", "_middle" to "loc.poh_rugmiddle3", "_side" to "loc.poh_rugside3")),
                opt(283, mapOf("_corner" to "loc.poh_deadman_rugcorner", "_middle" to "loc.poh_deadman_rugmiddle", "_side" to "loc.poh_deadman_rugside")),
                opt(82, mapOf("_corner" to "loc.poh_league5_rugcorner", "_middle" to "loc.poh_league5_rugmiddle", "_side" to "loc.poh_league5_rugside")),
            ),
            (HouseRoomType.PortalNexus to 3) to listOf(
                opt(132, mapOf("" to "loc.poh_curtains_1")),
                opt(225, mapOf("" to "loc.poh_curtains_2")),
                opt(315, mapOf("" to "loc.poh_curtains_3")),
                opt(487, mapOf("" to "loc.poh_curtains_league5")),
            ),
            (HouseRoomType.PortalNexus to 4) to listOf(
                opt(500, mapOf("" to "loc.poh_amulet_xeric")),
                opt(800, mapOf("" to "loc.poh_amulet_digsite")),
            ),
            (HouseRoomType.PortalNexus to 5) to listOf(
                opt(500, mapOf("" to "loc.poh_amulet_xeric")),
                opt(800, mapOf("" to "loc.poh_amulet_digsite")),
            ),
        )

    private fun spot(name: String, slot: Int, piece: String) = HotspotSpot("loc.$name", slot, piece)

    private fun opt(
        xp: Int,
        locs: Map<String, String>,
        upgrade: Boolean = false,
        hidden: Boolean = false,
    ) = FurnitureOption(xp, locs, upgrade = upgrade, hidden = hidden)
}

internal data class HotspotSpot(val loc: String, val slot: Int, val piece: String)
