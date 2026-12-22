package org.rsmod.content.skills.construction

import org.rsmod.api.table.FurnitureRow

/**
 * The furniture that can be built, by room and hotspot slot. Each slot lists its options in the
 * order of the hotspot's `builddata` in the cache, which gives their names, levels and materials;
 * options past the end of a list, null options and [FurnitureOption.hidden] ones (league, bingo
 * and other reward furniture) aren't offered, and slots with no options are hidden. Rooms and
 * slots not written out here come from [GeneratedFurniture]. The cache has no experience for
 * furniture, so [FurnitureOption.xp] is kept here, from the OSRS wiki.
 */
internal object FurnitureCatalog {
    const val OCCULT_ALTAR = "loc.poh_altar_occult"

    /** The occult altar's looks, one for each spellbook in spellbook order (standard, ancient, lunar, Arceuus). */
    val OCCULT_ALTAR_LOOKS: List<String> =
        listOf("standard", "ancient", "lunar", "arceuus").map { "loc.poh_altar_occult_$it" }

    private val options: Map<Pair<HouseRoomType, Int>, List<FurnitureOption?>> =
        buildMap<Pair<HouseRoomType, Int>, List<FurnitureOption?>> {
            val chairs = singles(listOf(58, 87, 87, 120, 180, 180, 280)) { "loc.poh_chair$it" }
            val rugs =
                listOf(30, 60, 360).mapIndexed { i, xp ->
                    FurnitureOption(
                        xp,
                        mapOf(
                            "_corner" to "loc.poh_rugcorner${i + 1}",
                            "_side" to "loc.poh_rugside${i + 1}",
                            "_middle" to "loc.poh_rugmiddle${i + 1}",
                        ),
                    )
                }
            val fireplaces = singles(listOf(30, 40, 500)) { "loc.poh_fireplace_$it" }
            val curtains = singles(listOf(132, 225, 315)) { "loc.poh_curtains_$it" }

            put(HouseRoomType.Parlour to 1, chairs)
            put(HouseRoomType.Parlour to 2, chairs)
            put(HouseRoomType.Parlour to 3, chairs)
            put(HouseRoomType.Parlour to 4, rugs)
            put(HouseRoomType.Parlour to 5, singles(listOf(115, 180, 420)) { "loc.poh_bookcase$it" })
            put(HouseRoomType.Parlour to 6, fireplaces)
            put(HouseRoomType.Parlour to 7, curtains)
            put(
                HouseRoomType.Kitchen to 1,
                listOf(40, 60, 80, 80, 100, 120, 160).mapIndexed { i, xp ->
                    FurnitureOption.single(xp, "loc.poh_stove_${i + 1}")
                },
            )
            put(
                HouseRoomType.Kitchen to 2,
                listOf(87, 147, 147, 240, 240, 330, 930).mapIndexed { i, xp ->
                    FurnitureOption(
                        xp,
                        mapOf(
                            "" to "loc.poh_kitchen_shelves_${i + 1}",
                            "_crockery" to "loc.poh_kitchen_crockery_${i + 1}",
                        ),
                    )
                },
            )
            put(
                HouseRoomType.Kitchen to 5,
                listOf(228, 480, 750).mapIndexed { i, xp ->
                    FurnitureOption.single(xp, "loc.poh_larder_${i + 1}")
                },
            )
            put(
                HouseRoomType.Kitchen to 6,
                listOf(100, 200, 300).mapIndexed { i, xp ->
                    FurnitureOption.single(xp, "loc.poh_sink_${i + 1}")
                },
            )
            put(
                HouseRoomType.Kitchen to 7,
                listOf(87, 180, 270).mapIndexed { i, xp ->
                    FurnitureOption.single(xp, "loc.poh_kitchentable_${i + 1}")
                },
            )
            val benches = singles(listOf(115, 240, 240, 360, 360, 560, 1760)) { "loc.poh_diningchairs_$it" }
            put(
                HouseRoomType.DiningRoom to 1,
                singles(listOf(115, 240, 360, 360, 600, 840, 3100)) { "loc.poh_diningtable_$it" },
            )
            put(HouseRoomType.DiningRoom to 2, benches)
            put(HouseRoomType.DiningRoom to 3, benches)
            put(HouseRoomType.DiningRoom to 4, fireplaces)
            put(HouseRoomType.DiningRoom to 5, curtains)

            put(
                HouseRoomType.Bedroom to 1,
                singles(listOf(117, 210, 330, 300, 480, 450, 1330)) { "loc.poh_bed_$it" },
            )
            put(
                HouseRoomType.Bedroom to 2,
                singles(listOf(58, 120, 180, 180, 270, 420, 720)) { "loc.poh_wardrobe_$it" },
            )
            put(
                HouseRoomType.Bedroom to 3,
                singles(listOf(30, 61, 121, 181, 182, 281, 582)) { "loc.poh_mirror_$it" },
            )
            put(HouseRoomType.Bedroom to 4, curtains)
            put(HouseRoomType.Bedroom to 5, rugs)
            put(HouseRoomType.Bedroom to 6, fireplaces)

            // Chapel furniture is built in its Saradomin style.
            put(
                HouseRoomType.Chapel to 1,
                singles(listOf(120, 120, 120, 960, 960, 960, 1160)) { "loc.poh_icon_$it" },
            )
            put(
                HouseRoomType.Chapel to 2,
                singles(listOf(240, 360, 390, 590, 910, 1030, 2230)) { "loc.poh_altar_saradomin_$it" },
            )
            // Steel torches come first in the build list, but are the second torch loc.
            put(
                HouseRoomType.Chapel to 3,
                listOf(80 to 2, 58 to 1, 124 to 3, 46 to 4, 280 to 5, 600 to 6, 1040 to 7).map {
                    (xp, loc) ->
                    FurnitureOption.single(xp, "loc.poh_torch_$loc")
                },
            )
            put(
                HouseRoomType.Chapel to 4,
                listOf(
                    FurnitureOption.single(228, "loc.poh_rimmington_window_shutters"),
                    FurnitureOption.single(4, "loc.poh_rimmington_window_saradomin"),
                    FurnitureOption.single(5, "loc.poh_rimmington_window_saradomin2"),
                ),
            )
            put(HouseRoomType.Chapel to 5, rugs)
            put(
                HouseRoomType.Chapel to 6,
                listOf(
                    FurnitureOption.single(40, "loc.poh_statue_monk"),
                    FurnitureOption.single(500, "loc.poh_statue_angel"),
                    FurnitureOption.single(1500, "loc.poh_statue_saradomin"),
                ),
            )
            put(
                HouseRoomType.Chapel to 7,
                singles(listOf(323, 480, 680)) { "loc.poh_musical_thing_$it" },
            )

            // A frame shows as a portal once directed, which is removed like the frame.
            val portals =
                listOf(270 to "teak", 420 to "mag", 1500 to "marble").mapIndexed { frame, (xp, name) ->
                    val empty = "loc.poh_portal_${name}_empty"
                    FurnitureOption(
                        xp,
                        mapOf("" to empty),
                        ops = listOf(empty) + PortalChamber.clickable(frame),
                    )
                }
            put(HouseRoomType.PortalChamber to 4, portals)
            put(HouseRoomType.PortalChamber to 5, portals)
            put(HouseRoomType.PortalChamber to 6, portals)
            put(
                HouseRoomType.PortalChamber to 7,
                listOf(
                    FurnitureOption.single(40, "loc.poh_teleport_centrepiece"),
                    FurnitureOption.single(500, "loc.poh_teleport_centrepiece_grand"),
                    FurnitureOption.single(2000, "loc.poh_scrying_pool"),
                ),
            )

            // Each pool after the first is an upgrade of the one before it.
            put(
                HouseRoomType.SuperiorGarden to 3,
                listOf(
                        706 to "restoration",
                        850 to "revitalisation",
                        900 to "rejuvenation",
                        1950 to "recovery",
                        3107 to "regeneration",
                    )
                    .mapIndexed { i, (xp, pool) ->
                        FurnitureOption(xp, mapOf("" to "loc.poh_pool_$pool"), upgrade = i > 0)
                    },
            )
            val seating =
                listOf(540 to "teak", 840 to "gnome", 3000 to "marble", 2331 to "obsidian").map {
                    (xp, bench) ->
                    FurnitureOption(
                        xp,
                        mapOf(
                            "_left" to "loc.poh_garden_bench_${bench}_left",
                            "_right" to "loc.poh_garden_bench_${bench}_right",
                        ),
                    )
                }
            put(HouseRoomType.SuperiorGarden to 6, seating)
            put(HouseRoomType.SuperiorGarden to 7, seating)

            put(
                HouseRoomType.AchievementGallery to 1,
                listOf(
                    FurnitureOption.single(1490, "loc.poh_altar_ancient"),
                    FurnitureOption.single(1957, "loc.poh_altar_lunar"),
                    FurnitureOption.single(3888, "loc.poh_altar_dark"),
                    // Upgraded from any of the three, with the materials of the other two. Its
                    // look follows the spellbook in use, and every look carries its options.
                    FurnitureOption(
                        3445,
                        mapOf("" to OCCULT_ALTAR),
                        upgrade = true,
                        ops = OCCULT_ALTAR_LOOKS,
                    ),
                ),
            )
            // Each box after the first is an upgrade of the one before it. The box is a multiloc
            // whose look follows the destination last used, and every look carries its options.
            put(
                HouseRoomType.AchievementGallery to 3,
                listOf(605, 1350, 2680).mapIndexed { i, xp ->
                    val tier = i + 1
                    FurnitureOption(
                        xp,
                        mapOf("" to "loc.poh_jewellery_box_$tier"),
                        upgrade = i > 0,
                        ops = JewelleryBoxes.looks(tier),
                    )
                },
            )
            put(HouseRoomType.CombatRoom to CombatRoom.RING_SLOT, combatRings())
            // The ornate dummy can be swapped between its undead and plain looks.
            put(
                HouseRoomType.CombatRoom to CombatRoom.DUMMY_SLOT,
                listOf(
                    FurnitureOption.single(660, "loc.poh_combat_dummy"),
                    FurnitureOption(220, mapOf("" to "loc.poh_combat_dummy_undeadslayer"), upgrade = true),
                    FurnitureOption(
                        300,
                        mapOf("" to CombatRoom.ORNATE.first()),
                        upgrade = true,
                        ops = CombatRoom.ORNATE,
                    ),
                ),
            )
            // Every other room and slot comes from the cache, matched to its built locs.
            for ((key, list) in GeneratedFurniture.options) {
                if (key !in this) put(key, list)
            }
        }

