package org.rsmod.content.skills.construction

import dev.openrune.rscm.RSCM.asRSCM
import dev.openrune.rscm.RSCMType
import jakarta.inject.Inject
import org.rsmod.api.invtx.invTransaction
import org.rsmod.api.invtx.select
import org.rsmod.api.player.protect.ProtectedAccess
import org.rsmod.api.player.vars.VarPlayerIntMapSetter
import org.rsmod.api.script.onOpLoc1
import org.rsmod.api.script.onOpLoc2
import org.rsmod.api.script.onOpLoc3
import org.rsmod.content.quest.manager.QuestRequirements
import org.rsmod.game.loc.BoundLocInfo
import org.rsmod.map.CoordGrid
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

/**
 * The portal chamber: its centrepiece directs the room's portals for runes and Magic experience,
 * and directed portals take players to their destination.
 */
class PortalChamberScript @Inject constructor(private val houses: Houses) : PluginScript() {
    override fun ScriptContext.startup() {
        for (focus in FOCI) {
            onOpLoc1(focus) { directPortal(it.loc) }
        }
        for (frame in 0 until FRAMES) {
            for (destination in PortalChamber.DESTINATIONS) {
                val alternate = destination.alternate
                if (alternate == null) {
                    onOpLoc1(PortalChamber.portal(frame, destination)) { enter(destination.coords) }
                    continue
                }
                val (first, second) = PortalChamber.looks(frame, alternate)
                onOpLoc1(first) { enter(destination.coords) }
                onOpLoc2(first) { enter(alternate.coords) }
                onOpLoc1(second) { enter(alternate.coords) }
                onOpLoc2(second) { enter(destination.coords) }
                onOpLoc3(first) { toggle(alternate) }
                onOpLoc3(second) { toggle(alternate) }
            }
        }
    }

    private suspend fun ProtectedAccess.enter(coords: CoordGrid) {
        arriveDelay()
        telejump(coords)
    }

    private fun ProtectedAccess.toggle(alternate: PortalChamber.Alternate) {
        val value = if (player.vars[alternate.varbit] == 0) 1 else 0
        VarPlayerIntMapSetter.set(player, alternate.varbit, value)
    }

    private suspend fun ProtectedAccess.directPortal(focus: BoundLocInfo) {
        if (!houses.isInside(player)) {
            return
        }
        arriveDelay()
        val focusSpot = houses.spotAt(player, focus.coords, focus.layer) ?: return
        val layout = houses.house(player)?.layout ?: return
        val room = layout.room(focusSpot.position) ?: return
        val frames =
            PortalChamber.PORTAL_SLOTS.filter {
                layout.furniture.containsKey(FurnitureSpot(room.position, it))
            }
        if (frames.isEmpty()) {
            // UNVERIFIED: wording.
            mes("You need to build a portal frame before you can direct a portal.")
            return
        }
        val slot = choosePortal(frames)
        val index = chooseDestination()
        val destination = PortalChamber.DESTINATIONS[index]
        val quest = destination.quest
        if (quest != null && !QuestRequirements.hasCompleted(player, quest.first)) {
            // UNVERIFIED: wording.
            mes("You need to complete ${quest.second} to direct a portal there.")
            return
        }
        if (stat(MAGIC) < destination.level) {
            // UNVERIFIED: wording.
            mes("You need a Magic level of ${destination.level} to direct a portal there.")
            return
        }
        val spot = FurnitureSpot(room.position, slot)
        val current = houses.house(player)?.layout ?: return
        if (!current.furniture.containsKey(spot)) {
            return
        }
        if (PortalChamber.destination(current, room, slot) == destination) {
            // UNVERIFIED: wording.
            mes("That portal is already directed to ${destination.name}.")
            return
        }
        if (destination.runes.any { (rune, count) -> inv.count(rune) < count } || !take(destination)) {
            // UNVERIFIED: wording.
            mes("You don't have the runes to direct a portal to ${destination.name}.")
            return
        }
        houses.directPortal(player, spot, index)
        statAdvance(MAGIC, destination.xp)
        // UNVERIFIED: wording.
        mes("The portal is now directed to ${destination.name}.")
    }

    /** Portals are numbered 1 to 3, left of the door, opposite it, then right of it. */
    private suspend fun ProtectedAccess.choosePortal(frames: List<Int>): Int {
        val labels = frames.map { "Portal ${it - PortalChamber.PORTAL_SLOTS.first + 1}" }
        // UNVERIFIED: title.
        return frames[choose(labels, "Which portal would you like to direct?")]
    }

    private suspend fun ProtectedAccess.chooseDestination(offset: Int = 0): Int {
        val names = PortalChamber.DESTINATIONS.map { it.name }
        // UNVERIFIED: title.
        val title = "Where would you like to direct the portal?"
        if (names.size - offset <= MAX_CHOICES) {
            return offset + choose(names.drop(offset), title)
        }
        val page = names.subList(offset, offset + MAX_CHOICES - 1)
        val picked = choose(page + MORE, title)
        if (picked < page.size) {
            return offset + picked
        }
        return chooseDestination(offset + page.size)
    }

    private suspend fun ProtectedAccess.choose(labels: List<String>, title: String): Int =
        when (labels.size) {
            1 -> 0
            2 -> choice2(labels[0], 0, labels[1], 1, title)
            3 -> choice3(labels[0], 0, labels[1], 1, labels[2], 2, title)
            4 -> choice4(labels[0], 0, labels[1], 1, labels[2], 2, labels[3], 3, title)
            else -> choice5(labels[0], 0, labels[1], 1, labels[2], 2, labels[3], 3, labels[4], 4, title)
        }

    private fun ProtectedAccess.take(destination: PortalChamber.Destination): Boolean =
        player
            .invTransaction(inv) {
                val from = select(inv)
                for ((rune, count) in destination.runes) {
                    delete {
                        this.from = from
                        this.obj = rune.asRSCM(RSCMType.OBJ)
                        this.strictCount = count
                    }
                }
            }
            .success

    private companion object {
        const val MAGIC = "stat.magic"
        const val FRAMES = 3
        const val MORE = "More..."
        const val MAX_CHOICES = 5
        val FOCI =
            listOf(
                "loc.poh_teleport_centrepiece",
                "loc.poh_teleport_centrepiece_grand",
                "loc.poh_scrying_pool",
            )
    }
}
