package org.rsmod.content.skills.construction

import jakarta.inject.Inject
import org.rsmod.api.player.protect.ProtectedAccess
import org.rsmod.api.script.onEvent
import org.rsmod.api.script.onIfOverlayButton
import org.rsmod.api.script.onOpLoc1
import org.rsmod.api.script.onOpLoc2
import org.rsmod.api.script.onOpLoc3
import org.rsmod.api.script.onOpLoc4
import org.rsmod.api.script.onPlayerLogout
import org.rsmod.api.script.onPlayerSoftTimer
import org.rsmod.game.entity.Player
import org.rsmod.game.entity.player.SessionStateEvent
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

/**
 * The house portals in each town, the exit portal inside a house, and the house options panel's
 * build mode and leave buttons.
 */
class HousePortalScript @Inject constructor(private val houses: Houses) : PluginScript() {
    override fun ScriptContext.startup() {
        for (location in HouseLocation.entries) {
            onOpLoc1(location.portal) { enterMenu(location) }
            onOpLoc2(location.portal) { enterOwnHouse(location, buildMode = false) }
            onOpLoc3(location.portal) { enterOwnHouse(location, buildMode = true) }
            onOpLoc4(location.portal) { friendsHouse() }
        }
        onOpLoc1(Houses.EXIT_PORTAL) { leave() }
        onOpLoc2(Houses.EXIT_PORTAL) { toggleLock() }
        onIfOverlayButton(BUILD_MODE_ON) { setBuildMode(true) }
        onIfOverlayButton(BUILD_MODE_OFF) { setBuildMode(false) }
        onIfOverlayButton(LEAVE_HOUSE) { leaveFromOptions() }
        onPlayerSoftTimer(Houses.PRESENCE_TIMER) { checkPresence(player) }
        onEvent<SessionStateEvent.PrepareLogin> { returnOutside(player) }
        onPlayerLogout { houses.logout(player) }
    }

    private suspend fun ProtectedAccess.enterMenu(location: HouseLocation) {
        val choice =
            choice4(
                "Go to your house.",
                1,
                "Go to your house (building mode).",
                2,
                "Go to a friend's house.",
                3,
                "Never mind.",
                4,
            )
        when (choice) {
            1 -> enterOwnHouse(location, buildMode = false)
            2 -> enterOwnHouse(location, buildMode = true)
            3 -> friendsHouse()
        }
    }

    private fun ProtectedAccess.enterOwnHouse(location: HouseLocation, buildMode: Boolean) {
        val owned = HouseLocation.of(player.houseLocation)
        if (owned == null) {
            // UNVERIFIED: wording of the no-house message.
            mes("You don't have a house. You can buy one from an estate agent.")
            return
        }
        if (owned != location) {
            mes("Your house is in ${owned.displayName}.")
            return
        }
        if (!houses.enter(player, buildMode)) {
            mes("Nothing interesting happens.")
        }
    }

    private fun ProtectedAccess.friendsHouse() {
        // Visiting other players' houses comes in a later stage.
        mes("Visiting a friend's house isn't available yet.")
    }

    private fun ProtectedAccess.leave() {
        if (houses.house(player) == null) {
            return
        }
        player.clearSoftTimer(Houses.PRESENCE_TIMER)
        houses.leave(player)
    }

    private fun ProtectedAccess.leaveFromOptions() {
        if (!houses.isInside(player)) {
            mes("You're not in a house.")
            return
        }
        leave()
    }

    private suspend fun ProtectedAccess.toggleLock() {
        if (houses.house(player) == null) {
            mesbox("You can only lock your own house.")
            return
        }
        val locked = player.houseLocked == 0
        player.houseLocked = if (locked) 1 else 0
        if (locked) {
            mesbox("Your house is now locked to all visitors.")
        } else {
            mesbox("Visitors can now enter your house.")
        }
    }

    private fun ProtectedAccess.setBuildMode(buildMode: Boolean) {
        if (!houses.isInside(player)) {
            // Outside the house the buttons only pick how the next visit starts.
            return
        }
        if (!houses.setBuildMode(player, buildMode)) {
            mes("Nothing interesting happens.")
        }
    }

    /** Lets the house go once its owner has left it by any other way, such as a teleport. */
    private fun checkPresence(player: Player) {
        if (houses.house(player) == null) {
            player.clearSoftTimer(Houses.PRESENCE_TIMER)
            return
        }
        if (!houses.isInside(player)) {
            player.clearSoftTimer(Houses.PRESENCE_TIMER)
            houses.exit(player)
        }
    }

    private fun returnOutside(player: Player) {
        player.coords = houses.loginExit(player) ?: return
    }

    private companion object {
        const val BUILD_MODE_ON = "component.poh_options:build_mode_on"
        const val BUILD_MODE_OFF = "component.poh_options:build_mode_off"
        const val LEAVE_HOUSE = "component.poh_options:leave_house"
    }
}
