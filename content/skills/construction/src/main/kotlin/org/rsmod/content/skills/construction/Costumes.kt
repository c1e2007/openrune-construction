package org.rsmod.content.skills.construction

import dev.openrune.ServerCacheManager
import org.rsmod.game.entity.Player
import org.rsmod.game.inv.Inventory

/**
 * The costume room's six storage pieces and what each holds, read from the enums the client's
 * costume interface draws from.
 * - Each storage enum lists the sets shown, by a key object the set is named after.
 * - A set made of several pieces lists them in [SET_PIECES]; any other set is the one object.
 * - A piece may have alternates, such as the trimmed and untrimmed skillcapes, in [ALTERNATE] or
 *   [ALTERNATES]; [SHOW_ONE] marks pieces whose alternates take one place between them.
 * All the costume room's items share one inventory, so each piece of furniture shows the items
 * its own enums list. https://oldschool.runescape.wiki/w/Costume_room
 */
internal object Costumes {
    private const val SET_PIECES = 3077
    private const val ALTERNATE = 3303
    private const val ALTERNATES = 3304
    private const val SHOW_ONE = 3305

    /** The inventory everything in the costume room is kept in, which the interface shows. */
    const val INV = "inv.poh_costumes"

    /** The components each set takes up in the interface's item list. */
    const val SET_COMPONENTS = 44

    /** The components at the start of a set's block before its first item. */
    const val SET_HEADER = 4

    enum class Store(
        val slot: Int,
        val enums: List<Int>,
        val furniture: String,
        val woods: List<String>,
        val opens: Boolean,
        /** How many sets each tier holds, [Int.MAX_VALUE] for no limit. */
        val limits: List<Int>,
    ) {
        CapeRack(
            1,
            listOf(3292),
            "cape_rack",
            listOf("oak", "teak", "mahogany", "mahogany_gilded", "marble", "magic_stone"),
            opens = false,
            // Every cape except the Capes of Accomplishment, of which each tier holds this many.
            limits = listOf(0, 1, 5, 10, Int.MAX_VALUE, Int.MAX_VALUE),
        ),
        MagicWardrobe(
            2,
            listOf(3289),
            "magic_wardrobe",
            listOf("oak", "carved_oak", "teak", "carved_teak", "mahogany", "mahogany_gilded", "marble"),
            opens = true,
            limits = listOf(7, 14, 21, 28, 35, 42, Int.MAX_VALUE),
        ),
        ToyBox(
            4,
            listOf(3299),
            "toy_box",
            listOf("oak", "teak", "mahogany"),
            opens = true,
            limits = List(3) { Int.MAX_VALUE },
        ),
        TreasureChest(
            5,
            (3293..3298).toList(),
            "tresure_chest",
            listOf("oak", "teak", "mahogany"),
            opens = true,
            // The Treasure Trails tiers each holds: beginner and easy, up to medium, then all.
            limits = listOf(2, 3, 6),
        ),
        FancyDressBox(
            6,
            listOf(3291),
            "fancy_dress_box",
            listOf("oak", "teak", "mahogany"),
            opens = true,
            limits = listOf(2, 4, Int.MAX_VALUE),
        ),
        ArmourCase(
            7,
            listOf(3290),
            "armour_case",
            listOf("oak", "teak", "mahogany"),
            opens = true,
            limits = listOf(25, 50, Int.MAX_VALUE),
        );

        fun closed(tier: Int): String = "loc.poh_cos_room_${furniture}_${woods[tier]}"

        fun open(tier: Int): String = "loc.poh_cos_room_${furniture}_open_${woods[tier]}"

        /** The enums a piece of [tier] can hold: every tier of chest holds more Treasure Trails tiers. */
        fun enumsFor(tier: Int): List<Int> = if (this == TreasureChest) enums.take(limits[tier]) else enums

        /** The most sets a piece of [tier] holds, or for the cape rack the most Capes of Accomplishment. */
        fun setLimit(tier: Int): Int = if (this == TreasureChest) Int.MAX_VALUE else limits[tier]

        companion object {
            fun ofSlot(slot: Int): Store? = entries.firstOrNull { it.slot == slot }
        }
    }

    /** A storage enum's sets in order: the set's place in the enum is its place in the interface. */
    fun sets(enum: Int): List<Int> = list(enum)

    /** The pieces of [set], or just [set] when it is one object. */
    fun pieces(set: Int): List<Int> = members[set]?.let(::list) ?: listOf(set)

