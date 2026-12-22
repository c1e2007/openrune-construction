package org.rsmod.content.skills.construction

import jakarta.inject.Inject
import org.rsmod.api.player.protect.ProtectedAccess
import org.rsmod.api.repo.loc.LocRepository
import org.rsmod.api.script.onOpLoc1
import org.rsmod.api.script.onOpLoc4
import org.rsmod.api.script.onOpNpc3
import org.rsmod.api.script.onOpNpc4
import org.rsmod.api.script.onOpNpc5
import org.rsmod.game.entity.Npc
import org.rsmod.game.loc.BoundLocInfo
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

/**
 * The combat room. Players climb over a ring's ropes, walk through a ranging pedestal's magic
 * barrier, stand on and get down from the balance beam, and attach, detach and swap the combat
 * dummy. Fighting in the ring needs another player, and visitors can't come in yet.
 * https://oldschool.runescape.wiki/w/Combat_room
 */
class CombatRoomScript
@Inject
constructor(
    private val houses: Houses,
    private val combatRoom: CombatRoom,
    private val locRepo: LocRepository,
) : PluginScript() {
    override fun ScriptContext.startup() {
        for (wall in RING_WALLS) {
            onOpLoc1(wall) { crossWall(it.loc) }
        }
        onOpLoc1("loc.poh_magic_circle_wall") { crossBarrier(it.loc) }
        onOpLoc1("loc.poh_magic_circle_off_wall") { crossBarrier(it.loc) }
        for (beam in BEAM) {
            onOpLoc1(beam) { standOn(it.loc) }
            onOpLoc4(beam) { getDown() }
        }
        for ((loc, npc) in CombatRoom.DUMMIES) {
            onOpLoc1(loc) { attach(it.loc, npc) }
        }
        for (look in CombatRoom.ORNATE) {
            onOpLoc4(look) { swap(it.loc) }
        }
        for (npc in CombatRoom.DUMMIES.values.distinct()) {
            onOpNpc3(npc) { detach(it.npc) }
            onOpNpc4(npc) { stillAttached() }
            onOpNpc5(npc) { stillAttached() }
        }
    }

    private suspend fun ProtectedAccess.crossWall(loc: BoundLocInfo) {
        arriveDelay()
        // UNVERIFIED: the animation for climbing a ring's ropes; none is named for it.
        delay(1)
        houses.moveTo(player, CombatRoom.otherSide(loc, player.coords))
    }

    private suspend fun ProtectedAccess.crossBarrier(loc: BoundLocInfo) {
        arriveDelay()
        delay(1)
        houses.moveTo(player, CombatRoom.otherSide(loc, player.coords))
    }

    private suspend fun ProtectedAccess.standOn(loc: BoundLocInfo) {
        arriveDelay()
        combatRoom.beamStarts[player] = player.coords
        anim("seq.balance_beam_getup")
        delay(1)
        houses.moveTo(player, loc.coords)
        anim("seq.balance_beam_ready")
    }

    private suspend fun ProtectedAccess.getDown() {
        val back = combatRoom.beamStarts.remove(player) ?: return
        anim("seq.balance_beam_jumpoff")
        delay(1)
        houses.moveTo(player, back)
    }

    private suspend fun ProtectedAccess.attach(loc: BoundLocInfo, npc: String) {
        arriveDelay()
        if (houses.inBuildMode(player)) {
            // UNVERIFIED: wording.
            mes("You can't attach the sandbag while in building mode.")
            return
        }
        if (combatRoom.attach(player, loc, npc)) {
            // UNVERIFIED: wording.
            mes("You attach the sandbag to the dummy.")
        }
    }

    private suspend fun ProtectedAccess.detach(npc: Npc) {
        val dummy = combatRoom.dummyOf(npc) ?: return
        if (dummy.owner != player) {
            return
        }
        combatRoom.detach(dummy)
        // UNVERIFIED: wording.
        mes("You detach the sandbag from the dummy.")
    }

    private fun ProtectedAccess.stillAttached() {
        // The sandbag must be detached before a dummy can be upgraded or removed.
        mes("You need to detach the sandbag first.")
    }

    private suspend fun ProtectedAccess.swap(loc: BoundLocInfo) {
        arriveDelay()
        val name = locName(loc.id).takeIf { it in CombatRoom.ORNATE } ?: return
        val other = CombatRoom.ORNATE.firstOrNull { it != name } ?: return
        locRepo.change(loc, other, Int.MAX_VALUE)
    }

    internal companion object {
        /** Every rope a ring is built with, which players climb over. */
        val RING_WALLS: List<String> =
            listOf(
                "loc.poh_boxing_ringwall_white",
                "loc.poh_boxing_ringwall_corner",
                "loc.poh_boxing_ringwall_red",
                "loc.poh_boxing_ringwall_blue",
                "loc.poh_fencing_ringwall",
                "loc.poh_combat_ringwall",
            )

        val BEAM: List<String> =
            listOf("loc.poh_balancebeam_endl", "loc.poh_balancebeam_middle", "loc.poh_balancebeam_endr")
    }
}
