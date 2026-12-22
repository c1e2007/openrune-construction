package org.rsmod.content.skills.construction

import dev.openrune.rscm.RSCM.asRSCM
import dev.openrune.rscm.RSCMType
import org.rsmod.api.invtx.invTransaction
import org.rsmod.api.invtx.select
import org.rsmod.api.player.protect.ProtectedAccess

/*
 * The rules for adding and taking away rooms, shared by doorway hotspots and staircases.
 */

/**
 * Whether the player's house has room for another room at [position]: inside the square their
 * Construction level allows, and under their room limit. Says why not when it hasn't.
 */
internal fun ProtectedAccess.hasRoomSpace(houses: Houses, position: Int): Boolean {
    val level = stat(HouseRoomRules.CONSTRUCTION)
    val range = HouseRoomRules.buildRange(level)
    if (HouseGrid.roomX(position) !in range) {
        mes("Your house is already at the maximum width.")
        return false
    }
    if (HouseGrid.roomZ(position) !in range) {
        mes("Your house is already at the maximum height.")
        return false
    }
    val rooms = houses.house(player)?.layout?.rooms?.size ?: return false
    if (rooms >= HouseRoomRules.maxRooms(level)) {
        // UNVERIFIED: wording.
        mes("You need a higher Construction level to build any more rooms.")
        return false
    }
    return true
}

/**
 * Whether a [type] room can go at [position]: the player has the levels, the floor suits the
 * room, upstairs rooms stand on an indoor room, and single rooms aren't built twice. Says why
 * not when it can't.
 */
internal fun ProtectedAccess.canPlace(houses: Houses, type: HouseRoomType, position: Int): Boolean {
    val layout = houses.house(player)?.layout ?: return false
    if (type.single && layout.rooms.any { it.position != position && type.sameAs(it.type) }) {
        // UNVERIFIED: wording.
        mes("You can only have one ${type.data.name.lowercase()} in your house.")
        return false
    }
    for ((stat, needed) in type.levels) {
        if (stat(stat) < needed) {
            // UNVERIFIED: wording.
            mes("You need a ${HouseRoomRules.statLabel(stat)} level of $needed to build that room.")
            return false
        }
    }
    val floor = HouseGrid.roomLevel(position)
    val underground = floor == HouseGrid.DUNGEON_LEVEL
    if (type.dungeon != underground) {
        // UNVERIFIED: wording.
        mes(
            if (underground) {
                "That room can't be built underground."
            } else {
                "That room can only be built underground."
            }
        )
        return false
    }
    if (type.groundOnly && floor != HouseGrid.GROUND_LEVEL) {
        // UNVERIFIED: wording.
        mes("That room can only be built on the ground floor.")
        return false
    }
    if (floor == HouseGrid.UPPER_LEVEL) {
        val below = layout.room(HouseGrid.roomBelow(position))
        if (below == null || below.type.outdoor) {
            // UNVERIFIED: wording.
            mes("You need a room below to build on.")
            return false
        }
    }
    return true
}

/** Asks before taking away [room] at [position], unless the house can't do without it. */
internal suspend fun ProtectedAccess.removeRoom(houses: Houses, position: Int, room: HouseRoom) {
    val layout = houses.house(player)?.layout ?: return
    if (layout.exitPortals(position) > 0 && layout.exitPortals() <= layout.exitPortals(position)) {
        mesbox("Your house must have at least one exit portal.")
        return
    }
    if (HouseGrid.roomLevel(position) == HouseGrid.GROUND_LEVEL &&
        layout.room(HouseGrid.roomAbove(position)) != null
    ) {
        // UNVERIFIED: wording.
        mesbox("You can't remove a room that has another room built above it.")
        return
    }
    if (room.type == HouseRoomType.CostumeRoom &&
        Costumes.Store.entries.any { Costumes.holdsAnything(player, it) }
    ) {
        // UNVERIFIED: wording.
        mesbox("You need to empty the costume room's storage before you can remove it.")
        return
    }
    val name = room.type.data.name.lowercase()
    val remove = choice2("Yes", true, "No", false, title = "Remove the $name?")
    if (!remove || houses.house(player)?.layout?.room(position) != room) {
        return
    }
    if (houses.removeRoom(player, position)) {
        // UNVERIFIED: wording.
        mes("Room deleted!")
    }
}

/** What [type] costs to build: nothing while the admin `::unlcon` toggle is on. */
internal fun ProtectedAccess.roomCost(type: HouseRoomType): Int =
    if (ConstructionCheat.isOn(player)) 0 else type.cost

internal fun ProtectedAccess.refundCoins(coins: Int) {
    if (coins > 0) {
        invAdd(inv, HouseRoomRules.COINS, coins)
    }
}

/** Takes [coins] from the inventory, or nothing when there aren't enough. */
internal fun ProtectedAccess.payCoins(coins: Int): Boolean {
    if (coins == 0) {
        return true
    }
    if (inv.count(HouseRoomRules.COINS) < coins) {
        return false
    }
    return player
        .invTransaction(inv) {
            val from = select(inv)
            delete {
                this.from = from
                this.obj = HouseRoomRules.COINS.asRSCM(RSCMType.OBJ)
                this.strictCount = coins
            }
        }
        .success
}

internal object HouseRoomRules {
    const val CONSTRUCTION = "stat.construction"
    const val COINS = "obj.coins"

    /** Levels at which the buildable square grows from 3 by 3 rooms up to 7 by 7. */
    val SIZE_LEVELS = intArrayOf(15, 30, 45, 60)

    /** Levels at which the room limit grows past 24 rooms, up to 38 at 99. */
    val ROOM_LEVELS = intArrayOf(26, 32, 38, 44, 50, 56, 62, 68, 74, 80, 86, 92, 96, 99)

    fun buildRange(level: Int): IntRange {
        val size = 3 + SIZE_LEVELS.count { level >= it }
        return HouseGrid.HOUSE_CENTRE - (size - 1) / 2..HouseGrid.HOUSE_CENTRE + size / 2
    }

    fun maxRooms(level: Int): Int = 24 + ROOM_LEVELS.count { level >= it }

    /** The `stat.` reference of a stat's internal [name]. */
    fun statRef(name: String): String = if (name.startsWith("stat.")) name else "stat.$name"

    /** A stat's name for messages, such as `Construction` for `stat.construction`. */
    fun statLabel(stat: String): String =
        stat.removePrefix("stat.").replaceFirstChar { it.uppercase() }
}
