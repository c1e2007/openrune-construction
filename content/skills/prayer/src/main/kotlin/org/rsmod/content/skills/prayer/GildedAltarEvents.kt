package org.rsmod.content.skills.prayer

import jakarta.inject.Inject
import org.rsmod.api.player.events.interact.LocUEvents
import org.rsmod.api.player.events.prayer.PrayerSkillAction
import org.rsmod.api.player.events.skilling.SkillingActionCompleteEvent
import org.rsmod.api.player.events.skilling.SkillingActionContext
import org.rsmod.api.player.hook.HouseAltarHook
import org.rsmod.api.player.protect.ProtectedAccess
import org.rsmod.api.player.stat.skillCycles
import org.rsmod.api.repo.world.WorldRepository
import org.rsmod.api.script.onOpLocU
import org.rsmod.api.script.onPlayerQueueWithArgs
import org.rsmod.api.table.prayer.SkillPrayerRow
import org.rsmod.content.skills.prayer.items.ZealotRobes.shouldConsume
import org.rsmod.game.loc.BoundLocInfo
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

class GildedAltarEvents @Inject constructor(
    private val worldRepo: WorldRepository,
    private val houseAltars: Set<@JvmSuppressWildcards HouseAltarHook>,
) : PluginScript() {

    override fun ScriptContext.startup() {
        val bones = PrayerBuryEvents.bones.filterNot { it.ashes }

        bones.forEach { row ->
            registerAltar("loc.chaosaltar", row, chaos = true)
            HOUSE_ALTARS.forEach { altar ->
                registerAltar(altar, row, chaos = false)
            }
        }

        onPlayerQueueWithArgs("queue.prayer_altar_sacrifice") {
            processSacrificeTick(it.args)
        }
    }

    private fun ScriptContext.registerAltar(altar: String, row: SkillPrayerRow, chaos: Boolean) {
        onOpLocU(altar, row.item.internalName) {
            startSacrifice(it, row, chaos)
        }
    }

    private fun ProtectedAccess.startSacrifice(
        event: LocUEvents.Op,
        row: SkillPrayerRow,
        chaos: Boolean,
    ) {
        val task = SacrificeTask(row = row, slot = event.invSlot, altar = event.vis, chaos = chaos)

        if (!canSacrifice(task)) {
            return
        }

        stopAction()
        weakQueue("queue.prayer_altar_sacrifice", 1, task)
    }

    private fun ProtectedAccess.processSacrificeTick(task: SacrificeTask) {
        if (!canSacrifice(task)) {
            return
        }

        performSacrifice(task)

        weakQueue("queue.prayer_altar_sacrifice", player.skillCycles("stat.prayer", 4), task)
    }

    private fun ProtectedAccess.performSacrifice(task: SacrificeTask) {
        anim("seq.human_bone_sacrifice")

        spotanimMap(
            worldRepo,
            "spotanim.poh_bone_sacrifice",
            task.altar.coords,
        )

        val consume = shouldConsumeBone(task)
        if (consume && invDel(inv = inv, type = task.row.item.internalName).failure) {
            return
        }

        val xp = task.row.exp * multiplier(task)
        statAdvance("stat.prayer", xp)
        val offered = PrayerSkillAction.Offered(task.row.item.internalName, 1, xp)
        publish(SkillingActionCompleteEvent(player, SkillingActionContext.Prayer(offered)))

        if (!task.chaos) {
            // UNVERIFIED: exact punctuation and tick of the offering message (wiki description).
            mes("The gods are pleased with your offering.")
        }

        if (!consume) {
            mes("The Dark Lord spares your sacrifice, but rewards you for your efforts.")
        }
    }

    /**
     * The chaos altar gives three and a half times the burying experience. A house altar gives what
     * its tier and lit incense burners make it, which Construction works out.
     * https://oldschool.runescape.wiki/w/Chapel#Altar
     */
    private fun multiplier(task: SacrificeTask): Double {
        if (task.chaos) {
            return CHAOS_MULTIPLIER
        }
        return houseAltars.firstNotNullOfOrNull { it.multiplier(task.altar) } ?: CHAOS_MULTIPLIER
    }

    private fun ProtectedAccess.canSacrifice(task: SacrificeTask): Boolean {
        val bone = task.row.item.internalName

        return when {
            inv.count(bone) <= 0 -> false
            !isWithinDistance(task.altar, 1) -> false
            task.chaos && !inArea("area.chaos_temple", player.coords) -> false
            else -> true
        }
    }

    private fun ProtectedAccess.shouldConsumeBone(task: SacrificeTask): Boolean {
        val baseConsumeChance = if (task.chaos) 0.5 else 1.0
        return player.shouldConsume(baseConsumeChance)
    }

    private data class SacrificeTask(
        val row: SkillPrayerRow,
        val slot: Int,
        val altar: BoundLocInfo,
        val chaos: Boolean,
    )

    private companion object {
        const val CHAOS_MULTIPLIER = 3.5

        /** Every house altar: the seven tiers of each god's. */
        val HOUSE_ALTARS =
            listOf("saradomin", "zamorak", "guthix", "gnomechild").flatMap { god ->
                (1..7).map { tier -> "loc.poh_altar_${god}_$tier" }
            }
    }
}
