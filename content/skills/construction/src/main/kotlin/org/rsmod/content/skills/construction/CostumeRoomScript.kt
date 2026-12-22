package org.rsmod.content.skills.construction

import dev.openrune.ServerCacheManager
import dev.openrune.definition.type.widget.IfEvent
import dev.openrune.types.aconverted.interf.IfButtonOp
import jakarta.inject.Inject
import org.rsmod.api.player.output.ClientScripts.interfaceInvInit
import org.rsmod.api.player.protect.ProtectedAccess
import org.rsmod.api.player.startInvTransmit
import org.rsmod.api.player.stopInvTransmit
import org.rsmod.api.player.ui.IfModalButton
import org.rsmod.api.player.vars.VarPlayerIntMapSetter
import org.rsmod.api.player.vars.intVarBit
import org.rsmod.api.repo.loc.LocRepository
import org.rsmod.api.script.onIfClose
import org.rsmod.api.script.onIfModalButton
import org.rsmod.api.script.onOpLoc1
import org.rsmod.api.script.onOpLoc2
import org.rsmod.game.entity.Player
import org.rsmod.game.inv.Inventory
import org.rsmod.game.loc.BoundLocInfo
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

/** Everything stored in the owner's costume room. */
internal val Player.costumes: Inventory
    get() = invMap.getOrPut(Costumes.INV)

/**
 * The costume room's storage furniture, which opens the costume interface:
 * - Take takes one of an item and Set one of each item in a set.
 * - Deposit inventory, or clicking an item in the inventory, puts away everything the piece holds.
 * - In deposit mode, clicking an item or set puts away the ones in the inventory instead.
 * - Each tier of a piece holds more sets, and the treasure chest's tiers hold more Treasure
 *   Trails tiers, picked with its Tiers button.
 * https://oldschool.runescape.wiki/w/Costume_room
 */