    fun options(room: HouseRoomType, slot: Int): List<FurnitureOption?> =
        options[room to slot].orEmpty()

    fun option(room: HouseRoomType, slot: Int, option: Int): FurnitureOption? =
        options(room, slot).getOrNull(option)

    /** Whether [option] of [slot] in [room] is offered on an empty hotspot's build menu. */
    fun offered(room: HouseRoomType, slot: Int, option: Int): Boolean {
        val furniture = option(room, slot, option) ?: return false
        return !furniture.upgrade && !furniture.hidden
    }

    /** Whether anything on [slot] of [room] can be built from its hotspot. */
    fun buildable(room: HouseRoomType, slot: Int): Boolean =
        options(room, slot).indices.any { offered(room, slot, it) }

    /** Every loc players click on built furniture, for its Remove option. */
    val locs: Set<String> = options.values.flatten().filterNotNull().flatMap { it.ops }.toSet()

    /**
     * The tiers that can be built over option [current] of [slot] in [room], whose OSRS build list
     * is [builddata]. A row of the list that names an upgrade source is an upgrade of the option it
     * names: relative sources count back from the row, absolute ones count from one. Some upgrades
     * are priced by rows that are on no build list, such as the occult altar from each of the
     * three spellbook altars; [UNLISTED_UPGRADES] says which listed option each of those builds.
     * https://oldschool.runescape.wiki/w/Occult_altar
     */
    fun upgrades(
        room: HouseRoomType,
        slot: Int,
        current: Int,
        builddata: List<FurnitureRow>,
    ): List<FurnitureUpgrade> {
        val upgrades = mutableListOf<FurnitureUpgrade>()
        for ((index, row) in builddata.withIndex()) {
            if (index != current && buildsOver(room, slot, index) && row.upgradeSource(index) == current) {
                upgrades += FurnitureUpgrade(index, row)
            }
        }
        for ((unlisted, target) in unlistedUpgrades) {
            val index = builddata.indexOfFirst { it.rowId == target.rowId }
            if (index < 0 || index == current || !buildsOver(room, slot, index)) continue
            if (unlisted.upgradeSource(index) == current) {
                upgrades += FurnitureUpgrade(index, unlisted)
            }
        }
        return upgrades
    }

