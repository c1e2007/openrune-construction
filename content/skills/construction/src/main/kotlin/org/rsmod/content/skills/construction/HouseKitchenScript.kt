package org.rsmod.content.skills.construction

import jakarta.inject.Inject
import org.rsmod.api.invtx.invAdd
import org.rsmod.api.invtx.invDel
import org.rsmod.api.player.protect.ProtectedAccess
import org.rsmod.api.player.stat.cookingLvl
import org.rsmod.api.repo.loc.LocRepository
import org.rsmod.api.script.onOpHeld1
import org.rsmod.api.script.onOpHeld3
import org.rsmod.api.script.onOpHeld4
import org.rsmod.api.script.onOpHeldU
import org.rsmod.api.script.onOpLoc1
import org.rsmod.api.script.onOpLocU
import org.rsmod.api.script.onPlayerTimer
import org.rsmod.game.entity.Player
import org.rsmod.game.loc.BoundLocInfo
import org.rsmod.map.CoordGrid
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

/**
 * Tea and drinks in the kitchen. Tea follows the wiki's steps: fill the kettle at the sink, boil it
 * on a stove, put tea leaves in the teapot, pour the hot kettle in for four cups (20 Cooking, 52
 * experience), then pour cups that boost Construction by one, two or three levels for clay,
 * porcelain and trimmed porcelain. Beer glasses fill at the barrels.
 * https://oldschool.runescape.wiki/w/Cup_of_tea_(Player-owned_house)
 */
