package org.rsmod.content.skills.prayer

import org.rsmod.api.death.NpcDeathDropHook
import org.rsmod.api.death.NpcDeathKillHook
import org.rsmod.api.player.hook.HouseAltarHook
import org.rsmod.content.skills.prayer.items.EctoplasmatorNpcKillHook
import org.rsmod.content.skills.prayer.items.ashsanctifier.AshSanctifierNpcDropHook
import org.rsmod.content.skills.prayer.items.bonecrusher.BonecrusherNpcDropHook
import org.rsmod.plugin.module.PluginModule

public class PrayerModule : PluginModule() {
    override fun bind() {
        // Construction adds the hook that knows the house altars and their burners.
        newSetBinding<HouseAltarHook>()
        addSetBinding<NpcDeathDropHook>(BonecrusherNpcDropHook::class.java)
        addSetBinding<NpcDeathDropHook>(AshSanctifierNpcDropHook::class.java)
        addSetBinding<NpcDeathKillHook>(EctoplasmatorNpcKillHook::class.java)
    }
}
