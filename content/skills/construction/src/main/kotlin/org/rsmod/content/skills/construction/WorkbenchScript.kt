package org.rsmod.content.skills.construction

import org.rsmod.api.player.protect.ProtectedAccess
import org.rsmod.api.script.onOpLoc1
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

/**
 * Workshop workbenches pack furniture into flatpacks, in or out of building mode, for the same
 * materials and experience as building it. Better workbenches pack higher-level furniture.
 */
class WorkbenchScript : PluginScript() {
    override fun ScriptContext.startup() {
        for ((tier, maxLevel) in MAX_LEVELS.withIndex()) {
            onOpLoc1("loc.poh_workbench_${tier + 1}") { workAt(maxLevel) }
        }
    }

    private suspend fun ProtectedAccess.workAt(maxLevel: Int) {
        arriveDelay()
        val flatpacks = Flatpacks.all.filter { it.row.level <= maxLevel }
        if (flatpacks.isEmpty()) {
            return
        }
        val rows = flatpacks.map { it.row }
        val index =
            furnitureMenu(rows) { row ->
                row.levelRequirement.all {
                    stat(HouseRoomRules.statRef(it.t0.internalName)) >= it.t1
                } && materials(row) != null
            } ?: return
        val flatpack = flatpacks.getOrNull(index) ?: return
        if (!hasTools(planting = false) || !hasLevels(flatpack.row)) {
            return
        }
        val materials = materials(flatpack.row)
        if (materials == null) {
            mesbox(missingText(flatpack.row))
            return
        }
        if (!takeMaterials(materials)) {
            mesbox(missingText(flatpack.row))
            return
        }
        anim(PACK_SEQ)
        invAdd(inv, flatpack.obj)
        statAdvance(CONSTRUCTION, flatpack.xp.toDouble())
        delay(PACK_TICKS)
    }

    private companion object {
        /** The highest level of furniture each workbench packs, wooden to bench with lathe. */
        val MAX_LEVELS = listOf(20, 40, 60, 80, 99)
        const val CONSTRUCTION = "stat.construction"
        const val PACK_SEQ = "seq.human_poh_build"
        const val PACK_TICKS = 8
    }
}
