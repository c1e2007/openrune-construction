package org.rsmod.content.skills.construction

import dev.openrune.ServerCacheManager
import dev.openrune.rscm.RSCM
import dev.openrune.rscm.RSCM.asRSCM
import dev.openrune.rscm.RSCMType
import java.nio.file.Files
import java.nio.file.Path
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.parallel.Execution
import org.junit.jupiter.api.parallel.ExecutionMode
import org.junit.jupiter.api.parallel.ResourceLock
import org.rsmod.api.table.FurnitureRow
import org.rsmod.map.zone.ZoneKey

@Execution(ExecutionMode.SAME_THREAD)
@ResourceLock("ServerCacheManager")
class HouseDataTest {
    @Test
    fun `workbenches pack the OSRS flatpacks for the furniture's experience`() {
        val packs = Flatpacks.all.associateBy { it.obj }
        val chair = packs.getValue("obj.poh_flatpack_armchair1")
        assertEquals(58, chair.xp)
        assertEquals("obj.poh_flatpack_armchair1", Flatpacks.of(chair.row))
        for (obj in listOf("obj.poh_flatpack_bed7", "obj.poh_flatpack_toy_box3", "obj.poh_flatpack_clock3")) {
            assertTrue(obj in packs, obj)
        }
        assertTrue(packs.keys.none { "lecturn" in it || "globe" in it || "telescope" in it })
        // Every packable piece of furniture in OSRS, each from a real flatpack item.
        assertEquals(82, packs.size)
        packs.keys.forEach { it.asRSCM(RSCMType.OBJ) }
    }

    @Test
    fun `dungeon guards become their OSRS monsters and the treasure chests are real locs`() {
        assertEquals(14, HouseDungeon.GUARDS.size)
        for ((loc, npc) in HouseDungeon.GUARDS) {
            loc.asRSCM(RSCMType.LOC)
            assertTrue(ServerCacheManager.getNpc(npc.asRSCM(RSCMType.NPC)) != null, npc)
        }
        for (trap in HouseDungeon.Trap.entries) {
            trap.loc.asRSCM(RSCMType.LOC)
        }
        assertEquals(listOf(10_000, 20_000, 50_000, 75_000, 100_000), HouseDungeonScript.CHESTS.map { it.limit })
        for (chest in HouseDungeonScript.CHESTS) {
            chest.closed.asRSCM(RSCMType.LOC)
            chest.open.asRSCM(RSCMType.LOC)
        }
        // Every guard the build menus offer is one challenge mode can wake.
        val guardSlots =
            listOf(
                HouseRoomType.Oubliette to 3,
                HouseRoomType.DungeonCorridor to 1,
                HouseRoomType.DungeonJunction to 1,
                HouseRoomType.TreasureRoom to HouseDungeon.GUARDIAN_SLOT,
            )
        for ((room, slot) in guardSlots) {
            for (option in FurnitureCatalog.options(room, slot).filterNotNull()) {
                assertTrue(option.locs.values.all { it in HouseDungeon.GUARDS }, "$room $slot")
            }
        }
    }

    @Test
    fun `the costume room furniture opens on the client's costume enums`() {
        for (store in Costumes.Store.entries) {
            assertEquals(store.limits.size, store.woods.size, store.name)
            for (tier in store.woods.indices) {
                store.closed(tier).asRSCM(RSCMType.LOC)
                if (store.opens) {
                    store.open(tier).asRSCM(RSCMType.LOC)
                }
            }
            for (enum in store.enums) {
                assertTrue(Costumes.sets(enum).isNotEmpty(), "$store $enum")
            }
            // The build menu's furniture on this slot is this store's, tier by tier.
            val built = FurnitureCatalog.options(HouseRoomType.CostumeRoom, store.slot).filterNotNull()
            assertEquals(store.woods.indices.map(store::closed), built.map { it.locs.values.single() })
        }
        val attack = "obj.skillcape_attack".asRSCM(RSCMType.OBJ)
        assertEquals(attack, Costumes.setOf(Costumes.Store.CapeRack, attack)?.first)
        assertTrue(Costumes.isAccomplishment(attack))
        assertTrue(!Costumes.isAccomplishment("obj.skillcape_max".asRSCM(RSCMType.OBJ)))
        // A mystic set has five pieces, drawn faded while none is stored.
        val mystic = "obj.mystic_hat".asRSCM(RSCMType.OBJ)
        assertEquals(5, Costumes.pieces(mystic).size)
        assertEquals(Costumes.pieces(mystic), Costumes.drawn(mystic, emptyMap()))
        assertEquals(mystic to null, Costumes.clicked(3289, 0, emptyMap()))
        assertEquals(mystic to mystic, Costumes.clicked(3289, Costumes.SET_HEADER, emptyMap()))
        assertEquals(listOf(2, 3, 6), (0..2).map { Costumes.Store.TreasureChest.enumsFor(it).size })
    }

