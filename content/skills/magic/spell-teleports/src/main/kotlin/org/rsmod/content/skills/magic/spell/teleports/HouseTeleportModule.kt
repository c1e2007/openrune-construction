package org.rsmod.content.skills.magic.spell.teleports

import org.rsmod.api.player.hook.HouseTeleportHook
import org.rsmod.plugin.module.PluginModule

/** Construction adds the hook that knows where each player's house is. */
class HouseTeleportModule : PluginModule() {
    override fun bind() {
        newSetBinding<HouseTeleportHook>()
    }
}