    private fun buildsOver(room: HouseRoomType, slot: Int, index: Int): Boolean =
        option(room, slot, index)?.hidden == false

    private fun FurnitureRow.upgradeSource(index: Int): Int? {
        val relative = upgradeSourceRelative
        val absolute = upgradeSourceAbsolute
        return when {
            relative != null -> index - relative
            absolute != null -> absolute - 1
            else -> null
        }
    }

    private val unlistedUpgrades: List<Pair<FurnitureRow, FurnitureRow>> by lazy {
        UNLISTED_UPGRADES.map { (row, target) -> FurnitureRow.getRow(row) to FurnitureRow.getRow(target) }
    }

    /**
     * The built furniture that can be upgraded, by the loc players click, with its room and slot.
     */
    val upgradable: Map<String, Pair<HouseRoomType, Int>> by lazy {
        options
            .flatMap { (key, list) ->
                val (room, slot) = key
                val builddata = room.data.hotspot.getOrNull(slot - 1)?.builddata.orEmpty()
                list.withIndex().flatMap { (index, option) ->
                    if (option == null || upgrades(room, slot, index, builddata).isEmpty()) {
                        emptyList()
                    } else {
                        option.ops.map { it to key }
                    }
                }
            }
            .toMap()
    }

    /** Upgrade rows on no build list, with the listed row of what each one builds. */
    private val UNLISTED_UPGRADES: List<Pair<String, String>> =
        listOf(
            "dbrow.poh_achievementgallery_altar_ecumenical_fromlunar" to
                "dbrow.poh_achievementgallery_altar_ecumenical_fromancient",
            "dbrow.poh_achievementgallery_altar_ecumenical_fromarceuus" to
                "dbrow.poh_achievementgallery_altar_ecumenical_fromancient",
            "dbrow.poh_trophy_head_blank_upgradetomahogany" to "dbrow.poh_trophy_head_blank_mahogany",
            "dbrow.poh_trophy_head_blank_upgradetogilded" to "dbrow.poh_trophy_head_blank_gilded",
            "dbrow.poh_trophy_fish_blank_upgradetoteak" to "dbrow.poh_trophy_fish_blank_teak",
            "dbrow.poh_trophy_fish_blank_upgradetomahogany" to "dbrow.poh_trophy_fish_blank_mahogany",
        )