    @Test
    fun `the pet house knows every unique pet the client lists`() {
        assertEquals(MenagerieScript.HOUSES.size, Menagerie.LIMITS.size)
        MenagerieScript.HOUSES.forEach { it.asRSCM(RSCMType.LOC) }
        MenagerieScript.PET_LIST_LOC.asRSCM(RSCMType.LOC)
        val chaos = "obj.chaoselepet".asRSCM(RSCMType.OBJ)
        assertEquals(0, Menagerie.uniqueBit(chaos))
        assertTrue(Menagerie.uniques.size >= 70)
        assertTrue(Menagerie.npcOf(chaos) != null)
        assertTrue(!Menagerie.isExtra(chaos))
    }

    @Test
    fun `the combat rings cover the ring space with real locs`() {
        val rings = FurnitureCatalog.options(HouseRoomType.CombatRoom, CombatRoom.RING_SLOT)
        assertEquals(5, rings.size)
        val pieces =
            GeneratedFurniture.hotspots.getValue(HouseRoomType.CombatRoom)
                .filter { it.slot == CombatRoom.RING_SLOT }
                .map { it.piece }
                .toSet()
        for (ring in rings.filterNotNull()) {
            assertTrue(ring.locs.keys.all { it in pieces }, ring.locs.keys.toString())
            ring.locs.values.forEach { it.asRSCM(RSCMType.LOC) }
        }
        // The boxing, fencing and combat rings fill every floor tile.
        for (ring in rings.take(3).filterNotNull()) {
            assertTrue(pieces.filter { it.startsWith("_floor") }.all { it in ring.locs }, ring.locs.toString())
        }
        for ((loc, npc) in CombatRoom.DUMMIES) {
            loc.asRSCM(RSCMType.LOC)
            assertTrue(ServerCacheManager.getNpc(npc.asRSCM(RSCMType.NPC)) != null, npc)
        }
        (CombatRoomScript.RING_WALLS + CombatRoomScript.BEAM).forEach { it.asRSCM(RSCMType.LOC) }
    }

    @Test
    fun `mahogany homes clients match their homes' hotspots and layouts`() {
        assertEquals(12, MahoganyHomes.CLIENTS.size)
        assertEquals((1..12).toList(), MahoganyHomes.CLIENTS.map { it.id })
        for (client in MahoganyHomes.CLIENTS) {
            assertTrue(ServerCacheManager.getNpc(client.npc.asRSCM(RSCMType.NPC)) != null, client.npc)
            assertEquals(MahoganyHomes.Tier.entries.toSet(), client.layouts.keys, client.name)
            for (layouts in client.layouts.values) {
                assertTrue(layouts.isNotEmpty(), client.name)
                assertTrue(layouts.all { set -> set.all { it in 1..client.kinds.size } }, client.name)
            }
            for ((i, kind) in client.kinds.withIndex()) {
                val index = i + 1
                val type = ServerCacheManager.getObject(client.hotspot(index).asRSCM(RSCMType.LOC))!!
                val varbit = MahoganyHomes.display(index).asRSCM(RSCMType.VARBIT)
                assertEquals(varbit, type.multiVarBit, "${client.name} $index")
                // Repairs go broken then fixed; builds go editable, empty, then one per tier. The
                // cache adds the default loc after the states.
                val states = if (kind.repair) 3 else 9
                assertEquals(states + 1, type.multiLoc.size, "${client.name} $index")
                if (kind.repair) {
                    val broken = ServerCacheManager.getObject(type.multiLoc[MahoganyHomes.BROKEN])!!
                    assertEquals("Repair", broken.actions.getOpOrNull(2), "${client.name} $index")
                } else {
                    val editable = ServerCacheManager.getObject(type.multiLoc[MahoganyHomes.EDITABLE])!!
                    val empty = ServerCacheManager.getObject(type.multiLoc[MahoganyHomes.EMPTY])!!
                    assertEquals("Remove", editable.actions.getOpOrNull(1), "${client.name} $index")
                    assertEquals("Build", empty.actions.getOpOrNull(3), "${client.name} $index")
                }
            }
            // The client's hotspots stop where its kinds do.
            assertNull(RSCM.getRSCMOrNull(client.hotspot(client.kinds.size + 1), RSCMType.LOC), client.name)
        }
        MahoganyHomes.ROSS_DOOR.asRSCM(RSCMType.LOC)
        for (contractor in MahoganyHomesScript.CONTRACTORS_DISCUSSED) {
            contractor.asRSCM(RSCMType.NPC)
        }
        for (reward in MahoganyHomesScript.REWARDS) {
            reward.obj.asRSCM(RSCMType.OBJ)
        }
        MahoganyHomesScript.CRATE_ITEMS.forEach { it.asRSCM(RSCMType.OBJ) }
        assertEquals(144, MahoganyHomesScript.CRATE_WEIGHT)
        MahoganyHomes.Tier.entries.forEach { it.plank.asRSCM(RSCMType.OBJ) }
    }

