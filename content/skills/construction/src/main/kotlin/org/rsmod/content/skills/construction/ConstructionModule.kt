package org.rsmod.content.skills.construction

import org.rsmod.api.death.PlayerDeathHook
import org.rsmod.api.death.PlayerRespawnHook
import org.rsmod.api.npc.hit.NpcHitpointsFloorHook
import org.rsmod.api.player.hook.HouseAltarHook
import org.rsmod.api.player.hook.HouseTeleportHook
import org.rsmod.api.stats.xpmod.XpMod
import org.rsmod.plugin.module.PluginModule

class ConstructionModule : PluginModule() {
    override fun bind() {
        addSetBinding<HouseTeleportHook>(HouseTeleports::class.java)
        addSetBinding<HouseAltarHook>(HouseAltars::class.java)
        addSetBinding<PlayerDeathHook>(HouseSafeDeath::class.java)
        addSetBinding<PlayerRespawnHook>(HouseRespawn::class.java)
        addSetBinding<NpcHitpointsFloorHook>(CombatDummyFloor::class.java)
        addSetBinding<XpMod>(CarpenterOutfitXpModifiers::class.java)
    }
}
