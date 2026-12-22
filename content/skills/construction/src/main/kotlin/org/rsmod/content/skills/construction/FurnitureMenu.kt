package org.rsmod.content.skills.construction

import dev.openrune.definition.type.widget.IfEvent
import dev.openrune.rscm.RSCM.asRSCM
import dev.openrune.rscm.RSCMType
import org.rsmod.api.player.protect.ProtectedAccess
import org.rsmod.api.table.FurnitureRow

/**
 * Opens the furniture creation menu on [rows], one entry each with its level and materials, and
 * returns the index picked. Entries [canBuild] turns down are greyed out, as on OSRS. Building at
 * a hotspot and making flatpacks at a workbench share it.
 */
internal suspend fun ProtectedAccess.furnitureMenu(
    rows: List<FurnitureRow>,
    canBuild: (FurnitureRow) -> Boolean,
): Int? {
    ifOpenMainModal(FURNITURE_MENU)
    for ((i, row) in rows.withIndex()) {
        runClientScript(
            FURNITURE_ENTRY_SCRIPT.asRSCM(RSCMType.CLIENTSCRIPT),
            i + 1,
            row.modelObj.id,
            row.level,
            furnitureEntryText(row),
            if (canBuild(row)) 1 else 0,
        )
    }
    runClientScript(FURNITURE_LAYOUT_SCRIPT.asRSCM(RSCMType.CLIENTSCRIPT), rows.size, 0)
    ifSetEvents(FURNITURE_CONTENTS, 1..rows.size, IfEvent.PauseButton)
    val input = pauseButton()
    if (!input.isComponentType(FURNITURE_CONTENTS) || input.subcomponent !in 1..rows.size) {
        return null
    }
    return input.subcomponent - 1
}

/** A menu entry's text: the name, then a line per material, as `Name|Plank: 2<br>Nails: 2`. */
internal fun furnitureEntryText(row: FurnitureRow): String {
    val lines =
        row.materialCost.map { "${displayName(it.t0.name, it.t0.internalName.objName())}: ${it.t1}" }
    val padded = lines + List((MENU_LINES - lines.size).coerceAtLeast(0)) { "" }
    return "${row.name}|${padded.joinToString("<br>")}"
}

private const val FURNITURE_MENU = "interface.poh_furniture_creation"
private const val FURNITURE_CONTENTS = "component.poh_furniture_creation:contents"
private const val FURNITURE_ENTRY_SCRIPT = "clientscript.poh_furniture_creation_entry_old"
private const val FURNITURE_LAYOUT_SCRIPT = "clientscript.[clientscript,script1406]"
private const val MENU_LINES = 4