    @Test
    fun `the games room's games use real locs, npcs and emotes`() {
        for (tier in GamesRoomScript.STONES) {
            "loc.poh_tbt_${tier}_new".asRSCM(RSCMType.LOC)
            "npc.poh_tbt_${tier}_destroyed".asRSCM(RSCMType.NPC)
            for (form in GamesRoom.STONE_FORMS) {
                "npc.poh_tbt_${tier}_$form".asRSCM(RSCMType.NPC)
            }
        }
        for (wrong in 0 until GamesRoom.HANGMAN_FORMS) {
            GamesRoom.hangmanForm(wrong).asRSCM(RSCMType.NPC)
        }
        for (chest in GamesRoomScript.PRIZE_CHESTS) {
            chest.closed.asRSCM(RSCMType.LOC)
            chest.open.asRSCM(RSCMType.LOC)
        }
        for (game in GamesRoomScript.RANGING_GAMES) {
            game.loc.asRSCM(RSCMType.LOC)
            game.anim.asRSCM(RSCMType.SEQ)
        }
        for (emote in GamesRoom.JESTER_EMOTES) {
            emote.asRSCM(RSCMType.SEQ)
        }
        listOf(GamesRoomScript.JESTER, GamesRoomScript.FAIRY).forEach { it.asRSCM(RSCMType.NPC) }
        GamesRoomScript.STONE.asRSCM(RSCMType.OBJ)
        assertTrue(GamesRoom.WORDS.all { word -> word.all { it in 'A'..'Z' } })
    }

    @Test
    fun `every lectern tablet is a real obj and the marble lectern makes them all`() {
        for (tablet in LecternScript.Tablet.entries) {
            tablet.obj.asRSCM(RSCMType.OBJ)
            assertTrue(LecternScript.MARBLE in tablet.lecterns, tablet.name)
            assertTrue(tablet.lecterns.all { it in 1..LecternScript.LECTERNS }, tablet.name)
        }
        "loc.poh_lectern_${LecternScript.LECTERNS}".asRSCM(RSCMType.LOC)
    }

    @Test
    fun `rooms copy the basic wood templates in the OSRS house square`() {
        assertEquals(ZoneKey.fromAbsolute(1856, 7048, 0), HouseTemplates.room(HouseRoomType.Garden, HouseStyle.BasicWood))
        assertEquals(ZoneKey.fromAbsolute(1856, 7096, 0), HouseTemplates.room(HouseRoomType.Parlour, HouseStyle.BasicWood))
        assertEquals(ZoneKey.fromAbsolute(1872, 7096, 0), HouseTemplates.room(HouseRoomType.Kitchen, HouseStyle.BasicWood))
        assertEquals(ZoneKey.fromAbsolute(1888, 7096, 0), HouseTemplates.room(HouseRoomType.DiningRoom, HouseStyle.BasicWood))
        assertEquals(ZoneKey.fromAbsolute(1904, 7096, 0), HouseTemplates.room(HouseRoomType.Bedroom, HouseStyle.BasicWood))
        assertEquals(ZoneKey.fromAbsolute(1872, 7080, 0), HouseTemplates.room(HouseRoomType.Chapel, HouseStyle.BasicWood))
        assertEquals(ZoneKey.fromAbsolute(1864, 7072, 0), HouseTemplates.room(HouseRoomType.PortalChamber, HouseStyle.BasicWood))
        assertEquals(ZoneKey.fromAbsolute(1896, 7040, 0), HouseTemplates.room(HouseRoomType.SuperiorGarden, HouseStyle.BasicWood))
        assertEquals(
            ZoneKey.fromAbsolute(1864, 7104, 0),
            HouseTemplates.room(HouseRoomType.AchievementGallery, HouseStyle.BasicWood),
        )
        assertEquals(ZoneKey.fromAbsolute(1864, 7040, 0), HouseTemplates.land(HouseStyle.BasicWood))
    }

    @Test
    fun `only the gardens and the outdoor menagerie are outdoors`() {
        val outdoors = HouseRoomType.entries.filter { it.outdoor }
        assertEquals(
            listOf(
                HouseRoomType.Garden,
                HouseRoomType.FormalGarden,
                HouseRoomType.MenagerieOutdoors,
                HouseRoomType.SuperiorGarden,
            ),
            outdoors,
        )
    }

    @Test
    fun `every room has its own button in the room menu`() {
        for (type in HouseRoomType.entries) {
            type.button.asRSCM(RSCMType.COMPONENT)
            assertEquals(type, HouseRoomType.of(type.id))
        }
        val offered = HouseRoomType.entries.filter { it.offered }
        assertEquals(28 - 2, offered.size)
        assertEquals(offered.size, offered.map { it.button }.toSet().size)
    }

