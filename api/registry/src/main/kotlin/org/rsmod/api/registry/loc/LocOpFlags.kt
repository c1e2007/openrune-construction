package org.rsmod.api.registry.loc

import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap
import net.rsprot.protocol.game.outgoing.util.OpFlags
import org.rsmod.game.loc.LocInfo
import org.rsmod.map.CoordGrid

/**
 * Which of a spawned loc's five ops the client shows, one bit each from op 1, for locs that show
 * fewer than all of them. A house's furniture hides its build-mode ops outside build mode this way.
 * The flags belong to one loc type on one tile and layer, and go out with every loc add of it.
 */
public object LocOpFlags {
    private val flags = Long2IntOpenHashMap().apply { defaultReturnValue(ALL) }

    public fun set(coords: CoordGrid, layer: Int, loc: Int, ops: Int) {
        flags[key(coords, layer, loc)] = ops and ALL
    }

    public fun clear(coords: CoordGrid, layer: Int, loc: Int) {
        flags.remove(key(coords, layer, loc))
    }

    public operator fun get(loc: LocInfo): Byte {
        val ops = flags[key(loc.coords, loc.layer, loc.id)]
        return if (ops == ALL) OpFlags.ALL_SHOWN else ops.toByte()
    }

    private fun key(coords: CoordGrid, layer: Int, loc: Int): Long =
        (coords.packed.toLong() shl 32) or ((layer.toLong() and 0x3) shl 24) or
            (loc.toLong() and 0xFFFFFF)

    private const val ALL = 0b11111
}
