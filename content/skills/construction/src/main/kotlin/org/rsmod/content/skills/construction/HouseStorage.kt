package org.rsmod.content.skills.construction

import org.rsmod.api.player.vars.VarPlayerIntMapSetter
import org.rsmod.game.entity.Player

/**
 * Saves a player's rooms and furniture in perm varps: one varp per room slot holding the room type,
 * grid position and rotation, and two per room holding the option built on each hotspot slot. The
 * first holds the low four bits of each slot's option and the second the high four bits, since the
 * skill hall's trophy spaces have more options than four bits hold.
 */
internal object HouseStorage {
    /** The most rooms a house can hold, at 99 Construction. */
    const val MAX_ROOMS = 38
    const val MAX_SLOTS = 8

    /** The highest option index a slot can store. */
    const val MAX_OPTION = 254

    private const val SLOT_BITS = 4
    private const val SLOT_MASK = (1 shl SLOT_BITS) - 1

    fun roomVarp(index: Int): String = "varp.poh_room_$index"

    fun furnitureVarp(index: Int): String = "varp.poh_furniture_$index"

    fun furnitureExtVarp(index: Int): String = "varp.poh_furniture_ext_$index"

    /** The player's house, or a new house when nothing has been saved yet. */
    fun load(player: Player): HouseLayout {
        val rooms = mutableListOf<HouseRoom>()
        val furniture = mutableMapOf<FurnitureSpot, Int>()
        for (index in 0 until MAX_ROOMS) {
            val room = unpackRoom(player.vars[roomVarp(index)]) ?: continue
            rooms += room
            val built = player.vars[furnitureVarp(index)]
            val high = player.vars[furnitureExtVarp(index)]
            for ((slot, option) in unpackFurniture(built, high)) {
                furniture[FurnitureSpot(room.position, slot)] = option
            }
        }
        if (rooms.isEmpty()) {
            return HouseLayout.NEW
        }
        return HouseLayout(rooms, furniture)
    }

    fun save(player: Player, layout: HouseLayout) {
        require(layout.rooms.size <= MAX_ROOMS) { "Too many rooms: ${layout.rooms.size}" }
        for (index in 0 until MAX_ROOMS) {
            val room = layout.rooms.getOrNull(index)
            val roomValue = room?.let(::packRoom) ?: 0
            val slots =
                room?.let { r ->
                    layout.furniture.filterKeys { it.position == r.position }.mapKeys { it.key.slot }
                } ?: emptyMap()
            val furnitureValue = packFurniture(slots)
            val highValue = packFurnitureHigh(slots)
            if (player.vars[roomVarp(index)] != roomValue) {
                VarPlayerIntMapSetter.set(player, roomVarp(index), roomValue)
            }
            if (player.vars[furnitureVarp(index)] != furnitureValue) {
                VarPlayerIntMapSetter.set(player, furnitureVarp(index), furnitureValue)
            }
            if (player.vars[furnitureExtVarp(index)] != highValue) {
                VarPlayerIntMapSetter.set(player, furnitureExtVarp(index), highValue)
            }
        }
    }

    fun packRoom(room: HouseRoom): Int =
        room.type.id or (room.position shl 8) or ((room.rotation and 0x3) shl 16)

    fun unpackRoom(value: Int): HouseRoom? {
        if (value == 0) {
            return null
        }
        val type = HouseRoomType.of(value and 0xFF) ?: return null
        val position = (value shr 8) and 0xFF
        val rotation = (value shr 16) and 0x3
        return HouseRoom(type, position, rotation)
    }

    /**
     * Each slot (1 to [MAX_SLOTS]) keeps its option index plus one, so zero means empty: the low
     * four bits here and the high four in [packFurnitureHigh].
     */
    fun packFurniture(slots: Map<Int, Int>): Int = pack(slots, 0)

    fun packFurnitureHigh(slots: Map<Int, Int>): Int = pack(slots, SLOT_BITS)

    fun unpackFurniture(value: Int, high: Int = 0): Map<Int, Int> {
        val slots = mutableMapOf<Int, Int>()
        for (slot in 1..MAX_SLOTS) {
            val shift = (slot - 1) * SLOT_BITS
            val stored = ((value ushr shift) and SLOT_MASK) or (((high ushr shift) and SLOT_MASK) shl SLOT_BITS)
            if (stored != 0) {
                slots[slot] = stored - 1
            }
        }
        return slots
    }

    private fun pack(slots: Map<Int, Int>, bits: Int): Int {
        var value = 0
        for ((slot, option) in slots) {
            require(slot in 1..MAX_SLOTS) { "Hotspot slot out of range: $slot" }
            require(option in 0..MAX_OPTION) { "Furniture option out of range: $option" }
            val stored = ((option + 1) ushr bits) and SLOT_MASK
            value = value or (stored shl ((slot - 1) * SLOT_BITS))
        }
        return value
    }
}