    @Test
    fun `room levels and costs match the OSRS room data`() {
        assertEquals(1, HouseRoomType.Garden.level)
        assertEquals(1000, HouseRoomType.Garden.data.cost)
        assertEquals(1, HouseRoomType.Parlour.level)
        assertEquals(1000, HouseRoomType.Parlour.data.cost)
        assertEquals(5, HouseRoomType.Kitchen.level)
        assertEquals(5000, HouseRoomType.Kitchen.data.cost)
        // The OSRS wiki's levels and costs for the rooms added since.
        val wiki =
            mapOf(
                HouseRoomType.DiningRoom to (10 to 5_000),
                HouseRoomType.Bedroom to (20 to 10_000),
                HouseRoomType.Chapel to (45 to 50_000),
                HouseRoomType.PortalChamber to (50 to 100_000),
                HouseRoomType.SuperiorGarden to (65 to 75_000),
                HouseRoomType.AchievementGallery to (80 to 200_000),
                HouseRoomType.GamesRoom to (30 to 25_000),
                HouseRoomType.SkillHall to (25 to 15_000),
                HouseRoomType.QuestHall to (35 to 25_000),
                HouseRoomType.Workshop to (15 to 10_000),
                HouseRoomType.Study to (40 to 50_000),
                HouseRoomType.ThroneRoom to (60 to 150_000),
                HouseRoomType.Oubliette to (65 to 150_000),
                HouseRoomType.DungeonCorridor to (70 to 7_500),
                HouseRoomType.DungeonJunction to (70 to 7_500),
                HouseRoomType.DungeonStairs to (70 to 7_500),
                HouseRoomType.TreasureRoom to (75 to 250_000),
                HouseRoomType.FormalGarden to (55 to 75_000),
                HouseRoomType.CombatRoom to (32 to 25_000),
                HouseRoomType.CostumeRoom to (42 to 50_000),
                HouseRoomType.Menagerie to (37 to 30_000),
                HouseRoomType.PortalNexus to (72 to 200_000),
            )
        for ((type, expected) in wiki) {
            assertEquals(expected, type.level to type.cost, "$type")
        }
    }

    @Test
    fun `hotspot locs map to their room's slots and pieces`() {
        assertEquals(4, HouseHotspots.slot(HouseRoomType.Parlour, "loc.poh_parlour_4_corner"))
        assertEquals(7, HouseHotspots.slot(HouseRoomType.Parlour, "loc.poh_parlour_7"))
        assertEquals(1, HouseHotspots.slot(HouseRoomType.Garden, "loc.poh_crude_garden_1"))
        assertEquals(8, HouseHotspots.slot(HouseRoomType.Garden, "loc.poh_garden_8"))
        assertEquals(2, HouseHotspots.slot(HouseRoomType.Kitchen, "loc.poh_kitchen_2_crockery"))
        assertNull(HouseHotspots.slot(HouseRoomType.Kitchen, "loc.poh_parlour_1"))
        assertNull(HouseHotspots.slot(HouseRoomType.Parlour, "loc.poh_dynamic_window"))
        assertEquals(1, HouseHotspots.slot(HouseRoomType.Bedroom, "loc.poh_bedroom_1_doublebed"))
        assertEquals("", HouseHotspots.piece(HouseRoomType.Bedroom, "loc.poh_bedroom_1_doublebed"))
        assertEquals(4, HouseHotspots.slot(HouseRoomType.PortalChamber, "loc.poh_teleroom_1"))
        assertEquals(7, HouseHotspots.slot(HouseRoomType.PortalChamber, "loc.poh_teleroom_7"))
        assertEquals(4, HouseHotspots.slot(HouseRoomType.Chapel, HouseHotspots.CHAPEL_WINDOW))
        val bench = "loc.poh_superior_garden_hotspot_seating_b_left"
        assertEquals(7, HouseHotspots.slot(HouseRoomType.SuperiorGarden, bench))
        assertEquals("_left", HouseHotspots.piece(HouseRoomType.SuperiorGarden, bench))
    }

    @Test
    fun `every option fills pieces its hotspot has`() {
        // Some furniture fills only part of its space, like a one-shelf tool store or a staircase
        // on the rug space, so an option need not fill every piece; the rest are left bare.
        for (type in HouseRoomType.entries) {
            val pieces =
                HouseHotspots.of(type).groupBy(
                    { HouseHotspots.slot(type, it)!! },
                    { HouseHotspots.piece(type, it)!! },
                )
            for ((slot, slotPieces) in pieces) {
                for ((i, option) in FurnitureCatalog.options(type, slot).withIndex()) {
                    if (option == null) continue
                    assertTrue(option.locs.isNotEmpty(), "$type slot $slot option $i")
                    for (piece in option.locs.keys) {
                        assertTrue(piece in slotPieces, "$type slot $slot option $i piece $piece")
                    }
                }
            }
        }
    }

