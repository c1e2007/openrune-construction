package org.rsmod.content.skills.construction

import dev.openrune.ServerCacheManager
import dev.openrune.definition.type.widget.IfEvent
import dev.openrune.types.aconverted.interf.IfButtonOp
import jakarta.inject.Inject
import org.rsmod.api.player.protect.ProtectedAccess
import org.rsmod.api.player.startInvTransmit
import org.rsmod.api.player.stopInvTransmit
import org.rsmod.api.player.ui.IfModalButton
import org.rsmod.api.player.vars.VarPlayerIntMapSetter
import org.rsmod.api.script.onIfClose
import org.rsmod.api.script.onIfModalButton
import org.rsmod.api.script.onOpLoc1
import org.rsmod.api.script.onOpLocU
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

/**
 * The menagerie's pet house and pet list.
 * - Using a pet on the pet house puts it in; View shows the pets in it, and Take takes one out.
 * - Each tier of pet house holds more pets, among them up to 12 extras such as cats and dogs.
 * - "Allow pets to roam" lets the stored pets out into the menagerie.
 * - The pet list shows every pet the house can hold, and which are in it.
 * https://oldschool.runescape.wiki/w/Menagerie
 */
class MenagerieScript @Inject constructor(private val houses: Houses, private val menagerie: Menagerie) :
    PluginScript() {
    override fun ScriptContext.startup() {
        for ((tier, house) in HOUSES.withIndex()) {
            onOpLoc1(house) { view() }
            onOpLocU(house) { store(tier, it.objType.id, it.invSlot) }
        }
        onOpLoc1(PET_LIST_LOC) { petList() }
        onIfModalButton(LIST) { take(it) }
        onIfModalButton(ROAMING) { toggleRoaming() }
        onIfClose(MAIN) { player.stopInvTransmit(player.menageriePets) }
    }

    private suspend fun ProtectedAccess.view() {
        arriveDelay()
        if (!houses.isInside(player)) {
            return
        }
        player.startInvTransmit(player.menageriePets)
        ifOpenMainModal(MAIN)
        ifSetEvents(LIST, 0 until LIST_SIZE, IfEvent.Op1, IfEvent.Op10)
    }

    private suspend fun ProtectedAccess.store(tier: Int, obj: Int, slot: Int) {
        arriveDelay()
        val held = inv[slot] ?: return
        if (held.id != obj) {
            return
        }
        val bit = Menagerie.uniqueBit(obj)
        if (bit == null && !Menagerie.isExtra(obj)) {
            // UNVERIFIED: wording.
            mes("Only pets can live in the pet house.")
            return
        }
        val stored = Menagerie.stored(player)
        if (bit != null && Menagerie.has(player, bit)) {
            // UNVERIFIED: wording.
            mes("You already have that pet in your pet house.")
            return
        }
        if (stored.size >= Menagerie.LIMITS[tier]) {
            // UNVERIFIED: wording.
            mes("Your pet house can't hold any more pets.")
            return
        }
        if (bit == null && stored.count(Menagerie::isExtra) >= Menagerie.MAX_EXTRAS) {
            // UNVERIFIED: wording.
            mes("Your pet house can't hold any more of those pets.")
            return
        }
        val name = ServerCacheManager.getItem(obj)?.internalName ?: return
        if (bit != null) {
            if (invDel(inv, name, 1, slot = slot).failure) {
                return
            }
            Menagerie.set(player, bit, true)
        } else {
            if (player.menageriePets.freeSpace() == 0 || invDel(inv, name, 1, slot = slot).failure) {
                return
            }
            invAdd(player.menageriePets, name, 1)
        }
        // UNVERIFIED: wording.
        mes("You put your pet in the pet house.")
        menagerie.refresh(player)
    }

    private fun ProtectedAccess.take(button: IfModalButton) {
        val sub = button.comsub
        val obj =
            if (sub < LIST_UNIQUES) {
                Menagerie.uniques[sub]?.takeIf { Menagerie.has(player, sub) }
            } else {
                val slot = sub - LIST_UNIQUES
                if (slot in player.menageriePets.indices) player.menageriePets[slot]?.id else null
            } ?: return
        if (button.op == IfButtonOp.Op10) {
            ServerCacheManager.getItem(obj)?.let { mes(it.examine) }
            return
        }
        if (button.op != IfButtonOp.Op1) {
            return
        }
        val name = ServerCacheManager.getItem(obj)?.internalName ?: return
        if (inv.freeSpace() == 0) {
            mes("You don't have enough inventory space.")
            return
        }
        if (sub < LIST_UNIQUES) {
            Menagerie.set(player, sub, false)
        } else if (invDel(player.menageriePets, name, 1, slot = sub - LIST_UNIQUES).failure) {
            return
        }
        invAdd(inv, name, 1)
        menagerie.refresh(player)
    }

    private fun ProtectedAccess.toggleRoaming() {
        val closed = player.vars[Menagerie.CLOSED]
        VarPlayerIntMapSetter.set(player, Menagerie.CLOSED, 1 - closed)
        menagerie.refresh(player)
    }

    private suspend fun ProtectedAccess.petList() {
        arriveDelay()
        ifOpenMainModal(PET_LIST)
        val lines =
            (0 until LIST_UNIQUES).joinToString("|") { bit ->
                val obj = Menagerie.uniques[bit] ?: return@joinToString ""
                val name = ServerCacheManager.getItem(obj)?.name ?: ""
                // UNVERIFIED: what each line says; here the pet and whether the house holds it.
                if (Menagerie.has(player, bit)) "$name<br>In your pet house" else name
            }
        runClientScript(PET_LIST_SCRIPT, lines)
    }

    internal companion object {
        const val MAIN = "interface.poh_menagerie"
        const val PET_LIST = "interface.poh_petlist"
        const val LIST = "component.poh_menagerie:list"
        const val ROAMING = "component.poh_menagerie:roaming"

        /** The list's components: one for each unique pet's bit, then the extras. */
        private const val LIST_UNIQUES = 72
        private const val LIST_SIZE = LIST_UNIQUES + Menagerie.MAX_EXTRAS

        /** poh_menagerie_petlist(lines), the lines split by "|". */
        private const val PET_LIST_SCRIPT = 647

        const val PET_LIST_LOC = "loc.poh_menagerie_petlist_1"
        val HOUSES = (1..6).map { "loc.poh_menagerie_pethouse_$it" }
    }
}
