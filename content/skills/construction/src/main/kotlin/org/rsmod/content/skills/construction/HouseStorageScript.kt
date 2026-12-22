package org.rsmod.content.skills.construction

import dev.openrune.ServerCacheManager
import dev.openrune.rscm.RSCM.asRSCM
import dev.openrune.rscm.RSCMType
import jakarta.inject.Inject
import java.time.LocalTime
import java.time.ZoneOffset
import org.rsmod.api.player.hook.ItemTeleportCaster
import org.rsmod.api.player.hook.TeleportType
import org.rsmod.api.player.protect.ProtectedAccess
import org.rsmod.api.script.onOpLoc1
import org.rsmod.api.script.onOpLoc2
import org.rsmod.api.script.onOpLoc3
import org.rsmod.api.script.onOpLoc4
import org.rsmod.api.table.TeleportJewelleryDestinationsRow
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

/**
 * Furniture that hands things out or tells something: the kitchen's larders and shelves, the
 * workshop's tool stores and the combat room's racks give as many of their items as wanted, the
 * bedroom clock tells the time, and a mounted amulet of glory teleports like the amulet.
 */
class HouseStorageScript @Inject constructor(private val caster: ItemTeleportCaster) :
    PluginScript() {
    override fun ScriptContext.startup() {
        for ((store, items) in STORES) {
            onOpLoc1(store) { search(items) }
        }
        for (clock in CLOCKS) {
            onOpLoc1(clock) {
                arriveDelay()
                mes(clockTime(LocalTime.now(ZoneOffset.UTC).minute))
            }
        }
        onOpLoc1(GLORY) { glory(0) }
        onOpLoc2(GLORY) { glory(1) }
        onOpLoc3(GLORY) { glory(2) }
        onOpLoc4(GLORY) { glory(3) }
    }

    private suspend fun ProtectedAccess.search(items: List<String>) {
        arriveDelay()
        val obj = pick(items) ?: return
        if (inv.freeSpace() == 0) {
            mes("You don't have enough inventory space.")
            return
        }
        if (invAdd(inv, obj).failure) {
            return
        }
        // UNVERIFIED: wording.
        spam("You take ${article(nameOf(obj))}.")
    }

    private suspend fun ProtectedAccess.glory(index: Int) {
        arriveDelay()
        val row = TeleportJewelleryDestinationsRow.getRow(GLORY_DESTINATIONS[index])
        with(caster) { cast(TeleportType.Standard, row.coords) }
    }

    internal companion object {
        /** Each store and what it gives, from the wiki's furniture pages. */
        val STORES: Map<String, List<String>> =
            buildMap {
                val larder = listOf("obj.poh_tea_leaves", "obj.bucket_milk")
                put("loc.poh_larder_1", larder)
                put("loc.poh_larder_2", larder + listOf("obj.egg", "obj.pot_flour"))
                put(
                    "loc.poh_larder_3",
                    larder + listOf("obj.egg", "obj.pot_flour", "obj.potato", "obj.garlic", "obj.onion", "obj.cheese"),
                )
                // Wooden shelves 1 to 3, oak 1 and 2, then teak 1 and 2: each adds the next item.
                val extras = listOf("obj.poh_beer_glass", "obj.cake_tin", "obj.bowl_empty", "obj.piedish", "obj.pot_empty", "obj.chefs_hat")
                val china = listOf("clay", "clay", "porcelain", "clay", "porcelain", "porcelain", "giltporcelain")
                for (tier in 1..7) {
                    val cup =
                        when (china[tier - 1]) {
                            "clay" -> "obj.poh_claycup_empty"
                            "porcelain" -> "obj.poh_chinacup_empty"
                            else -> "obj.poh_giltchinacup_empty"
                        }
                    val teapot = "obj.poh_teapot_${china[tier - 1]}_empty"
                    put("loc.poh_kitchen_shelves_$tier", listOf("obj.poh_kettle_empty", teapot, cup) + extras.take(tier - 1))
                }
                put("loc.poh_tools1", listOf("obj.poh_saw", "obj.hammer", "obj.chisel", "obj.shears"))
                put("loc.poh_tools2", listOf("obj.bucket_empty", "obj.knife", "obj.spade", "obj.tinderbox"))
                put("loc.poh_tools3", listOf("obj.brown_apron", "obj.glassblowingpipe", "obj.needle"))
                put(
                    "loc.poh_tools4",
                    listOf(
                        "obj.amulet_mould", "obj.necklace_mould", "obj.ring_mould",
                        "obj.holy_symbol_mould", "obj.jewl_bracelet_mould", "obj.tiara_mould",
                    ),
                )
                put(
                    "loc.poh_tools5",
                    listOf("obj.rake", "obj.spade", "obj.trowel", "obj.dibber", "obj.watering_can_0", "obj.secateurs"),
                )
                val gloves = listOf("obj.poh_boxing_gloves_red", "obj.poh_boxing_gloves_blue")
                val wooden = gloves + listOf("obj.poh_wooden_sword", "obj.poh_wooden_shield")
                put("loc.poh_weapons_rack_gloves", gloves)
                put("loc.poh_weapons_rack_gloves+woodenstuff", wooden)
                put("loc.poh_weapons_rack_gloves+woodenstuff+pugels", wooden + "obj.poh_pugel")
            }

        val CLOCKS = (1..3).map { "loc.poh_clock_$it" }

        const val GLORY = "loc.poh_trophy_amuletofglory_4"
        val GLORY_DESTINATIONS =
            listOf("edgeville", "karamja", "draynor_village", "al_kharid").map {
                "dbrow.teleport_jewellery_glory_$it"
            }

        private val numbers = listOf("", "five", "ten", "a quarter", "twenty", "twenty-five", "half")

        /** The time to the nearest five minutes: it's always Rune o'clock. */
        fun clockTime(minute: Int): String {
            val rounded = (minute + 2) / 5 % 12
            return when {
                rounded == 0 -> "It's Rune o'clock."
                rounded <= 6 -> "It's ${numbers[rounded]} past Rune."
                else -> "It's ${numbers[12 - rounded]} to Rune."
            }
        }

        fun nameOf(obj: String): String =
            ServerCacheManager.getItem(obj.asRSCM(RSCMType.OBJ))?.name?.lowercase() ?: obj.removePrefix("obj.")

        fun article(name: String): String =
            if (name.endsWith("s") && !name.endsWith("ss")) name
            else if (name.first() in "aeiou") "an $name" else "a $name"
    }
}