    @Test
    fun `every hotspot offers furniture to build`() {
        for (type in HouseRoomType.entries) {
            val slots = HouseHotspots.of(type).map { HouseHotspots.slot(type, it)!! }.toSet()
            for (slot in slots) {
                // The combat room's rings come with the rest of the combat room.
                if (type == HouseRoomType.CombatRoom && slot == 1) continue
                assertTrue(FurnitureCatalog.buildable(type, slot), "$type slot $slot")
            }
        }
        // Trophies are hung on a blank mount, so only the mounts are built.
        assertFalse(FurnitureCatalog.offered(HouseRoomType.SkillHall, 2, 0))
        assertTrue(FurnitureCatalog.offered(HouseRoomType.SkillHall, 2, 17))
    }

    @Test
    fun `a new house starts in the middle of the ground floor`() {
        assertEquals(3, HouseGrid.roomX(HouseGrid.START_ROOM))
        assertEquals(3, HouseGrid.roomZ(HouseGrid.START_ROOM))
        assertEquals(HouseGrid.GROUND_LEVEL, HouseGrid.roomLevel(HouseGrid.START_ROOM))
        val base = ZoneKey(10, 20, 0)
        val zone = HouseGrid.roomZone(base, HouseGrid.START_ROOM)
        assertEquals(ZoneKey(14, 24, 1), zone)
        assertEquals(HouseGrid.START_ROOM, HouseGrid.roomPosition(base, zone))
        assertNull(HouseGrid.roomPosition(base, base))
        val parlour = HouseLayout.NEW.rooms.single { it.type == HouseRoomType.Parlour }
        assertEquals(HouseGrid.START_ROOM + HouseGrid.ROOM_GRID, parlour.position)
    }

    @Test
    fun `every house location names a real portal`() {
        for (location in HouseLocation.entries) {
            location.portal.asRSCM(RSCMType.LOC)
            assertEquals(location, HouseLocation.of(location.id))
        }
        for (name in listOf(Houses.EXIT_PORTAL, HouseStyle.BasicWood.wall, HouseStyle.BasicWood.window, HouseStyle.BasicWood.leftDoor, HouseStyle.BasicWood.rightDoor)) {
            name.asRSCM(RSCMType.LOC)
        }
    }

    @Test
    fun `every catalog option is in its hotspot's OSRS build list`() {
        for (type in HouseRoomType.entries) {
            for (slot in 1..HouseStorage.MAX_SLOTS) {
                val options = FurnitureCatalog.options(type, slot)
                if (options.isEmpty()) continue
                val rows = type.data.hotspot[slot - 1].builddata
                assertTrue(options.size <= rows.size, "$type slot $slot has more options than OSRS")
                for (option in options.filterNotNull()) {
                    assertTrue(option.xp >= 0)
                    option.locs.values.forEach { it.asRSCM(RSCMType.LOC) }
                    option.ops.forEach { it.asRSCM(RSCMType.LOC) }
                }
                assertFalse(options.first()?.upgrade == true, "$type slot $slot starts with an upgrade")
            }
        }
        val chairs = HouseRoomType.Parlour.data.hotspot[0].builddata
        assertEquals("Crude wooden chair", chairs[0].name)
        assertEquals("Mahogany armchair", chairs[6].name)
        val centrepieces = HouseRoomType.Garden.data.hotspot[0].builddata
        assertEquals("Exit portal", centrepieces[HouseLayout.EXIT_PORTAL].name)
        assertEquals("Imp Statue", centrepieces[3].name)
        assertEquals("Fancy range", HouseRoomType.Kitchen.data.hotspot[0].builddata[6].name)
        assertEquals("Teak kitchen table", HouseRoomType.Kitchen.data.hotspot[6].builddata[2].name)
        // The options of the newer rooms line up with their OSRS build lists.
        val names =
            mapOf(
                Triple(HouseRoomType.DiningRoom, 1, 6) to "Opulent table",
                Triple(HouseRoomType.DiningRoom, 3, 6) to "Gilded bench",
                Triple(HouseRoomType.Bedroom, 1, 5) to "4-poster",
                Triple(HouseRoomType.Bedroom, 3, 6) to "Gilded dresser",
                Triple(HouseRoomType.Chapel, 1, 6) to "Bob icon",
                Triple(HouseRoomType.Chapel, 2, 0) to "Oak altar",
                Triple(HouseRoomType.Chapel, 3, 0) to "Steel torches",
                Triple(HouseRoomType.Chapel, 3, 6) to "Marble burners",
                Triple(HouseRoomType.Chapel, 4, 2) to "Stained glass",
                Triple(HouseRoomType.Chapel, 6, 2) to "Large statues",
                Triple(HouseRoomType.Chapel, 7, 2) to "Organ",
                Triple(HouseRoomType.PortalChamber, 4, 2) to "Marble portal",
                Triple(HouseRoomType.PortalChamber, 7, 2) to "Scrying pool",
                Triple(HouseRoomType.SuperiorGarden, 3, 0) to "Restoration pool",
                Triple(HouseRoomType.SuperiorGarden, 3, 4) to "Ornate rejuvenation pool",
                Triple(HouseRoomType.SuperiorGarden, 7, 3) to "Obsidian decorative bench",
                Triple(HouseRoomType.AchievementGallery, 1, 2) to "Dark altar",
                Triple(HouseRoomType.AchievementGallery, 3, 2) to "Ornate jewellery box",
            )
        for ((key, name) in names) {
            val (type, slot, option) = key
            assertEquals(name, type.data.hotspot[slot - 1].builddata[option].name, "$key")
            assertTrue(FurnitureCatalog.option(type, slot, option) != null, "$key")
        }
        assertTrue(FurnitureCatalog.option(HouseRoomType.SuperiorGarden, 3, 1)!!.upgrade)
        assertTrue("loc.poh_pool_restoration" in FurnitureCatalog.upgradable)
        assertFalse("loc.poh_pool_regeneration" in FurnitureCatalog.upgradable)
        assertTrue("loc.poh_jewellery_box_2_base" in FurnitureCatalog.upgradable)
    }