class CostumeRoomScript @Inject constructor(private val houses: Houses, private val locRepo: LocRepository) :
    PluginScript() {
    private class Open(val store: Costumes.Store, val tier: Int, var enum: Int)

    private val open = mutableMapOf<Player, Open>()

    private var ProtectedAccess.depositMode: Int by intVarBit("varbit.poh_costumes_mode")

    override fun ScriptContext.startup() {
        for (store in Costumes.Store.entries) {
            for (tier in store.woods.indices) {
                val closed = store.closed(tier)
                if (store.opens) {
                    val opened = store.open(tier)
                    onOpLoc1(closed) { openLid(it.loc, opened) }
                    onOpLoc1(opened) { search(store, tier) }
                    onOpLoc2(opened) { closeLid(it.loc, closed) }
                } else {
                    onOpLoc1(closed) { search(store, tier) }
                }
            }
        }
        onIfModalButton(ITEMS) { clickItem(it) }
        onIfModalButton(SIDE_ITEMS) { clickHeld(it) }
        onIfModalButton(DEPOSIT_ALL) { depositAll() }
        onIfModalButton(MODE) { depositMode = 1 - depositMode }
        onIfModalButton(TIER) { pickTier(it) }
        onIfClose(MAIN) {
            open.remove(player)
            player.stopInvTransmit(player.costumes)
        }
    }

    private suspend fun ProtectedAccess.openLid(loc: BoundLocInfo, opened: String) {
        arriveDelay()
        anim(OPEN_SEQ)
        locRepo.change(loc, opened, Int.MAX_VALUE)
    }

    private suspend fun ProtectedAccess.closeLid(loc: BoundLocInfo, closed: String) {
        arriveDelay()
        anim(OPEN_SEQ)
        locRepo.change(loc, closed, Int.MAX_VALUE)
    }

    private suspend fun ProtectedAccess.search(store: Costumes.Store, tier: Int) {
        arriveDelay()
        if (!houses.isInside(player)) {
            return
        }
        val enum = store.enums.first()
        open[player] = Open(store, tier, enum)
        player.startInvTransmit(player.costumes)
        ifOpenMainSidePair(MAIN, SIDE)
        showTiers(store, tier)
        draw(enum, reset = true)
        interfaceInvInit(inv, SIDE_ITEMS, objRowCount = 4, objColCount = 7, op1 = "Deposit")
        ifSetEvents(SIDE_ITEMS, 0 until inv.size, IfEvent.Op1, IfEvent.Op10)
        ifSetEvents(DEPOSIT_ALL, 0..0, IfEvent.Op1)
        ifSetEvents(MODE, 0..0, IfEvent.Op1)
        ifSetEvents(TIER, 0..0, IfEvent.Op1, IfEvent.Op2, IfEvent.Op3, IfEvent.Op4, IfEvent.Op5, IfEvent.Op6, IfEvent.Op7)
    }

    /** Tells the interface how many Treasure Trails tiers the chest has, or none for the others. */
    private fun ProtectedAccess.showTiers(store: Costumes.Store, tier: Int) {
        val tiers = if (store == Costumes.Store.TreasureChest) store.enumsFor(tier).size - 1 else -1
        VarPlayerIntMapSetter.set(player, "varp.if2", tiers)
    }

    private fun ProtectedAccess.draw(enum: Int, reset: Boolean) {
        // The owner may take and deposit; the set count fills the frame's title.
        runClientScript(INIT_SCRIPT, enum, 1, if (reset) 1 else 0)
        val sets = Costumes.sets(enum).size
        ifSetEvents(ITEMS, 0 until sets * Costumes.SET_COMPONENTS, IfEvent.Op1, IfEvent.Op10)
    }

    private fun ProtectedAccess.pickTier(button: IfModalButton) {
        val current = open[player] ?: return
        // Op1 is the button's title; the tiers follow it.
        val index = button.op.ordinal - IfButtonOp.Op2.ordinal
        val enum = current.store.enumsFor(current.tier).getOrNull(index) ?: return
        current.enum = enum
        draw(enum, reset = true)
    }

    private fun ProtectedAccess.clickItem(button: IfModalButton) {
        val current = open[player] ?: return
        val counts = Costumes.counts(player.costumes)
        val (set, obj) = Costumes.clicked(current.enum, button.comsub, counts) ?: return
        if (button.op == IfButtonOp.Op10) {
            ServerCacheManager.getItem(obj ?: set)?.let { mes(it.examine) }
            return
        }
        if (button.op != IfButtonOp.Op1) {
            return
        }
        val objs = if (obj != null) listOf(obj) else Costumes.objs(set)
        if (depositMode == 1) {
            // UNVERIFIED: what deposit mode does; here clicking puts the clicked items away.
            deposit(current, objs.toSet())
            return
        }
        val take =
            if (obj != null) listOf(obj)
            else Costumes.drawn(set, counts).filterNotNull().filter { (counts[it] ?: 0) > 0 }
        withdraw(take, counts)
    }

    private fun ProtectedAccess.withdraw(objs: List<Int>, counts: Map<Int, Int>) {
        for (obj in objs) {
            if ((counts[obj] ?: 0) <= 0) {
                continue
            }
            val name = ServerCacheManager.getItem(obj)?.internalName ?: continue
            if (inv.freeSpace() == 0 && invTotal(inv, name) == 0) {
                mes("You don't have enough inventory space.")
                return
            }
            if (invDel(player.costumes, name, 1).failure) {
                continue
            }
            if (invAdd(inv, name, 1).failure) {
                invAdd(player.costumes, name, 1)
                mes("You don't have enough inventory space.")
                return
            }
        }
    }

    private fun ProtectedAccess.clickHeld(button: IfModalButton) {
        val current = open[player] ?: return
        val obj = inv.getOrNull(button.comsub) ?: return
        if (button.op == IfButtonOp.Op10) {
            objExamine(inv, button.comsub)
            return
        }
        if (Costumes.setOf(current.store, obj.id) == null) {
            // UNVERIFIED: wording.
            mes("You can't store that in here.")
            return
        }
        deposit(current, setOf(obj.id))
    }

    private fun ProtectedAccess.depositAll() {
        val current = open[player] ?: return
        val held = inv.indices.mapNotNull { inv[it]?.id }.toSet()
        if (deposit(current, held) == 0) {
            // UNVERIFIED: wording.
            mes("You have nothing to store in here.")
        }
    }

    /** Puts away every held object of [objs] that this piece can store. How many it put away. */
    private fun ProtectedAccess.deposit(current: Open, objs: Set<Int>): Int {
        val store = current.store
        val enums = store.enumsFor(current.tier)
        var moved = 0
        for (slot in inv.indices) {
            val obj = inv[slot] ?: continue
            if (obj.id !in objs) {
                continue
            }
            val (set, enum) = Costumes.setOf(store, obj.id) ?: continue
            if (enum !in enums) {
                // UNVERIFIED: wording.
                mes("Your treasure chest needs upgrading to store that.")
                continue
            }
            val counts = Costumes.counts(player.costumes)
            if (!roomFor(store, current.tier, set, enums, counts)) {
                continue
            }
            val name = ServerCacheManager.getItem(obj.id)?.internalName ?: continue
            if (invDel(inv, name, obj.count, slot = slot).failure) {
                continue
            }
            if (invAdd(player.costumes, name, obj.count).failure) {
                invAdd(inv, name, obj.count)
                continue
            }
            moved += obj.count
        }
        return moved
    }

    /** Whether [set] fits: it's already stored, or this tier holds another set of its kind. */
    private fun ProtectedAccess.roomFor(
        store: Costumes.Store,
        tier: Int,
        set: Int,
        enums: List<Int>,
        counts: Map<Int, Int>,
    ): Boolean {
        val stored = Costumes.storedSets(enums, counts)
        if (set in stored) {
            return true
        }
        val limit = store.setLimit(tier)
        if (store == Costumes.Store.CapeRack) {
            if (!Costumes.isAccomplishment(set) || stored.count(Costumes::isAccomplishment) < limit) {
                return true
            }
            // UNVERIFIED: wording.
            mes("Your cape rack can't hold any more Capes of Accomplishment.")
            return false
        }
        if (stored.size < limit) {
            return true
        }
        // UNVERIFIED: wording.
        mes("This ${store.name.label()} can't hold any more sets.")
        return false
    }

    private fun String.label(): String =
        replace(Regex("([a-z])([A-Z])"), "$1 $2").lowercase()

    internal companion object {
        const val MAIN = "interface.poh_costumes"
        const val SIDE = "interface.poh_costumes_side"
        const val ITEMS = "component.poh_costumes:items"
        const val SIDE_ITEMS = "component.poh_costumes_side:items"
        const val DEPOSIT_ALL = "component.poh_costumes:depositall"
        const val MODE = "component.poh_costumes:mode"
        const val TIER = "component.poh_costumes:tier"

        /** poh_costumes_init(enum, can take, reset scroll). */
        private const val INIT_SCRIPT = 3532

        private const val OPEN_SEQ = "seq.human_openchest"
    }
}

private fun Inventory.getOrNull(slot: Int) = if (slot in indices) this[slot] else null
