package org.rsmod.content.skills.construction

import jakarta.inject.Inject
import org.rsmod.api.player.protect.ProtectedAccess
import org.rsmod.api.script.onOpLoc1
import org.rsmod.api.script.onOpLoc2
import org.rsmod.api.script.onOpLoc3
import org.rsmod.api.script.onOpLoc4
import org.rsmod.game.loc.BoundLocInfo
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

/**
 * Staircases join the floors of a house, and the dungeon entrance leads down to the dungeon stairs
 * room under its garden. In building mode, stairs that lead nowhere offer to build the room at the
 * other end, and Remove-room takes that room away again.
 */
class HouseStairsScript @Inject constructor(private val houses: Houses) : PluginScript() {
    override fun ScriptContext.startup() {
        for (stairs in HouseStairs.UP_STAIRS) {
            onOpLoc1(stairs) {
                arriveDelay()
                climb(it.loc, up = true, straight = true)
            }
            onOpLoc4(stairs) {
                arriveDelay()
                removeConnected(it.loc, up = true)
            }
        }
        for (stairs in HouseStairs.DOWN_STAIRS) {
            onOpLoc1(stairs) {
                arriveDelay()
                climb(it.loc, up = false)
            }
            onOpLoc4(stairs) {
                arriveDelay()
                removeConnected(it.loc, up = false)
            }
        }
        for (stairs in HouseStairs.SPIRAL_STAIRS) {
            onOpLoc1(stairs) {
                arriveDelay()
                climbEither(it.loc)
            }
            onOpLoc2(stairs) {
                arriveDelay()
                climb(it.loc, up = true)
            }
            onOpLoc3(stairs) {
                arriveDelay()
                climb(it.loc, up = false)
            }
            onOpLoc4(stairs) {
                arriveDelay()
                removeEither(it.loc)
            }
        }
        onOpLoc1(HouseStairs.DUNGEON_ENTRANCE) {
            arriveDelay()
            climb(it.loc, up = false)
        }
        onOpLoc4(HouseStairs.DUNGEON_ENTRANCE) {
            arriveDelay()
            removeConnected(it.loc, up = false)
        }
    }

    /** Spiral stairs ask which way when they could lead both up and down. */
    private suspend fun ProtectedAccess.climbEither(stairs: BoundLocInfo) {
        val layout = houses.house(player)?.layout ?: return
        val from = houses.positionOf(player, stairs.coords) ?: return
        val up = HouseStairs.target(from, up = true) != null
        val down = HouseStairs.target(from, up = false) != null
        val goUp =
            when {
                up && down -> {
                    val upConnected = HouseStairs.connected(layout, from, up = true)
                    val downConnected = HouseStairs.connected(layout, from, up = false)
                    if (upConnected != downConnected) {
                        upConnected
                    } else {
                        choice2("Climb up.", true, "Climb down.", false)
                    }
                }
                else -> up
            }
        climb(stairs, goUp)
    }

    /**
     * Climbs from the room [stairs] stand in to the room above or below when they join up.
     * Otherwise, in building mode, offers to build a room at the other end. A [straight] staircase
     * on the ground floor with nothing above or below asks which way to build, as OSRS asks when
     * it is built.
     */
    private suspend fun ProtectedAccess.climb(
        stairs: BoundLocInfo,
        up: Boolean,
        straight: Boolean = false,
    ) {
        if (!houses.isInside(player)) {
            return
        }
        val layout = houses.house(player)?.layout ?: return
        val from = houses.positionOf(player, stairs.coords) ?: return
        if (HouseStairs.connected(layout, from, up)) {
            houses.moveTo(player, player.coords.translateLevel(if (up) 1 else -1))
            return
        }
        var goUp = up
        if (straight && houses.inBuildMode(player) && unbuilt(layout, from)) {
            goUp = choice3("Up", true, "Down", false, "Cancel", null, title = BUILD_WHICH_WAY) ?: return
        }
        val to = HouseStairs.target(from, goUp)
        val place = if (goUp) "at the top" else "at the bottom"
        if (to == null || layout.room(to) != null) {
            mesbox(NOWHERE)
            return
        }
        if (!houses.inBuildMode(player)) {
            mesbox("$NOWHERE<br>Enter building mode to build a room $place.")
            return
        }
        buildAtOtherEnd(layout, from, to, goUp, place)
    }

    /** Whether the ground floor room at [position] has no room above or below it yet. */
    private fun unbuilt(layout: HouseLayout, position: Int): Boolean =
        HouseGrid.roomLevel(position) == HouseGrid.GROUND_LEVEL &&
            HouseStairs.target(position, up = true)?.let(layout::room) == null &&
            HouseStairs.target(position, up = false)?.let(layout::room) == null