    @Test
    fun `furniture with an Upgrade option upgrades to the OSRS tiers`() {
        val missing = mutableListOf<String>()
        for (type in HouseRoomType.entries) {
            for (slot in 1..HouseStorage.MAX_SLOTS) {
                val options = FurnitureCatalog.options(type, slot)
                if (options.isEmpty()) continue
                val builddata = type.data.hotspot[slot - 1].builddata
                val reachable =
                    options.indices.flatMap { from ->
                        FurnitureCatalog.upgrades(type, slot, from, builddata).map { it.option }
                    }
                for ((index, option) in options.withIndex()) {
                    if (option == null || option.hidden) continue
                    val key = "$type slot $slot option $index"
                    // An upgrade is never offered on an empty hotspot, and can always be reached.
                    val row = builddata[index]
                    val source = row.upgradeSourceRelative?.let { index - it } ?: row.upgradeSourceAbsolute?.minus(1)
                    if (source != null && source >= 0) {
                        assertTrue(option.upgrade, "$key builds over another tier")
                    }
                    if (option.upgrade) {
                        assertTrue(index in reachable, "$key can't be reached")
                    }
                    val upgrades = FurnitureCatalog.upgrades(type, slot, index, builddata)
                    for (op in option.ops) {
                        val loc = ServerCacheManager.getObject(op.asRSCM(RSCMType.LOC))!!
                        // A full tool store keeps the lower racks, which still say Upgrade.
                        val upgradable = op in FurnitureCatalog.upgradable
                        if (loc.actions.getOpOrNull(3) == "Upgrade" && !upgradable) {
                            missing += "$key $op"
                        }
                        if (upgrades.isNotEmpty()) {
                            assertTrue(upgradable, "$key $op")
                        }
                    }
                }
            }
        }
        assertEquals(emptyList<String>(), missing)

        // Each spellbook altar upgrades to the occult altar with the other two altars' materials.
        val gallery = HouseRoomType.AchievementGallery
        val altars = gallery.data.hotspot[0].builddata
        val signets = listOf("poh_ancient_signet", "poh_lunar_signet", "poh_arceuus_signet")
        val occult =
            (0..2).map { from ->
                val upgrade = FurnitureCatalog.upgrades(gallery, 1, from, altars).single()
                assertEquals(3, upgrade.option)
                assertEquals("Occult altar", upgrade.row.name)
                val materials = upgrade.row.materialCost.map { it.t0.internalName.removePrefix("obj.") }
                assertEquals(signets - signets[from], signets.filter { it in materials }, "altar $from")
                upgrade.row.rowId
            }
        assertEquals(3, occult.toSet().size)
        assertEquals(3445, FurnitureCatalog.option(gallery, 1, 3)!!.xp)
        assertFalse(FurnitureCatalog.offered(gallery, 1, 3))
        for (altar in listOf("loc.poh_altar_ancient", "loc.poh_altar_lunar", "loc.poh_altar_dark")) {
            assertTrue(altar in FurnitureCatalog.upgradable, altar)
        }

        // Every pool builds over the one before it.
        val pools = HouseRoomType.SuperiorGarden.data.hotspot[2].builddata
        for (from in 0..3) {
            val upgrade = FurnitureCatalog.upgrades(HouseRoomType.SuperiorGarden, 3, from, pools)
            assertEquals(listOf(from + 1), upgrade.map { it.option })
        }
        assertTrue(FurnitureCatalog.upgrades(HouseRoomType.SuperiorGarden, 3, 4, pools).isEmpty())

        // Blank trophy displays go up a wood with the upgrade's own cheaper materials.
        val teak = FurnitureRow.getRow("dbrow.poh_trophy_head_blank_teak").rowId
        val (room, slot) =
            HouseRoomType.entries
                .flatMap { type -> (1..type.data.hotspot.size).map { type to it } }
                .first { (type, slot) -> type.data.hotspot[slot - 1].builddata.any { it.rowId == teak } }
        val displays = room.data.hotspot[slot - 1].builddata
        val from = displays.indexOfFirst { it.rowId == teak }
        val upgrade = FurnitureCatalog.upgrades(room, slot, from, displays).single()
        assertEquals("Mahogany display", upgrade.row.name)
        assertEquals("Mahogany display", displays[upgrade.option].name)
        assertTrue(FurnitureCatalog.offered(room, slot, upgrade.option))
    }

