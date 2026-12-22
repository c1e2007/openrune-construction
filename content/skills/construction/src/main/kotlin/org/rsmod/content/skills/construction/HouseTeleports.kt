package org.rsmod.content.skills.construction

import jakarta.inject.Inject
import org.rsmod.api.player.hook.HouseTeleportHook
import org.rsmod.api.player.vars.intVarBit
import org.rsmod.game.entity.Player
import org.rsmod.map.CoordGrid

/** House options: 1 sends house teleports to the portal outside, 0 into the house. */
internal var Player.houseTeleportOutside by intVarBit("varbit.poh_tele_toggle")

/** House options: 1 lands house teleports into the house in building mode. */
internal var Player.houseTeleportBuildMode by intVarBit("varbit.poh_teleport_building_mode")

/** Gives the house teleport spell, tablets and the Construction cape their way into a house. */
class HouseTeleports @Inject constructor(private val houses: Houses) : HouseTeleportHook {
    override fun outside(player: Player): CoordGrid? = HouseLocation.of(player.houseLocation)?.exit

    override fun inside(player: Player): Boolean {
        if (HouseLocation.of(player.houseLocation) == null) {
            return false
        }
        return houses.enter(player, buildMode = player.houseTeleportBuildMode == 1)
    }

    override fun teleportsOutside(player: Player): Boolean = player.houseTeleportOutside == 1
}
