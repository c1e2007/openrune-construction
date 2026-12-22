package org.rsmod.api.player.hook

import org.rsmod.game.loc.BoundLocInfo

/**
 * Lets the Prayer altar code ask Construction how much a player-owned house altar is worth, without
 * Prayer depending on Construction.
 */
public interface HouseAltarHook {
    /**
     * How many times its burying experience a bone offered on [altar] gives, counting the lit
     * incense burners in its chapel, or null when [altar] isn't a house altar.
     */
    public fun multiplier(altar: BoundLocInfo): Double?
}