    @Test
    fun `hotspot and doorway locs exist`() {
        for (name in HouseHotspots.FURNITURE + HouseHotspots.DOORS) {
            name.asRSCM(RSCMType.LOC)
        }
        for (name in HouseHotspots.FURNITURE) {
            val type = HouseRoomType.entries.first { HouseHotspots.slot(it, name) != null }
            val slot = HouseHotspots.slot(type, name)!!
            assertTrue(slot in 1..HouseStorage.MAX_SLOTS, name)
        }
        assertEquals("_corner", HouseHotspots.piece(HouseRoomType.Parlour, "loc.poh_parlour_4_corner"))
        assertEquals("", HouseHotspots.piece(HouseRoomType.Parlour, "loc.poh_parlour_1"))
        assertEquals("loc.poh_rugcorner2", FurnitureCatalog.option(HouseRoomType.Parlour, 4, 1)?.loc("_corner"))
    }

    @Test
    fun `jewellery box looks follow the box's multiloc and destinations exist`() {
        for (tier in 1..JewelleryBoxes.TIERS) {
            val box = ServerCacheManager.getObject("loc.poh_jewellery_box_$tier".asRSCM(RSCMType.LOC))!!
            assertEquals("varbit.poh_jewellerybox_multi".asRSCM(RSCMType.VARBIT), box.multiVarBit)
            val looks = JewelleryBoxes.looks(tier).map { it.asRSCM(RSCMType.LOC) }
            assertEquals(looks, box.multiLoc.take(looks.size), "box $tier")
        }
        for (destination in JewelleryBoxes.DESTINATIONS) {
            destination.row.asRSCM(RSCMType.DBROW)
        }
        assertEquals(27, JewelleryBoxes.reach(3))
        assertEquals(
            1685,
            "clientscript.[clientscript,poh_jewellery_box_init]".asRSCM(RSCMType.CLIENTSCRIPT),
        )
        "interface.poh_jewellery_box".asRSCM(RSCMType.INTERFACE)
        assertEquals(
            (590 shl 16) or 0,
            "component.poh_jewellery_box:universe".asRSCM(RSCMType.COMPONENT),
        )
    }

    @Test
    fun `directed portals exist and keep their destination in the chamber's empty slots`() {
        assertTrue(PortalChamber.DESTINATIONS.size <= 15)
        for (slot in PortalChamber.PORTAL_SLOTS) {
            val kept = PortalChamber.destinationSlot(slot)
            assertTrue(FurnitureCatalog.options(HouseRoomType.PortalChamber, kept).isEmpty())
            assertTrue(HouseHotspots.of(HouseRoomType.PortalChamber).none {
                HouseHotspots.slot(HouseRoomType.PortalChamber, it) == kept
            })
        }
        for (frame in 0..2) {
            for (destination in PortalChamber.DESTINATIONS) {
                PortalChamber.portal(frame, destination).asRSCM(RSCMType.LOC)
            }
            for (loc in PortalChamber.clickable(frame)) {
                loc.asRSCM(RSCMType.LOC)
            }
        }
        for (destination in PortalChamber.DESTINATIONS) {
            destination.alternate?.varbit?.asRSCM(RSCMType.VARBIT)
            for ((rune, _) in destination.runes) {
                rune.asRSCM(RSCMType.OBJ)
            }
        }
        assertEquals(
            listOf(25, 31, 37, 45, 48, 51, 58, 60, 61, 66, 69, 72, 85, 87, 90),
            PortalChamber.DESTINATIONS.map { it.level },
        )
        val kharyrll = PortalChamber.DESTINATIONS.first { it.name == "Kharyrll" }
        assertEquals(listOf("obj.bloodrune" to 100, "obj.lawrune" to 200), kharyrll.runes)
        assertEquals(380.0, kharyrll.xp)
    }

