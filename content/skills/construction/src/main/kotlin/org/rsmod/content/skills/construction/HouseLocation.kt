package org.rsmod.content.skills.construction

import org.rsmod.map.CoordGrid

/**
 * The towns a house can be moved to. [id] is the `poh_house_location` varbit value, [portal] the
 * town's house portal and [exit] the tile in front of it, where players arrive when they leave.
 */
internal enum class HouseLocation(
    val id: Int,
    val displayName: String,
    val portal: String,
    val exit: CoordGrid,
) {
    Rimmington(1, "Rimmington", "loc.poh_rimmington_portal", CoordGrid(2953, 3224)),
    Taverley(2, "Taverley", "loc.poh_taverly_portal", CoordGrid(2893, 3465)),
    Pollnivneach(3, "Pollnivneach", "loc.poh_pollnivneach_portal", CoordGrid(3340, 3003)),
    Rellekka(4, "Rellekka", "loc.poh_rellekka_portal", CoordGrid(2670, 3631)),
    Brimhaven(5, "Brimhaven", "loc.poh_brimhaven_portal", CoordGrid(2757, 3178)),
    Yanille(6, "Yanille", "loc.poh_yanille_portal", CoordGrid(2544, 3096)),
    Hosidius(8, "Hosidius", "loc.poh_kourend_portal", CoordGrid(1742, 3517)),
    Prifddinas(9, "Prifddinas", "loc.poh_prifddinas_portal", CoordGrid(3239, 6076)),
    Aldarin(13, "Aldarin", "loc.poh_aldarin_portal", CoordGrid(1422, 2963));

    companion object {
        fun of(id: Int): HouseLocation? = entries.firstOrNull { it.id == id }
    }
}
