package org.rsmod.content.skills.construction

import dev.openrune.rscm.RSCM.asRSCM
import dev.openrune.rscm.RSCMType
import org.rsmod.api.invtx.invTransaction
import org.rsmod.api.invtx.select
import org.rsmod.api.player.protect.ProtectedAccess
import org.rsmod.api.table.FurnitureRow
import org.rsmod.content.skills.construction.FurnitureMaterials.ANY_NAILS
import org.rsmod.content.skills.construction.FurnitureMaterials.HAMMERS
import org.rsmod.content.skills.construction.FurnitureMaterials.SAWS
import org.rsmod.content.skills.construction.FurnitureMaterials.WATERING_CANS

// The tools, levels and materials building furniture needs, shared by every way of building it.

/**
 * Whether the player has the tools to build: a watering can for [planting] in a garden, a saw
 * and a hammer for anything else.
 */
internal fun ProtectedAccess.hasTools(planting: Boolean): Boolean {
    if (planting) {
        if (WATERING_CANS.none { it in inv }) {
            // UNVERIFIED: wording.
            mes("You need a watering can to plant this.")
            return false
        }
        return true
    }
    if (HAMMERS.none { it in inv || it in worn } || SAWS.none { it in inv || it in worn }) {
        mes("You need a saw and a hammer in order to make furniture.")
        return false
    }
    return true
}

/** Whether the player has every level [row] needs, saying which one they lack. */
internal fun ProtectedAccess.hasLevels(row: FurnitureRow): Boolean {
    for (requirement in row.levelRequirement) {
        val stat = HouseRoomRules.statRef(requirement.t0.internalName)
        val needed = requirement.t1
        if (stat(stat) < needed) {
            // UNVERIFIED: wording.
            mes("You need a ${HouseRoomRules.statLabel(stat)} level of $needed to build that.")
            return false
        }
    }
    return true
}

/**
 * The items and counts [row] takes from the inventory, with its nails taken best first, or null
 * when anything is missing.
 */
internal fun ProtectedAccess.materials(row: FurnitureRow): List<Pair<String, Int>>? {
    val taken = mutableListOf<Pair<String, Int>>()
    for (material in row.materialCost) {
        var left = material.t1
        for (obj in FurnitureMaterials.accepted(material.t0.internalName.objName())) {
            if (left == 0) break
            val take = minOf(left, inv.count(obj))
            if (take > 0) taken += obj to take
            left -= take
        }
        if (left > 0) return null
    }
    return taken
}

internal fun ProtectedAccess.takeMaterials(materials: List<Pair<String, Int>>): Boolean {
    if (materials.isEmpty()) {
        return true
    }
    return player
        .invTransaction(inv) {
            val from = select(inv)
            for ((name, count) in materials) {
                delete {
                    this.from = from
                    this.obj = name.asRSCM(RSCMType.OBJ)
                    this.strictCount = count
                }
            }
        }
        .success
}

/** As [materials], but nothing is needed while the admin `::unlcon` toggle is on. */
internal fun ProtectedAccess.buildMaterials(row: FurnitureRow): List<Pair<String, Int>>? =
    if (ConstructionCheat.isOn(player)) emptyList() else materials(row)

internal fun ProtectedAccess.missingText(row: FurnitureRow): String {
    val lines =
        row.materialCost.joinToString("<br>") { material ->
            val name = material.t0.internalName.objName()
            val have = FurnitureMaterials.accepted(name).sumOf { inv.count(it) }
            val colour = if (have >= material.t1) "000000" else "ff0000"
            "<col=$colour>${material.t1} x ${displayName(material.t0.name, name)}</col>"
        }
    return "You don't have the right materials:<br>$lines"
}

internal fun displayName(name: String, internal: String): String =
    if (internal == ANY_NAILS) "Nails" else name

internal fun String.objName(): String = if (startsWith("obj.")) this else "obj.$this"

internal object FurnitureMaterials {
    const val ANY_NAILS = "obj.any_nails"

    val WATERING_CANS = (1..8).map { "obj.watering_can_$it" } + "obj.zeah_wateringcan"

    val HAMMERS = listOf("obj.hammer", "obj.imcando_hammer")
    val SAWS =
        listOf(
            "obj.poh_saw",
            "obj.wearable_saw",
            "obj.wearable_saw_offhand",
            "obj.eyeglo_crystal_saw",
        )

    /** Nails are used best first, as on OSRS. */
    val NAILS =
        listOf(
            "obj.nails_dragon",
            "obj.nails_rune",
            "obj.nails_adamant",
            "obj.nails_mithril",
            "obj.nails_black",
            "obj.nails",
            "obj.nails_iron",
            "obj.nails_bronze",
        )

    /**
     * The objs that count as [material], used in order: any nails, best first, and a Pharaoh's
     * sceptre with or without charges for the spellbook altars.
     * https://oldschool.runescape.wiki/w/Occult_altar
     */
    fun accepted(material: String): List<String> =
        when (material) {
            ANY_NAILS -> NAILS
            SCEPTRE -> listOf(SCEPTRE, "obj.pharaohs_sceptre_charged", "obj.pharaohs_sceptre_charged_initial")
            else -> listOf(material)
        }

    private const val SCEPTRE = "obj.pharaohs_sceptre"
}
