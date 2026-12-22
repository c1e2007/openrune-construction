package org.rsmod.content.skills.construction

import jakarta.inject.Inject
import org.rsmod.api.player.protect.ProtectedAccess
import org.rsmod.api.player.vars.intVarp
import org.rsmod.api.repo.loc.LocRepository
import org.rsmod.api.script.onOpLoc1
import org.rsmod.api.script.onOpLoc2
import org.rsmod.api.script.onOpLocU
import org.rsmod.api.script.onPlayerSoftTimer
import org.rsmod.game.entity.Player
import org.rsmod.game.loc.BoundLocInfo
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

/** Coins kept in the house's treasure chests, which all share one hoard. */
internal var Player.houseTreasure by intVarp("varp.poh_treasure")

/** The minute, counted from the epoch, the owner last put coins in a treasure chest. */
internal var Player.houseTreasureMinute by intVarp("varp.poh_treasure_time")

/**
 * The throne room's lever and trapdoor, and the treasure room's chests.
 * - The lever's Challenge-mode sets [HouseDungeon]'s challenge mode on and off.
 * - The trapdoor opens and drops the player into the room below.
 * - A treasure chest opens only once the room's guardian is dead; it holds the coins the owner puts
 *   in it, up to its limit, at most once every five minutes.
 * https://oldschool.runescape.wiki/w/Throne_room https://oldschool.runescape.wiki/w/Treasure_room
 */
