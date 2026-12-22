package org.rsmod.content.skills.construction

import jakarta.inject.Inject
import org.rsmod.api.player.protect.ProtectedAccess
import org.rsmod.api.player.ui.ifSetText
import org.rsmod.api.script.onIfOpen
import org.rsmod.api.script.onIfOverlayButton
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

/**
 * The house options panel's teleport, default building mode, doors and expel buttons. The client
 * flips the varbits itself when a button is pressed, so the server sets them to match.
 */
class HouseOptionsScript @Inject constructor(private val houses: Houses) : PluginScript() {
    override fun ScriptContext.startup() {
        onIfOpen(OPTIONS) {
            val owned = HouseLocation.of(player.houseLocation) != null
            val rooms = if (owned) HouseStorage.load(player).rooms.size else 0
            player.ifSetText(ROOM_COUNT, roomCount(rooms))
        }
        onIfOverlayButton("component.poh_options:tele_on") { player.houseTeleportOutside = 0 }
        onIfOverlayButton("component.poh_options:tele_off") { player.houseTeleportOutside = 1 }
        onIfOverlayButton("component.poh_options:default_build_mode_on") {
            player.houseTeleportBuildMode = 1
        }
        onIfOverlayButton("component.poh_options:default_build_mode_off") {
            player.houseTeleportBuildMode = 0
        }
        for ((option, buttons) in DOOR_BUTTONS) {
            for (button in buttons) {
                onIfOverlayButton(button) { setDoors(option) }
            }
        }
        onIfOverlayButton("component.poh_options:expel_guests") { expelGuests() }
    }

    private fun ProtectedAccess.setDoors(option: Int) {
        if (player.houseDoors == option) {
            return
        }
        player.houseDoors = option
        // Doors only change when the house is next built, so build it again if the owner is in it.
        houses.redecorated(player)
    }

    private fun ProtectedAccess.expelGuests() {
        if (!houses.isInside(player)) {
            mes("You're not in your house.")
            return
        }
        // Visiting other players' houses isn't supported yet, so a house never has guests.
        // UNVERIFIED: wording.
        mes("There's no one in your house to expel.")
    }

    companion object {
        const val OPTIONS = "interface.poh_options"
        const val ROOM_COUNT = "component.poh_options:roomcount"

        // UNVERIFIED: wording of the room count line.
        fun roomCount(rooms: Int): String = "Number of rooms: $rooms"

        private val DOOR_BUTTONS =
            mapOf(
                0 to listOf("component.poh_options:doors_closed", "component.poh_options:icon_doors_closed"),
                1 to listOf("component.poh_options:doors_open", "component.poh_options:icon_doors_open"),
                2 to listOf("component.poh_options:doors_none", "component.poh_options:icon_doors_none"),
            )
    }
}
