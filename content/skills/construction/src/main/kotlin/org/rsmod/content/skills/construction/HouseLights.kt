package org.rsmod.content.skills.construction

import dev.openrune.rscm.RSCM
import dev.openrune.rscm.RSCMType
import jakarta.inject.Inject
import kotlin.random.Random
import org.rsmod.api.player.protect.ProtectedAccess
import org.rsmod.api.player.stat.firemakingLvl
import org.rsmod.api.repo.loc.LocRepository
import org.rsmod.api.script.onOpLoc1
import org.rsmod.api.script.onOpLocU
import org.rsmod.game.loc.BoundLocInfo
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

/** The name a loc id goes by, such as `loc.poh_torch_5`, or an empty string when it has none. */
internal fun locName(id: Int): String =
    runCatching { RSCM.getReverseMapping(RSCMType.LOC, id) }.getOrDefault("")

/**
 * Lighting the house's fires and lamps. Fireplaces take logs and stay lit; the chapel's torches and
 * candlesticks take a clean marrentill each and stay lit; incense burners take a marrentill too and
 * burn for 200 ticks plus the Firemaking level and a random part of it, adding to the altar's
 * Prayer experience while they do. https://oldschool.runescape.wiki/w/Incense_burner_(Oak)
 */
class HouseLights @Inject constructor(private val locRepo: LocRepository) : PluginScript() {
    override fun ScriptContext.startup() {
        for (light in LIGHTS) {
            onOpLoc1(light.unlit) { light(it.loc, light) }
            onOpLocU(light.unlit, TINDERBOX) { light(it.loc, light) }
            if (light.fuel != TINDERBOX) {
                onOpLocU(light.unlit, light.fuel) { light(it.loc, light) }
            }
            if (light.timed) {
                // A lit burner offers Re-light, which starts its time again.
                onOpLoc1(light.lit) { light(it.loc, light) }
            }
        }
    }

    private suspend fun ProtectedAccess.light(loc: BoundLocInfo, light: Light) {
        arriveDelay()
        if (player.firemakingLvl < light.level) {
            // UNVERIFIED: wording.
            mes("You need a Firemaking level of ${light.level} to light this.")
            return
        }
        if (inv.count(TINDERBOX) == 0) {
            // UNVERIFIED: wording.
            mes("You need a tinderbox to light this.")
            return
        }
        if (inv.count(light.fuel) == 0) {
            mes(light.noFuel)
            return
        }
        if (invDel(inv, light.fuel).failure) {
            return
        }
        faceSquare(loc.coords)
        anim("seq.human_createfire")
        if (light.xp > 0) {
            statAdvance("stat.firemaking", light.xp)
        }
        if (!light.timed) {
            locRepo.change(loc, light.lit, Int.MAX_VALUE)
            return
        }
        val level = player.firemakingLvl
        val ticks = BURN_TICKS + level + Random.nextInt(level.coerceAtLeast(1))
        val coords = loc.coords
        val angle = loc.angle
        val shape = loc.shape
        locRepo.add(coords, light.lit, ticks, angle, shape) {
            // Burnt out: the unlit burner takes its place again.
            locRepo.add(coords, light.unlit, Int.MAX_VALUE, angle, shape)
        }
    }

    internal class Light(
        val unlit: String,
        val lit: String,
        val fuel: String,
        val level: Int,
        val xp: Double,
        val timed: Boolean,
        val noFuel: String,
    )

    internal companion object {
        const val TINDERBOX = "obj.tinderbox"
        const val BURN_TICKS = 200

        private const val NO_LOGS = "You don't have any normal logs to light a fire with."

        // UNVERIFIED: wording.
        private const val NO_HERB = "You need a clean marrentill to light this."

        private val FIREPLACES =
            (1..3).map {
                Light("loc.poh_fireplace_$it", "loc.poh_fireplace_${it}_lit", "obj.logs", 1, 80.0, false, NO_LOGS)
            }

        /** Steel and wooden torches and the two candlesticks. */
        private val TORCHES =
            (1..4).map {
                Light("loc.poh_torch_$it", "loc.poh_torch_${it}_lit", "obj.marentill", 30, 0.0, false, NO_HERB)
            }

        private val BURNERS =
            (5..8).map {
                Light("loc.poh_torch_$it", "loc.poh_torch_${it}_lit", "obj.marentill", 30, 0.0, true, NO_HERB)
            }

        val LIGHTS: List<Light> = FIREPLACES + TORCHES + BURNERS

        /** The lit incense burners, which the altar counts. */
        val LIT_BURNERS: Set<String> = BURNERS.map { it.lit }.toSet()
    }
}