    /**
     * The combat room's rings. The ring space is a square of floor tiles inside a square of walls,
     * and each wall hotspot's name lists the rings that build on it: the boxing, fencing and
     * combat rings put mats on the floor and ropes on the outer walls; the ranging pedestals
     * put a magic circle in two opposite corners, each closed in by magic barriers; the balance
     * beam runs along the north side, railed off from the rest of the ring.
     * https://oldschool.runescape.wiki/w/Combat_room#Combat_ring
     */
    private fun combatRings(): List<FurnitureOption> {
        fun ring(xp: Int, mat: String, wall: String, red: String, blue: String, corner: String) =
            FurnitureOption(
                xp,
                mapOf(
                    "_floor_middle" to "${mat}middle",
                    "_floor_n" to "${mat}side",
                    "_floor_s" to "${mat}side",
                    "_floor_side" to "${mat}side",
                    "_floor_ne" to "${mat}corner",
                    "_floor_nw" to "${mat}corner",
                    "_floor_se" to "${mat}corner",
                    "_floor_sw" to "${mat}corner",
                    "_wall_combat" to wall,
                    "_wall_everything" to wall,
                    "_wall_ranging_combat" to wall,
                    "_wall_combat_agility" to wall,
                    "_wall_redcorner" to red,
                    "_wall_bluecorner" to blue,
                    "_wall_cobat_corner" to corner,
                    "_wall_combat_agility_corner" to corner,
                ),
            )
        val fencing = "loc.poh_fencing_ringwall"
        val combat = "loc.poh_combat_ringwall"
        val barrier = "loc.poh_magic_circle_wall"
        val rail = "loc.poh_agility_rail"
        return listOf(
            ring(
                420,
                "loc.poh_boxing_ring_mat_",
                "loc.poh_boxing_ringwall_white",
                "loc.poh_boxing_ringwall_red",
                "loc.poh_boxing_ringwall_blue",
                "loc.poh_boxing_ringwall_corner",
            ),
            ring(570, "loc.poh_fencing_ring_mat_", fencing, fencing, fencing, fencing),
            ring(630, "loc.poh_combat_mat_", combat, combat, combat, combat),
            FurnitureOption(
                720,
                mapOf(
                    "_floor_nw" to "loc.poh_magic_circle_mat",
                    "_floor_se" to "loc.poh_magic_circle_mat",
                    "_wall_everything" to barrier,
                    "_wall_ranging" to barrier,
                    "_wall_ranging_agility" to barrier,
                    "_wall_ranging_combat" to barrier,
                ),
            ),
            // UNVERIFIED: which end of the beam is which.
            FurnitureOption(
                1000,
                mapOf(
                    "_floor_nw" to "loc.poh_balancebeam_endl",
                    "_floor_n" to "loc.poh_balancebeam_middle",
                    "_floor_ne" to "loc.poh_balancebeam_endr",
                    "_wall_everything" to rail,
                    "_wall_agility" to rail,
                    "_wall_ranging_agility" to rail,
                    "_wall_combat_agility" to rail,
                    "_wall_combat_agility_corner" to rail,
                ),
            ),
        )
    }

    private fun singles(xps: List<Int>, loc: (Int) -> String): List<FurnitureOption> =
        xps.mapIndexed { i, xp -> FurnitureOption.single(xp, loc(i + 1)) }
}

/**
 * One piece of furniture: the loc built on each piece of its hotspot (keyed as in
 * [HouseHotspots.piece], empty for single-piece hotspots) and its experience. An [upgrade] is only
 * built over a lower tier, as [FurnitureCatalog.upgrades] finds, never on an empty hotspot. [hidden] options are reward furniture
 * the build menu never lists, such as league items. [ops] are the locs players click on,
 * which differ from [locs] for multilocs.
 */
/** A tier built over furniture: the [option] it becomes and the [row] with its level and materials. */
internal class FurnitureUpgrade(val option: Int, val row: FurnitureRow)

internal class FurnitureOption(
    val xp: Int,
    val locs: Map<String, String>,
    val upgrade: Boolean = false,
    val ops: List<String> = locs.values.toList(),
    val hidden: Boolean = false,
) {
    fun loc(piece: String): String? = locs[piece]

    companion object {
        fun single(xp: Int, loc: String): FurnitureOption = FurnitureOption(xp, mapOf("" to loc))
    }
}
