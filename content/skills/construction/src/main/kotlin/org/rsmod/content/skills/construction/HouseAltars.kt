package org.rsmod.content.skills.construction

import jakarta.inject.Inject
import org.rsmod.api.player.hook.HouseAltarHook
import org.rsmod.api.repo.loc.LocRepository
import org.rsmod.game.loc.BoundLocInfo
import org.rsmod.map.zone.ZoneKey

/**
 * What a bone offered on a house altar is worth: the altar's tier sets a base of one to two and a
 * half times its burying experience, and each lit incense burner in the chapel adds half again, for
 * at most two burners. https://oldschool.runescape.wiki/w/Chapel#Altar
 */
class HouseAltars @Inject constructor(private val locRepo: LocRepository) : HouseAltarHook {
    override fun multiplier(altar: BoundLocInfo): Double? {
        val name = locName(altar.id)
        val tier = ALTAR.matchEntire(name)?.groupValues?.get(1)?.toIntOrNull() ?: return null
        val base = BASE.getOrNull(tier - 1) ?: return null
        val lit =
            locRepo.findAll(ZoneKey.from(altar.coords)).count {
                locName(it.id) in HouseLights.LIT_BURNERS
            }
        return base + lit.coerceAtMost(MAX_BURNERS) * BURNER_BONUS
    }

    private companion object {
        val ALTAR = Regex("loc\\.poh_altar_(?:saradomin|zamorak|guthix|gnomechild)_(\\d)")

        /** Oak, teak, cloth, mahogany, limestone, marble and gilded altars with no burner lit. */
        val BASE = listOf(1.0, 1.1, 1.25, 1.5, 1.75, 2.0, 2.5)
        const val BURNER_BONUS = 0.5
        const val MAX_BURNERS = 2
    }
}