    @Test
    fun `rooms and furniture pack into varps and back`() {
        val room = HouseRoom(HouseRoomType.Kitchen, HouseGrid.START_ROOM + 1, 3)
        assertEquals(room, HouseStorage.unpackRoom(HouseStorage.packRoom(room)))
        assertNull(HouseStorage.unpackRoom(0))
        val slots = mapOf(1 to 0, 2 to 6, 8 to 14)
        assertEquals(slots, HouseStorage.unpackFurniture(HouseStorage.packFurniture(slots)))
        assertEquals(emptyMap<Int, Int>(), HouseStorage.unpackFurniture(0))
        val all = (1..HouseStorage.MAX_SLOTS).associateWith { HouseStorage.MAX_OPTION }
        val low = HouseStorage.packFurniture(all)
        val high = HouseStorage.packFurnitureHigh(all)
        assertEquals(all, HouseStorage.unpackFurniture(low, high))
        // Trophy slots hold more than 15 options, so the option spills into the high varp.
        val trophy = mapOf(4 to 19)
        val trophyHigh = HouseStorage.packFurnitureHigh(trophy)
        assertTrue(trophyHigh != 0)
        assertEquals(trophy, HouseStorage.unpackFurniture(HouseStorage.packFurniture(trophy), trophyHigh))
    }

    @Test
    fun `houses hold up to 38 rooms at 99 construction`() {
        assertEquals(24, HouseRoomRules.maxRooms(1))
        assertEquals(26, HouseRoomRules.maxRooms(32))
        assertEquals(38, HouseRoomRules.maxRooms(99))
        assertEquals(38, HouseStorage.MAX_ROOMS)
        for (index in 0 until HouseStorage.MAX_ROOMS) {
            HouseStorage.roomVarp(index).asRSCM(RSCMType.VARP)
            HouseStorage.furnitureVarp(index).asRSCM(RSCMType.VARP)
            HouseStorage.furnitureExtVarp(index).asRSCM(RSCMType.VARP)
        }
    }

    @Test
    fun `stairs lead between the floors and the dungeon entrance leads down`() {
        val hall = HouseRoom(HouseRoomType.SkillHall, HouseGrid.START_ROOM + 1, 0)
        val layout = HouseLayout.NEW.withRoom(hall).withFurniture(FurnitureSpot(hall.position, 1), 2)
        assertEquals(2, HouseStairs.stairs(layout, hall.position))
        val up = HouseStairs.target(hall.position, up = true)!!
        assertEquals(hall.position + HouseGrid.ROOM_GRID * HouseGrid.ROOM_GRID, up)
        assertFalse(HouseStairs.connected(layout, hall.position, up = true))
        assertEquals(listOf(HouseRoomType.SkillHallUpper, HouseRoomType.QuestHallUpper), HouseStairs.buildable(HouseRoomType.SkillHall, hall.position, true))
        assertEquals(listOf(HouseRoomType.DungeonStairs), HouseStairs.buildable(HouseRoomType.SkillHall, hall.position, false))
        val above = HouseRoom(HouseRoomType.SkillHallUpper, up, 0)
        val built = layout.withRoom(above).withFurniture(FurnitureSpot(up, 1), 2)
        assertTrue(HouseStairs.connected(built, hall.position, up = true))
        assertTrue(HouseStairs.connected(built, up, up = false))
        assertNull(HouseStairs.target(up, up = true))
        for (name in HouseStairs.UP_STAIRS + HouseStairs.DOWN_STAIRS + HouseStairs.SPIRAL_STAIRS) {
            name.asRSCM(RSCMType.LOC)
        }
        HouseStairs.DUNGEON_ENTRANCE.asRSCM(RSCMType.LOC)
    }

    @Test
    fun `layouts keep track of exit portals`() {
        val layout = HouseLayout.NEW
        assertEquals(1, layout.exitPortals())
        assertEquals(1, layout.exitPortals(HouseGrid.START_ROOM))
        val kitchen = HouseRoom(HouseRoomType.Kitchen, HouseGrid.START_ROOM + 1, 0)
        val built = layout.withRoom(kitchen).withFurniture(FurnitureSpot(kitchen.position, 1), 2)
        assertEquals(kitchen, built.room(kitchen.position))
        val removed = built.withoutRoom(kitchen.position)
        assertEquals(layout, removed)
        assertEquals(0, layout.withoutFurniture(FurnitureSpot(HouseGrid.START_ROOM, 1)).exitPortals())
    }

    companion object {
        @JvmStatic
        @BeforeAll
        fun cache() {
            val root =
                generateSequence(Path.of("").toAbsolutePath()) { it.parent }
                    .first { Files.isRegularFile(it.resolve("game.yml")) }
            val revision =
                Files.readAllLines(root.resolve("game.yml"))
                    .first { it.startsWith("revision:") }
                    .substringAfter(':')
                    .trim()
                    .substringBefore('.')
                    .toInt()
            ServerCacheManager.init(revision).close()
        }
    }
}