class HouseKitchenScript
@Inject
constructor(private val locRepo: LocRepository, private val houses: Houses) :
    PluginScript(), HouseListener {
    /** The stove each player's kettle sits on, and whether it has boiled. */
    private val kettles = mutableMapOf<Player, Kettle>()

    override fun ScriptContext.startup() {
        houses.listeners += this@HouseKitchenScript
        for (stove in STOVES_WITH_KETTLES) {
            for (look in listOf(stove, "${stove}_pot")) {
                if (look == "${stove}_pot" && stove !in STOVES_WITH_POTS) {
                    continue
                }
                onOpLocU(look, KETTLE_FULL) { putKettle(it.loc, stove, it.invSlot) }
                onOpLocU(look, KETTLE_EMPTY) {
                    // UNVERIFIED: wording.
                    mes("You need to fill the kettle with water first.")
                }
            }
            onOpLoc1("${stove}_kettle") { takeKettle(it.loc, stove) }
        }
        onPlayerTimer(KETTLE_TIMER) { boiled() }

        for (china in TEAPOTS) {
            onOpHeldU(LEAVES, teapot(china, "empty")) { addLeaves(china) }
            onOpHeldU(KETTLE_HOT, teapot(china, "leaves")) { brew(china) }
            for (doses in 1..4) {
                onOpHeld4(teapot(china, "$doses")) { emptyTeapot(china, doses) }
                for (cup in Cup.entries) {
                    onOpHeldU(teapot(china, "$doses"), cup.empty) { pour(china, doses, cup) }
                }
            }
        }
        for (cup in Cup.entries) {
            onOpHeldU(MILK, cup.tea) { addMilk(cup) }
            for (look in listOf(cup.tea, cup.milky)) {
                onOpHeld1(look) { drink(cup, look) }
                onOpHeld3(look) { emptyCup(cup, look) }
            }
        }

        for ((barrel, drink) in BARRELS) {
            onOpLocU(barrel, GLASS) { fillGlass(it.loc, drink) }
        }
    }

    /* The kettle */

    private suspend fun ProtectedAccess.putKettle(loc: BoundLocInfo, stove: String, slot: Int) {
        arriveDelay()
        if (kettles.containsKey(player)) {
            // UNVERIFIED: wording.
            mes("You already have a kettle on the stove.")
            return
        }
        if (invDel(inv, KETTLE_FULL, slot = slot).failure) {
            return
        }
        faceSquare(loc.coords)
        anim(PUT_DOWN)
        locRepo.change(loc, "${stove}_kettle", Int.MAX_VALUE)
        kettles[player] = Kettle(loc.coords, boiled = false)
        player.timer(KETTLE_TIMER, BOIL_TICKS)
        // UNVERIFIED: wording.
        spam("You put the kettle on the stove.")
    }

    private fun ProtectedAccess.boiled() {
        player.clearTimer(KETTLE_TIMER)
        val kettle = kettles[player] ?: return
        kettle.boiled = true
        mes("The kettle boils.")
    }

    private suspend fun ProtectedAccess.takeKettle(loc: BoundLocInfo, stove: String) {
        arriveDelay()
        val kettle = kettles[player]
        if (kettle == null || kettle.coords != loc.coords) {
            // UNVERIFIED: wording.
            mes("That isn't your kettle.")
            return
        }
        if (inv.freeSpace() == 0) {
            mes("You don't have enough inventory space.")
            return
        }
        val taken = if (kettle.boiled) KETTLE_HOT else KETTLE_FULL
        if (invAdd(inv, taken).failure) {
            return
        }
        kettles.remove(player)
        player.clearTimer(KETTLE_TIMER)
        faceSquare(loc.coords)
        anim(PUT_DOWN)
        locRepo.change(loc, stove, Int.MAX_VALUE)
    }

    /* The teapot */

    private fun ProtectedAccess.addLeaves(china: String) {
        if (invReplace(inv, teapot(china, "empty"), 1, teapot(china, "leaves")).failure) {
            return
        }
        invDel(inv, LEAVES)
        // UNVERIFIED: wording.
        spam("You put the tea leaves in the teapot.")
    }

    private fun ProtectedAccess.brew(china: String) {
        if (player.cookingLvl < TEA_LEVEL) {
            mes("You need a Cooking level of $TEA_LEVEL to make tea.")
            return
        }
        if (invReplace(inv, teapot(china, "leaves"), 1, teapot(china, "4")).failure) {
            return
        }
        invReplace(inv, KETTLE_HOT, 1, KETTLE_EMPTY)
        statAdvance("stat.cooking", TEA_XP)
        // UNVERIFIED: wording.
        spam("You make a pot of tea.")
    }

    private fun ProtectedAccess.emptyTeapot(china: String, doses: Int) {
        invReplace(inv, teapot(china, "$doses"), 1, teapot(china, "empty"))
    }

    private fun ProtectedAccess.pour(china: String, doses: Int, cup: Cup) {
        val left = if (doses == 1) "empty" else "${doses - 1}"
        if (invReplace(inv, teapot(china, "$doses"), 1, teapot(china, left)).failure) {
            return
        }
        invReplace(inv, cup.empty, 1, cup.tea)
        // UNVERIFIED: wording.
        spam("You pour a cup of tea.")
    }

    /* Cups */

    private fun ProtectedAccess.addMilk(cup: Cup) {
        if (invReplace(inv, cup.tea, 1, cup.milky).failure) {
            return
        }
        invReplace(inv, MILK, 1, "obj.bucket_empty")
        // UNVERIFIED: wording.
        spam("You add some milk to the tea.")
    }

    private fun ProtectedAccess.drink(cup: Cup, look: String) {
        if (invReplace(inv, look, 1, cup.empty).failure) {
            return
        }
        anim(DRINK)
        statBoost("stat.construction", cup.boost, 0)
        // UNVERIFIED: wording.
        spam(if (look == cup.milky) "You drink the milky tea." else "You drink the tea.")
    }

    private fun ProtectedAccess.emptyCup(cup: Cup, look: String) {
        invReplace(inv, look, 1, cup.empty)
    }

    /* Barrels */

    private suspend fun ProtectedAccess.fillGlass(loc: BoundLocInfo, drink: String) {
        arriveDelay()
        faceSquare(loc.coords)
        if (invReplace(inv, GLASS, 1, drink).failure) {
            return
        }
        anim(PUT_DOWN)
        // UNVERIFIED: wording.
        spam("You fill the glass.")
    }

    private class Kettle(val coords: CoordGrid, var boiled: Boolean)

    /** The three cups the shelves give, and the Construction boost of the tea in each. */
    internal enum class Cup(val empty: String, val tea: String, val milky: String, val boost: Int) {
        Clay("obj.poh_claycup_empty", "obj.poh_claycup_tea", "obj.poh_claycup_tea_milky", 1),
        Porcelain("obj.poh_chinacup_empty", "obj.poh_chinacup_tea", "obj.poh_chinacup_tea_milky", 2),
        Trimmed("obj.poh_giltchinacup_empty", "obj.poh_giltchinacup_tea", "obj.poh_giltchinacup_tea_milky", 3),
    }

    internal companion object {
        const val KETTLE_EMPTY = "obj.poh_kettle_empty"
        const val KETTLE_FULL = "obj.poh_kettle_water"
        const val KETTLE_HOT = "obj.poh_kettle_boiled"
        const val LEAVES = "obj.poh_tea_leaves"
        const val MILK = "obj.bucket_milk"
        const val GLASS = "obj.poh_beer_glass"
        const val KETTLE_TIMER = "timer.poh_kettle"

        // UNVERIFIED: how long the kettle takes.
        const val BOIL_TICKS = 5
        const val TEA_LEVEL = 20
        const val TEA_XP = 52.0
        const val PUT_DOWN = "seq.human_pickuptable"
        const val DRINK = "seq.human_eat"

        val TEAPOTS = listOf("clay", "porcelain", "giltporcelain")

        fun teapot(china: String, state: String): String = "obj.poh_teapot_${china}_$state"

        /** Every stove but the plain firepit has a hook, pot or hob for the kettle. */
        val STOVES_WITH_KETTLES = (2..7).map { "loc.poh_stove_$it" }

        /** The ovens and ranges, which also have a look with a pot on. */
        val STOVES_WITH_POTS = (4..7).map { "loc.poh_stove_$it" }.toSet()

        val BARRELS =
            mapOf(
                "loc.poh_barrel_1" to "obj.poh_beer",
                "loc.poh_barrel_2" to "obj.poh_cider",
                "loc.poh_barrel_3" to "obj.poh_asgarnian_ale",
                "loc.poh_barrel_4" to "obj.poh_greenmans_ale",
                "loc.poh_barrel_5" to "obj.poh_dragon_bitter",
                "loc.poh_barrel_6" to "obj.poh_chefs_delight",
            )

        /**
         * What only exists in a house and is taken away when its holder leaves: the tea things, the
         * drinks and their glass, and the combat room's gloves and weapons.
         */
        val HOUSE_ONLY: List<String> =
            listOf(KETTLE_EMPTY, KETTLE_FULL, KETTLE_HOT, LEAVES, GLASS) +
                TEAPOTS.flatMap { china ->
                    listOf("empty", "leaves", "1", "2", "3", "4").map { teapot(china, it) }
                } +
                Cup.entries.flatMap { listOf(it.empty, it.tea, it.milky) } +
                BARRELS.values +
                listOf(
                    "obj.poh_boxing_gloves_red", "obj.poh_boxing_gloves_blue",
                    "obj.poh_wooden_sword", "obj.poh_wooden_shield", "obj.poh_pugel",
                )
    }

    /** A rebuilt house has its stoves bare again, so a kettle left on one comes back full. */
    override fun built(player: Player) {
        if (kettles.remove(player) != null) {
            player.clearTimer(KETTLE_TIMER)
            player.invAdd(player.inv, KETTLE_FULL, strict = false)
        }
    }

    /** What only exists in a house goes when its holder leaves. */
    override fun left(player: Player) {
        kettles.remove(player)
        player.clearTimer(KETTLE_TIMER)
        for (obj in HOUSE_ONLY) {
            val count = player.inv.count(obj)
            if (count > 0) {
                player.invDel(player.inv, obj, count, strict = false)
            }
        }
    }
}
