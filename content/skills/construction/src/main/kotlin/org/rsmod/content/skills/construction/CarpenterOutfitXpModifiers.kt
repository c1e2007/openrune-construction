package org.rsmod.content.skills.construction

import org.rsmod.api.player.feet
import org.rsmod.api.player.hat
import org.rsmod.api.player.legs
import org.rsmod.api.player.torso
import org.rsmod.api.stats.xpmod.StatXpMod
import org.rsmod.game.entity.Player
import org.rsmod.game.inv.isType

/**
 * The carpenter's outfit from Mahogany Homes adds 0.4%, 0.8%, 0.6% and 0.2% Construction
 * experience for its helmet, shirt, trousers and boots, and 2.5% for the whole set.
 * https://oldschool.runescape.wiki/w/Carpenter%27s_outfit
 */
class CarpenterOutfitXpModifiers : StatXpMod("stat.construction") {
    override fun Player.modifier(): Double {
        val hat = hat.isType("obj.construction_hat")
        val top = torso.isType("obj.construction_shirt")
        val legs = legs.isType("obj.construction_trousers")
        val boots = feet.isType("obj.construction_boots")

        var bonus = 0.0
        if (hat) bonus += 0.004
        if (top) bonus += 0.008
        if (legs) bonus += 0.006
        if (boots) bonus += 0.002
        if (hat && top && legs && boots) {
            bonus += 0.005
        }
        return bonus
    }
}
