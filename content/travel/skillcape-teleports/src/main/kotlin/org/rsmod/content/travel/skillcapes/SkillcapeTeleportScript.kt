package org.rsmod.content.travel.skillcapes

import dev.openrune.rscm.RSCM
import dev.openrune.rscm.RSCMType
import jakarta.inject.Inject
import org.rsmod.api.player.hook.HouseTeleportHook
import org.rsmod.api.player.hook.ItemTeleportCaster
import org.rsmod.api.player.hook.TeleportType
import org.rsmod.api.player.protect.ProtectedAccess
import org.rsmod.api.script.onOpHeld3
import org.rsmod.api.script.onOpHeld4
import org.rsmod.api.script.onOpHeldSubOp
import org.rsmod.api.script.onOpWorn3
import org.rsmod.api.script.onOpWorn4
import org.rsmod.api.script.onOpWorn5
import org.rsmod.api.script.onOpWornSubOp
import org.rsmod.api.table.SkillcapeTeleportDestinationsRow
import org.rsmod.game.inv.Inventory
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

class SkillcapeTeleportScript
@Inject
constructor(
    private val caster: ItemTeleportCaster,
    private val houseHooks: Set<@JvmSuppressWildcards HouseTeleportHook>,
) : PluginScript() {
    private val byCape: Map<String, List<SkillcapeTeleportDestinationsRow>> =
        SkillcapeTeleportDestinationsRow.all()
            .flatMap { row -> row.capes.map { RSCM.getReverseMapping(RSCMType.OBJ, it.id) to row } }
            .groupBy({ it.first }, { it.second })

    override fun ScriptContext.startup() {
        for ((cape, rows) in byCape) {
            for (row in rows) {
                val heldOp = row.heldOp
                if (heldOp != null && row.heldSubop == null) {
                    bindHeldOp(cape, heldOp, row)
                }
                val wornOp = row.wornOp
                if (wornOp != null && row.wornSubop == null) {
                    bindWornOp(cape, wornOp, row)
                }
            }
            val heldSubMenu = rows.filter { it.heldSubop != null }
            if (heldSubMenu.isNotEmpty()) {
                onOpHeldSubOp(cape) { event ->
                    val row =
                        heldSubMenu.firstOrNull {
                            it.heldOp == event.op.slot && it.heldSubop == event.subop
                        }
                    when {
                        row != null -> teleport(row, inv, event.slot)
                        cape in CONSTRUCTION_CAPES &&
                            event.op.slot == TELEPORT_OP &&
                            event.subop == HOME_SUBOP -> houseTeleport()
                    }
                }
            }
            val wornSubMenu = rows.filter { it.wornSubop != null }
            if (wornSubMenu.isNotEmpty()) {
                onOpWornSubOp(cape) { event ->
                    val row =
                        wornSubMenu.firstOrNull { it.wornOp == event.op && it.wornSubop == event.subop }
                    when {
                        row != null -> teleport(row, player.worn, event.slot)
                        cape in CONSTRUCTION_CAPES &&
                            event.op == TELEPORT_OP &&
                            event.subop == HOME_SUBOP -> houseTeleport()
                    }
                }
            }
        }
        // The Construction cape's Tele to POH, and the Home choice of its Teleport menu, go to the
        // house the way a house teleport does: inside or outside as the house options say.
        for (cape in CONSTRUCTION_CAPES) {
            onOpHeld4(cape) { houseTeleport() }
            onOpWorn4(cape) { houseTeleport() }
        }
    }

    private fun ScriptContext.bindHeldOp(
        cape: String,
        op: Int,
        row: SkillcapeTeleportDestinationsRow,
    ) {
        when (op) {
            3 -> onOpHeld3(cape) { teleport(row, inv, it.slot) }
            4 -> onOpHeld4(cape) { teleport(row, inv, it.slot) }
            else -> error("Unsupported held op $op for $cape")
        }
    }

    private fun ScriptContext.bindWornOp(
        cape: String,
        op: Int,
        row: SkillcapeTeleportDestinationsRow,
    ) {
        when (op) {
            3 -> onOpWorn3(cape) { teleport(row, player.worn, it.slot) }
            4 -> onOpWorn4(cape) { teleport(row, player.worn, it.slot) }
            5 -> onOpWorn5(cape) { teleport(row, player.worn, it.slot) }
            else -> error("Unsupported worn op $op for $cape")
        }
    }

    private suspend fun ProtectedAccess.teleport(
        row: SkillcapeTeleportDestinationsRow,
        container: Inventory,
        slot: Int,
    ) {
        if (actionDelay > mapClock) return
        val selected = container[slot] ?: return
        if (row.capes.none { it.id == selected.id }) return
        val stat = row.stat
        if (stat != null && statBase(RSCM.getReverseMapping(RSCMType.STAT, stat.id)) < MAX_LEVEL) {
            mes("You need to have a level of $MAX_LEVEL in that skill.")
            return
        }
        if (!isUnlocked(row)) return
        with(caster) {
            cast(TeleportType.Standard, row.coords) {
                container[slot] == selected && isUnlocked(row)
            }
        }
    }

    private fun ProtectedAccess.isUnlocked(row: SkillcapeTeleportDestinationsRow): Boolean {
        val varbit = row.unlockVarbit ?: return true
        if (vars[RSCM.getReverseMapping(RSCMType.VARBIT, varbit)] != 0) return true
        mes(checkNotNull(row.unlockMessage))
        return false
    }

    private suspend fun ProtectedAccess.houseTeleport() {
        if (actionDelay > mapClock) {
            return
        }
        if (statBase("stat.construction") < MAX_LEVEL) {
            mes("You need to have a level of $MAX_LEVEL in that skill.")
            return
        }
        val house = houseHooks.firstOrNull() ?: return
        val outside = house.outside(player)
        if (outside == null) {
            // UNVERIFIED: wording, the same as the house tablets'.
            mes("You need to purchase a house before you can use this teleport.")
            return
        }
        if (house.teleportsOutside(player)) {
            with(caster) { cast(TeleportType.Standard, outside) }
            return
        }
        with(caster) { castWith(TeleportType.Standard) { house.inside(player) } }
    }

    private companion object {
        private const val MAX_LEVEL = 99
        private const val TELEPORT_OP = 3
        private const val HOME_SUBOP = 0
        private val CONSTRUCTION_CAPES =
            setOf("obj.skillcape_construction", "obj.skillcape_construction_trimmed")
    }
}