/**
 * Picks one of [items] by name, four to a page with "More..." when they don't fit on one.
 */
internal suspend fun ProtectedAccess.pick(items: List<String>): String? {
    if (items.size == 1) {
        return items.first()
    }
    var offset = 0
    while (true) {
        val left = items.size - offset
        val page = if (left > 5) items.subList(offset, offset + 4) else items.subList(offset, items.size)
        val more = left > 5
        val labels = page.map { HouseStorageScript.nameOf(it).replaceFirstChar(Char::uppercase) }
        val chosen: Int =
            when (page.size + if (more) 1 else 0) {
                2 -> choice2(labels[0], 0, labels[1], 1)
                3 ->
                    if (more) choice3(labels[0], 0, labels[1], 1, "More...", -1)
                    else choice3(labels[0], 0, labels[1], 1, labels[2], 2)
                4 ->
                    if (more) choice4(labels[0], 0, labels[1], 1, labels[2], 2, "More...", -1)
                    else choice4(labels[0], 0, labels[1], 1, labels[2], 2, labels[3], 3)
                else ->
                    if (more) choice5(labels[0], 0, labels[1], 1, labels[2], 2, labels[3], 3, "More...", -1)
                    else choice5(labels[0], 0, labels[1], 1, labels[2], 2, labels[3], 3, labels[4], 4)
            }
        if (chosen >= 0) {
            return page[chosen]
        }
        offset += page.size
    }
}
