package org.rsmod.api.player.hook

import org.rsmod.game.entity.Player
import org.rsmod.map.CoordGrid

/**
 * Lets house teleports (the spell, tablets and the Construction cape) reach a player-owned house
 * without the teleport content depending on Construction.
 */
public interface HouseTeleportHook {
    /** Where a player lands outside their house portal, or null when they don't own a house. */
    public fun outside(player: Player): CoordGrid?

    /** Builds [player]'s house and moves them inside it. False when it could not be built. */
    public fun inside(player: Player): Boolean

    /** True when the house options panel says teleports should land outside the house. */
    public fun teleportsOutside(player: Player): Boolean
}