    /** Every object that counts as [piece], its alternates first in the order they are drawn. */
    fun alternates(piece: Int): List<Int> {
        val many = alternates[piece]
        val others = if (many != null) list(many).asReversed() else listOfNotNull(alternate[piece])
        return others + piece
    }

    /** Every object [set] stores. */
    fun objs(set: Int): List<Int> = pieces(set).flatMap(::alternates)

    /** The set in [store]'s enums that [obj] belongs to, with the enum it is listed in. */
    fun setOf(store: Store, obj: Int): Pair<Int, Int>? = storable[store]?.get(obj)

    /** Whether [set] is a Cape of Accomplishment, which only the better cape racks hold. */
    fun isAccomplishment(set: Int): Boolean {
        val name = ServerCacheManager.getItem(set)?.internalName?.removePrefix("obj.") ?: return false
        return name.startsWith("skillcape_") && name != "skillcape_max"
    }

    /** Whether [store] holds anything, which keeps it, and its room, from being removed. */
    fun holdsAnything(player: Player, store: Store): Boolean =
        storedSets(store.enums, counts(player.costumes)).isNotEmpty()

    /** How many of each object [inv] holds. */
    fun counts(inv: Inventory): Map<Int, Int> {
        val counts = mutableMapOf<Int, Int>()
        for (slot in inv.indices) {
            val obj = inv[slot] ?: continue
            counts.merge(obj.id, obj.count, Int::plus)
        }
        return counts
    }

    /** The sets in [enums] with anything stored. */
    fun storedSets(enums: List<Int>, counts: Map<Int, Int>): List<Int> =
        enums.flatMap(::sets).filter { set -> objs(set).any { (counts[it] ?: 0) > 0 } }

    /**
     * The objects [set]'s block shows, in the order of their components after [SET_HEADER], as
     * the client draws them: null where it hides one. An object with nothing stored is still
     * drawn, faded, unless one of its alternates is stored.
     */
    fun drawn(set: Int, counts: Map<Int, Int>): List<Int?> {
        val drawn = mutableListOf<Int?>()
        for (piece in pieces(set)) {
            val showOne = showOne[piece] == 1
            var found = false
            val others = alternates(piece).dropLast(1)
            var done = false
            for (other in others) {
                if ((counts[other] ?: 0) > 0) {
                    drawn += other
                    found = true
                    if (showOne) {
                        done = true
                        break
                    }
                } else if (!showOne) {
                    drawn += null
                }
            }
            if (done) {
                continue
            }
            drawn += if (!found || (counts[piece] ?: 0) > 0) piece else null
        }
        return drawn
    }

    /** The set [comsub] falls in, and the object it shows (null for the set's own button). */
    fun clicked(enum: Int, comsub: Int, counts: Map<Int, Int>): Pair<Int, Int?>? {
        val set = sets(enum).getOrNull(comsub / SET_COMPONENTS) ?: return null
        val index = comsub % SET_COMPONENTS
        if (index == 0) {
            return set to null
        }
        if (index < SET_HEADER) {
            return null
        }
        val obj = drawn(set, counts).getOrNull(index - SET_HEADER) ?: return null
        return set to obj
    }

    private val members: Map<Int, Int> by lazy { values(SET_PIECES) }
    private val alternate: Map<Int, Int> by lazy { values(ALTERNATE) }
    private val alternates: Map<Int, Int> by lazy { values(ALTERNATES) }
    private val showOne: Map<Int, Int> by lazy { values(SHOW_ONE) }

    private val storable: Map<Store, Map<Int, Pair<Int, Int>>> by lazy {
        Store.entries.associateWith { store ->
            buildMap {
                for (enum in store.enums) {
                    for (set in sets(enum)) {
                        for (obj in objs(set)) {
                            putIfAbsent(obj, set to enum)
                        }
                    }
                }
            }
        }
    }

    /** An int-keyed enum's outputs in key order, without the null ones. */
    private fun list(enum: Int): List<Int> =
        values(enum).entries.sortedBy { it.key }.map { it.value }

    private fun values(enum: Int): Map<Int, Int> {
        val type = ServerCacheManager.getEnum(enum) ?: return emptyMap()
        return buildMap {
            for ((key, value) in type.values) {
                val k = (key as? Number)?.toInt() ?: continue
                val v =
                    when (value) {
                        is Number -> value.toInt()
                        is Boolean -> if (value) 1 else 0
                        else -> continue
                    }
                if (v != -1) {
                    put(k, v)
                }
            }
        }
    }
}