class HouseDungeonScript
@Inject
constructor(
    private val houses: Houses,
    private val dungeon: HouseDungeon,
    private val locRepo: LocRepository,
) : PluginScript() {
    override fun ScriptContext.startup() {
        for (wood in WOODS) {
            onOpLoc1("loc.poh_lever_${wood}_4") { pull() }
            onOpLoc2("loc.poh_lever_${wood}_4") { challengeMode() }
            onOpLoc1("loc.poh_trapdoor_${wood}_7") { openTrapdoor(it.loc, wood) }
            onOpLoc1("loc.poh_trapdoor_${wood}_open_7") { goDown(it.loc) }
            onOpLoc2("loc.poh_trapdoor_${wood}_open_7") { closeTrapdoor(it.loc, wood) }
        }
        for (chest in CHESTS) {
            onOpLoc1(chest.closed) { openChest(it.loc, chest) }
            onOpLoc1(chest.open) { searchChest() }
            onOpLocU(chest.closed, COINS) { addTreasure(chest) }
            onOpLocU(chest.open, COINS) { addTreasure(chest) }
        }
        onPlayerSoftTimer(HouseDungeon.DUNGEON_TIMER) { dungeon.step(player) }
    }

    private suspend fun ProtectedAccess.pull() {
        arriveDelay()
        anim("seq.human_leverdown")
        // Only the owner is ever in the house, and they can't stand on the floor trap while they
        // pull the lever, so the trap never catches anyone.
        mes("Nothing interesting happens.")
    }

    private suspend fun ProtectedAccess.challengeMode() {
        arriveDelay()
        if (!houses.isInside(player)) {
            return
        }
        if (houses.inBuildMode(player)) {
            // UNVERIFIED: wording.
            mes("You can't use challenge mode while in building mode.")
            return
        }
        if (dungeon.isOn(player)) {
            val off = choice2("Turn challenge mode off.", true, "Leave it on.", false) ?: return
            if (off) {
                dungeon.stop(player)
                // UNVERIFIED: wording.
                mes("Challenge mode is now off.")
            }
            return
        }
        // PvP challenge mode needs visitors, who can't come in yet.
        val on = choice2("Turn challenge mode on.", true, "Leave it off.", false) ?: return
        if (on && dungeon.start(player)) {
            // UNVERIFIED: wording.
            mes("Challenge mode is now on. Your dungeon's guards and traps are active.")
        }
    }

    private suspend fun ProtectedAccess.openTrapdoor(loc: BoundLocInfo, wood: String) {
        arriveDelay()
        anim("seq.human_pickupfloor")
        locRepo.change(loc, "loc.poh_trapdoor_${wood}_open_7", Int.MAX_VALUE)
    }

    private suspend fun ProtectedAccess.closeTrapdoor(loc: BoundLocInfo, wood: String) {
        arriveDelay()
        anim("seq.human_pickupfloor")
        locRepo.change(loc, "loc.poh_trapdoor_${wood}_7", Int.MAX_VALUE)
    }

    private suspend fun ProtectedAccess.goDown(loc: BoundLocInfo) {
        arriveDelay()
        val house = houses.house(player) ?: return
        val from = houses.positionOf(player, loc.coords) ?: return
        val below = HouseGrid.roomBelow(from)
        if (house.layout.room(below) == null) {
            // UNVERIFIED: wording.
            mes("There's nothing beneath the trapdoor.")
            return
        }
        anim("seq.human_pickupfloor")
        delay(1)
        houses.moveTo(player, houses.roomCentre(house, below))
    }

    private suspend fun ProtectedAccess.openChest(loc: BoundLocInfo, chest: Chest) {
        arriveDelay()
        val position = houses.positionOf(player, loc.coords) ?: return
        if (!dungeon.guardianDefeated(player, position)) {
            // UNVERIFIED: wording.
            mes("You need to defeat the guardian before you can open the chest.")
            return
        }
        anim("seq.human_openchest")
        locRepo.change(loc, chest.open, Int.MAX_VALUE)
    }

    private suspend fun ProtectedAccess.searchChest() {
        arriveDelay()
        val coins = player.houseTreasure
        if (coins <= 0) {
            // UNVERIFIED: wording.
            mes("The chest is empty.")
            return
        }
        val take = choice2("Take the $coins coins.", true, "Leave them.", false) ?: return
        if (!take) {
            return
        }
        if (invAdd(inv, COINS, coins).failure) {
            mes("You don't have enough inventory space.")
            return
        }
        player.houseTreasure = 0
        anim("seq.human_pickuptable")
    }

    private suspend fun ProtectedAccess.addTreasure(chest: Chest) {
        arriveDelay()
        val minute = (System.currentTimeMillis() / MILLIS_PER_MINUTE).toInt()
        val waited = minute - player.houseTreasureMinute
        if (player.houseTreasureMinute != 0 && waited in 0 until WAIT_MINUTES) {
            // UNVERIFIED: wording.
            mes("You must wait ${WAIT_MINUTES - waited} more minutes before adding more treasure.")
            return
        }
        val room = chest.limit - player.houseTreasure
        if (room <= 0) {
            // UNVERIFIED: wording.
            mes("The chest can't hold any more coins.")
            return
        }
        val held = inv.count(COINS)
        val wanted = countDialog("How many coins would you like to put in the chest?")
        val count = minOf(wanted, held, room)
        if (count <= 0) {
            return
        }
        if (invDel(inv, COINS, count).failure) {
            return
        }
        player.houseTreasure += count
        player.houseTreasureMinute = minute
        mes("You put $count coins in the chest.")
    }

    internal class Chest(val closed: String, val open: String, val limit: Int)

    internal companion object {
        const val COINS = "obj.coins"
        private const val WAIT_MINUTES = 5
        private const val MILLIS_PER_MINUTE = 60_000L

        private val WOODS = listOf("oak", "teak", "mag")

        val CHESTS: List<Chest> =
            listOf(
                Chest("loc.poh_treasure_woodencrate", "loc.poh_treasure_openwoodencrate", 10_000),
                Chest("loc.poh_treasure_oak_chest", "loc.poh_treasure_oak_openchest", 20_000),
                Chest("loc.poh_treasure_teak_chest", "loc.poh_treasure_teak_openchest", 50_000),
                Chest("loc.poh_treasure_mag_chest", "loc.poh_treasure_mag_openchest", 75_000),
                Chest("loc.poh_treasure_magic_chest", "loc.poh_treasure_magic_openchest", 100_000),
            )
    }
}
