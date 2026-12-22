package org.rsmod.content.skills.construction

import jakarta.inject.Inject
import org.rsmod.api.death.PlayerDeathContext
import org.rsmod.api.death.PlayerDeathHandling
import org.rsmod.api.death.PlayerDeathHook
import org.rsmod.api.death.PlayerRespawnHook
import org.rsmod.api.death.UntradeableHandling
import org.rsmod.game.entity.Player
import org.rsmod.map.CoordGrid

/** Players who die in a house keep everything. https://oldschool.runescape.wiki/w/Throne_room#Lever */
class HouseSafeDeath @Inject constructor(private val houses: Houses) : PlayerDeathHook {
    override val priority: Int = 10

    override fun handleDeath(context: PlayerDeathContext): PlayerDeathHandling? {
        if (houses.house(context.player)?.contains(context.coords) != true) {
            return null
        }
        return PlayerDeathHandling(
            keepCount = Int.MAX_VALUE,
            dropReceiver = null,
            dropDuration = 0,
            revealDelay = 0,
            supplyPile = false,
            untradeableHandling = UntradeableHandling.KEEP,
        )
    }
}

/** UNVERIFIED: where a player who died in their house comes back; here, outside its portal. */
class HouseRespawn @Inject constructor(private val houses: Houses) : PlayerRespawnHook {
    override fun respawnCoords(player: Player): CoordGrid? {
        if (!houses.isInside(player)) {
            return null
        }
        return HouseLocation.of(player.houseLocation)?.exit
    }
}