    /**
     * Builds a room at [to], the other end of the stairs or entrance in the room at [from], and
     * takes the player there. A hall or stairs room gets the same staircase, which takes its
     * materials again, as on OSRS.
     */
    private suspend fun ProtectedAccess.buildAtOtherEnd(
        layout: HouseLayout,
        from: Int,
        to: Int,
        up: Boolean,
        place: String,
    ) {
        val fromRoom = layout.room(from) ?: return
        val choices = HouseStairs.buildable(fromRoom.type, from, up)
        if (choices.isEmpty()) {
            mesbox(NOWHERE)
            return
        }
        if (!hasRoomSpace(houses, to)) {
            return
        }
        val type = chooseRoom(choices, place) ?: return
        if (!canPlace(houses, type, to)) {
            return
        }
        if (inv.count(HouseRoomRules.COINS) < roomCost(type)) {
            // UNVERIFIED: wording.
            mes("You need ${"%,d".format(type.cost)} coins to build this room.")
            return
        }
        val stairsOption = HouseStairs.stairs(layout, from)?.takeIf { type.stairs }
        val stairsRow =
            stairsOption?.let {
                type.data.hotspot.getOrNull(HouseStairs.STAIRS_SLOT - 1)?.builddata?.getOrNull(it)
            }
        val stairsMaterials =
            if (stairsRow != null) {
                if (!hasTools(planting = false) || !hasLevels(stairsRow)) {
                    return
                }
                buildMaterials(stairsRow) ?: run {
                    mesbox(missingText(stairsRow))
                    return
                }
            } else {
                null
            }
        if (houses.house(player)?.layout?.room(to) != null) {
            return
        }
        if (stairsMaterials != null && !takeMaterials(stairsMaterials)) {
            return
        }
        if (!payCoins(roomCost(type))) {
            stairsMaterials?.forEach { (obj, count) -> invAdd(inv, obj, count) }
            return
        }
        val furniture =
            if (stairsOption != null && stairsRow != null) {
                mapOf(HouseStairs.STAIRS_SLOT to stairsOption)
            } else {
                emptyMap()
            }
        // The new room faces the same way, so its stairs line up with these.
        if (!houses.addRoom(player, HouseRoom(type, to, fromRoom.rotation), furniture)) {
            refundCoins(roomCost(type))
            stairsMaterials?.forEach { (obj, count) -> invAdd(inv, obj, count) }
            return
        }
        if (stairsOption != null && stairsRow != null) {
            val xp = FurnitureCatalog.option(type, HouseStairs.STAIRS_SLOT, stairsOption)?.xp ?: 0
            statAdvance(HouseRoomRules.CONSTRUCTION, xp.toDouble())
        }
        // Building moves the house to a fresh region, so read where the player stands afterwards.
        houses.moveTo(player, player.coords.translateLevel(if (up) 1 else -1))
    }

    private suspend fun ProtectedAccess.chooseRoom(
        types: List<HouseRoomType>,
        place: String,
    ): HouseRoomType? {
        val title = "Do you want to build a room $place?"
        return when (types.size) {
            0 -> null
            1 -> choice2("Yes", types.first(), "No", null, title = title)
            else ->
                choice3(
                    types[0].data.name,
                    types[0],
                    types[1].data.name,
                    types[1],
                    "Cancel",
                    null,
                    title = title,
                )
        }
    }

    private suspend fun ProtectedAccess.removeEither(stairs: BoundLocInfo) {
        val layout = houses.house(player)?.layout ?: return
        val from = houses.positionOf(player, stairs.coords) ?: return
        val above = HouseStairs.target(from, up = true)?.let(layout::room) != null
        val below = HouseStairs.target(from, up = false)?.let(layout::room) != null
        val up =
            if (above && below) {
                choice2("The room above.", true, "The room below.", false)
            } else {
                above
            }
        removeConnected(stairs, up)
    }

    /** Takes away the room the stairs or entrance lead to, in building mode. */
    private suspend fun ProtectedAccess.removeConnected(stairs: BoundLocInfo, up: Boolean) {
        if (!houses.isInside(player)) {
            return
        }
        if (!houses.inBuildMode(player)) {
            mesbox("You can only do that in building mode.")
            return
        }
        val layout = houses.house(player)?.layout ?: return
        val from = houses.positionOf(player, stairs.coords) ?: return
        val to = HouseStairs.target(from, up)
        val room = to?.let(layout::room)
        if (to == null || room == null) {
            mesbox("There is no room ${if (up) "above" else "below"} to remove.")
            return
        }
        removeRoom(houses, to, room)
    }

    private companion object {
        const val NOWHERE = "These stairs do not lead anywhere."

        // UNVERIFIED: wording of the which-way question.
        const val BUILD_WHICH_WAY = "Which way should the stairs lead?"
    }
}
