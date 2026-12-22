package org.rsmod.content.skills.construction

import dev.openrune.rscm.RSCM.asRSCM
import dev.openrune.rscm.RSCMType
import org.rsmod.api.table.FurnitureRow

/**
 * The furniture that can be packed at a workbench, each with its flatpack item and the experience
 * making it gives (the same as building it). The cache doesn't link furniture to its flatpack, so
 * [PACKS] pairs them by hand. The globes, lecterns, crystal balls and telescopes have flatpack
 * items that OSRS never lets players make, so they aren't listed.
 * https://oldschool.runescape.wiki/w/Flatpack
 */
internal object Flatpacks {
    data class Flatpack(val obj: String, val row: FurnitureRow, val xp: Int)

    val all: List<Flatpack> by lazy { load() }

    private val byRow: Map<Int, Flatpack> by lazy { all.associateBy { it.row.rowId } }

    /** The flatpack item [row] is packed into, if it has one. */
    fun of(row: FurnitureRow): String? = byRow[row.rowId]?.obj

    private fun load(): List<Flatpack> {
        val rows = mutableMapOf<Int, Pair<FurnitureRow, Int>>()
        for (type in HouseRoomType.entries) {
            val hotspots = type.data.hotspot
            for (slot in 1..hotspots.size) {
                val builddata = hotspots[slot - 1].builddata
                for ((index, row) in builddata.withIndex()) {
                    val option = FurnitureCatalog.option(type, slot, index) ?: continue
                    if (option.hidden) continue
                    rows.putIfAbsent(row.rowId, row to option.xp)
                }
            }
        }
        return PACKS.mapNotNull { (pack, furniture) ->
                val (row, xp) = rows["dbrow.poh_$furniture".asRSCM(RSCMType.DBROW)] ?: return@mapNotNull null
                Flatpack("obj.poh_flatpack_$pack", row, xp)
            }
            .sortedWith(compareBy({ it.row.level }, { it.obj }))
    }

    /** Each flatpack item, without `obj.poh_flatpack_`, and its furniture row, without `dbrow.poh_`. */
    private val PACKS: List<Pair<String, String>> =
        listOf(
            "armchair1" to "armchair_1",
            "armchair2" to "armchair_2",
            "armchair3" to "armchair_3",
            "armchair4" to "armchair_4",
            "armchair5" to "armchair_5",
            "armchair6" to "armchair_6",
            "armchair7" to "armchair_7",
            "bookcase1" to "bookcase_1",
            "bookcase2" to "bookcase_2",
            "bookcase3" to "bookcase_3",
            "beerbarrel1" to "barrel_1",
            "beerbarrel2" to "barrel_2",
            "beerbarrel3" to "barrel_3",
            "beerbarrel4" to "barrel_4",
            "beerbarrel5" to "barrel_5",
            "beerbarrel6" to "barrel_6",
            "kitchentable1" to "kitchentable_1",
            "kitchentable2" to "kitchentable_2",
            "kitchentable3" to "kitchentable_3",
            "diningtable1" to "dining_table_1",
            "diningtable2" to "dining_table_2",
            "diningtable3" to "dining_table_3",
            "diningtable4" to "dining_table_4",
            "diningtable5" to "dining_table_5",
            "diningtable6" to "dining_table_6",
            "diningtable7" to "dining_table_7",
            "diningchair1" to "dining_chairs_1",
            "diningchair2" to "dining_chairs_2",
            "diningchair3" to "dining_chairs_3",
            "diningchair4" to "dining_chairs_4",
            "diningchair5" to "dining_chairs_5",
            "diningchair6" to "dining_chairs_6",
            "diningchair7" to "dining_chairs_7",
            "bed1" to "bed_1",
            "bed2" to "bed_2",
            "bed3" to "bed_3",
            "bed4" to "bed_4",
            "bed5" to "bed_5",
            "bed6" to "bed_6",
            "bed7" to "bed_7",
            "clock1" to "clock_1",
            "clock2" to "clock_2",
            "clock3" to "clock_3",
            "dresser1" to "mirror_1",
            "dresser2" to "mirror_2",
            "dresser3" to "mirror_3",
            "dresser4" to "mirror_4",
            "dresser5" to "mirror_5",
            "dresser6" to "mirror_6",
            "dresser7" to "mirror_7",
            "wardrobe1" to "wardrobe_1",
            "wardrobe2" to "wardrobe_2",
            "wardrobe3" to "wardrobe_3",
            "wardrobe4" to "wardrobe_4",
            "wardrobe5" to "wardrobe_5",
            "wardrobe6" to "wardrobe_6",
            "wardrobe7" to "wardrobe_7",
            "cape_rack" to "cos_room_cape_rack_oak",
            "cape_rack2" to "cos_room_cape_rack_teak",
            "cape_rack3" to "cos_room_cape_rack_mahogany",
            "cape_rack4" to "cos_room_cape_rack_mahogany_gilded",
            "cape_rack5" to "cos_room_cape_rack_marble",
            "cape_rack6" to "cos_room_cape_rack_magic_stone",
            "toy_box" to "cos_room_toy_box_oak",
            "toy_box2" to "cos_room_toy_box_teak",
            "toy_box3" to "cos_room_toy_box_mahogany",
            "magic_wardrobe" to "cos_room_magic_wardrobe_oak",
            "magic_wardrobe2" to "cos_room_magic_wardrobe_carved_oak",
            "magic_wardrobe3" to "cos_room_magic_wardrobe_teak",
            "magic_wardrobe4" to "cos_room_magic_wardrobe_teak_carved",
            "magic_wardrobe5" to "cos_room_magic_wardrobe_mahogany",
            "magic_wardrobe6" to "cos_room_magic_wardrobe_mahogany_gilded",
            "magic_wardrobe7" to "cos_room_magic_wardrobe_marble",
            "armour_case" to "cos_room_armour_case_oak",
            "armour_case2" to "cos_room_armour_case_teak",
            "armour_case3" to "cos_room_armour_case_mahogany",
            "treasure_chest" to "cos_room_treasure_chest_oak",
            "treasure_chest2" to "cos_room_treasure_chest_teak",
            "treasure_chest3" to "cos_room_treasure_chest_mahogany",
            "fancy_dress_box" to "cos_room_fancy_dress_box_oak",
            "fancy_dress_box2" to "cos_room_fancy_dress_box_teak",
            "fancy_dress_box3" to "cos_room_fancy_dress_box_mahogany",
        )
}
