package org.rsmod.content.skills.construction

import java.util.WeakHashMap
import org.rsmod.game.entity.Player

/** Admin `::unlcon` toggle. It waives construction coin/material requirements only. */
public object ConstructionCheat {
    private val enabled = WeakHashMap<Player, Boolean>()

    public fun isOn(player: Player): Boolean = synchronized(enabled) { enabled[player] == true }

    public fun toggle(player: Player): Boolean =
        synchronized(enabled) {
            val on = isOn(player)
            if (on) enabled.remove(player) else enabled[player] = true
            !on
        }
}
