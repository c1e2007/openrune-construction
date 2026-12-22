package org.rsmod.content.skills.construction

import dev.openrune.ServerCacheManager
import dev.openrune.definition.type.widget.IfEvent
import dev.openrune.rscm.RSCM
import dev.openrune.rscm.RSCM.asRSCM
import dev.openrune.rscm.RSCMType
import jakarta.inject.Inject
import org.rsmod.api.player.hook.ItemTeleportCaster
import org.rsmod.api.player.hook.TeleportType
import org.rsmod.api.player.protect.ProtectedAccess
import org.rsmod.api.player.vars.intVarBit
import org.rsmod.api.script.onOpLoc2
import org.rsmod.api.script.onOpLoc3
import org.rsmod.api.table.TeleportJewelleryDestinationsRow
import org.rsmod.content.quest.manager.QuestRequirements
import org.rsmod.game.entity.Player
import org.rsmod.map.CoordGrid
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

/**
 * The jewellery box's Teleport Menu, which opens the box interface on the destinations of its tier,
 * and its quick option to the destination last used.
 */
class JewelleryBoxScript @Inject constructor(private val caster: ItemTeleportCaster) :
    PluginScript() {
    override fun ScriptContext.startup() {
        for (tier in 1..JewelleryBoxes.TIERS) {
            for (look in JewelleryBoxes.looks(tier)) {
                onOpLoc2(look) { teleportMenu(tier) }
            }
            for (index in 0 until JewelleryBoxes.reach(tier)) {
                onOpLoc3(JewelleryBoxes.look(tier, index)) { teleport(index) }
            }
        }
    }

    private suspend fun ProtectedAccess.teleportMenu(tier: Int) {
        arriveDelay()
        ifOpenMainModal(INTERFACE)
        // UNVERIFIED: title, from the box's name.
        runClientScript(INIT_SCRIPT.asRSCM(RSCMType.CLIENTSCRIPT), tier, unlocked(), TITLES[tier - 1])
        ifSetEvents(BUTTONS, 0 until JewelleryBoxes.reach(tier), IfEvent.PauseButton)
        val input = pauseButton()
        ifClose()
        if (!input.isComponentType(BUTTONS)) {
            return
        }
        val index = input.subcomponent
        if (index !in 0 until JewelleryBoxes.reach(tier)) {
            return
        }
        teleport(index)
    }

    private suspend fun ProtectedAccess.teleport(index: Int) {
        val row = destination(index)
        if (!isUnlocked(row)) {
            mesbox(LOCKED_DESTINATION)
            return
        }
        with(caster) {
            cast(TeleportType.Standard, landing(row)) {
                player.lastBoxDestination = index + 1
                true
            }
        }
    }

    /**
     * The interface strikes out destinations whose bit is clear: Tears of Guthix, Kourend's three
     * (Wintertodt and the Woodcutting and Farming guilds), Miscellania, Dondakan's Rock and the
     * Fortis Colosseum.
     */
    private fun ProtectedAccess.unlocked(): Int =
        UNLOCK_BITS.entries.fold(0) { mask, (bit, index) ->
            if (isUnlocked(destination(index))) mask or (1 shl bit) else mask
        }

    private fun ProtectedAccess.isUnlocked(row: TeleportJewelleryDestinationsRow): Boolean {
        val quest = row.quest
        if (quest != null && !QuestRequirements.hasCompleted(player, quest)) {
            return false
        }
        val varbit = row.unlockVarbit?.let { ServerCacheManager.getVarbit(it) }
        return varbit == null || player.vars[varbit] != 0
    }

    /** As jewellery does, the Farming Guild sends players with the level to its inner gate. */
    private fun ProtectedAccess.landing(row: TeleportJewelleryDestinationsRow): CoordGrid {
        val stat = row.boostStat ?: return row.coords
        val level = row.boostLevel ?: return row.coords
        val boosted = row.boostCoords ?: return row.coords
        val statName = RSCM.getReverseMapping(RSCMType.STAT, stat.id)
        return if (statBase(statName) >= level) boosted else row.coords
    }

    private fun destination(index: Int): TeleportJewelleryDestinationsRow =
        TeleportJewelleryDestinationsRow.getRow(JewelleryBoxes.DESTINATIONS[index].row)

    private companion object {
        const val INTERFACE = "interface.poh_jewellery_box"
        const val INIT_SCRIPT = "clientscript.[clientscript,poh_jewellery_box_init]"

        /** The box's buttons, numbered by destination from 0, which resume the menu when picked. */
        const val BUTTONS = "component.poh_jewellery_box:universe"
        const val LOCKED_DESTINATION = "You have not yet unlocked that destination."
        val TITLES = listOf("Basic Jewellery Box", "Fancy Jewellery Box", "Ornate Jewellery Box")

        /** The interface's unlock bits, by the destination that decides each. */
        val UNLOCK_BITS = mapOf(0 to 7, 1 to 8, 2 to 19, 3 to 22, 4 to 3)
    }
}

private var Player.lastBoxDestination by intVarBit("varbit.poh_jewellerybox_multi")
