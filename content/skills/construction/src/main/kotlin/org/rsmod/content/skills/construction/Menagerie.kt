package org.rsmod.content.skills.construction

import dev.openrune.ServerCacheManager
import jakarta.inject.Inject
import jakarta.inject.Singleton
import org.rsmod.api.player.vars.VarPlayerIntMapSetter
import org.rsmod.api.repo.npc.NpcRepository
import org.rsmod.content.other.pets.Pets
import org.rsmod.content.other.pets.cats.Cats
import org.rsmod.content.other.pets.dogs.Dogs
import org.rsmod.game.entity.Npc
import org.rsmod.game.entity.Player
import org.rsmod.game.inv.Inventory

/** The extra pets, such as cats and dogs, kept in the pet house. */
internal val Player.menageriePets: Inventory
    get() = invMap.getOrPut(Menagerie.EXTRAS_INV)

/**
 * The menagerie's pet house. Each unique pet the client lists in [PET_ENUM] has a bit in three
 * varps, which the pet house interface reads; the extra pets go in [EXTRAS_INV]. While the owner
 * lets them roam, the stored pets wander the menagerie. https://oldschool.runescape.wiki/w/Menagerie
 */
@Singleton
class Menagerie @Inject constructor(private val houses: Houses, private val npcRepo: NpcRepository) :
    HouseListener {
    private val roaming = mutableMapOf<Player, List<Npc>>()

    init {
        houses.listeners += this
    }

    override fun built(player: Player) {
        despawn(player)
        spawn(player)
    }

    override fun left(player: Player) = despawn(player)

    /** Puts the pets out again after the pet house's contents or the roaming setting change. */
    internal fun refresh(player: Player) {
        if (houses.house(player) == null) {
            return
        }
        despawn(player)
        spawn(player)
    }

    private fun spawn(player: Player) {
        if (player.vars[CLOSED] == 1) {
            return
        }
        val house = houses.house(player) ?: return
        val room = house.layout.rooms.firstOrNull { it.type in ROOMS } ?: return
        val centre = houses.roomCentre(house, room.position)
        val npcs = mutableListOf<Npc>()
        for ((i, obj) in stored(player).withIndex()) {
            val npcId = npcOf(obj) ?: continue
            val type = ServerCacheManager.getNpc(npcId) ?: continue
            // Spread them over the room's middle so they don't stand on one another.
            val coords = centre.translate(i % 3 - 1, i / 3 % 3 - 1)
            val npc = Npc(type, coords)
            npcRepo.add(npc, Int.MAX_VALUE)
            npc.respawns = false
            npcs += npc
        }
        roaming[player] = npcs
    }

    private fun despawn(player: Player) {
        for (npc in roaming.remove(player).orEmpty()) {
            if (npc.isSlotAssigned) {
                npcRepo.del(npc, Int.MAX_VALUE)
            }
        }
    }

    internal companion object {
        const val EXTRAS_INV = "inv.poh_menagerie_pets"
        const val CLOSED = "varbit.poh_menagerie_closed"
        const val PET_ENUM = 985

        /** How many pets each tier of pet house holds, and the most extras it holds among them. */
        val LIMITS = listOf(3, 5, 7, 9, 12, 84)
        const val MAX_EXTRAS = 12

        private val ROOMS = setOf(HouseRoomType.Menagerie, HouseRoomType.MenagerieOutdoors)

        /** The varps holding the unique pets' bits, with the first pet index each holds. */
        private val BITS = listOf("varp.prayer20" to 0, "varp.menagerie_contents2" to 32, "varp.menagerie_contents3" to 63)

        /** The unique pets the interface shows, by their bit. */
        val uniques: Map<Int, Int> by lazy {
            val type = ServerCacheManager.getEnum(PET_ENUM) ?: return@lazy emptyMap()
            buildMap {
                for ((key, value) in type.values) {
                    val k = (key as? Number)?.toInt() ?: continue
                    val v = (value as? Number)?.toInt() ?: continue
                    if (v != -1) put(k, v)
                }
            }
        }

        private val bitOf: Map<Int, Int> by lazy { uniques.entries.associate { (bit, obj) -> obj to bit } }

        /** The unique pet bit [obj] counts as: a pet's other forms count as its first. */
        fun uniqueBit(obj: Int): Int? {
            bitOf[obj]?.let { return it }
            val base = Pets.forObj(obj)?.first?.forms?.firstOrNull()?.objId ?: return null
            return bitOf[base]
        }

        /** Whether [obj] is a pet the house keeps among its extras. */
        fun isExtra(obj: Int): Boolean = uniqueBit(obj) == null && npcOf(obj) != null

        fun npcOf(obj: Int): Int? =
            Pets.formForObj(obj)?.npcId ?: Cats.formForObj(obj)?.npcId ?: Dogs.formForObj(obj)?.npcId

        fun has(player: Player, bit: Int): Boolean {
            val (varp, first) = varpFor(bit) ?: return false
            return (player.vars[varp] shr (bit - first)) and 1 == 1
        }

        fun set(player: Player, bit: Int, stored: Boolean) {
            val (varp, first) = varpFor(bit) ?: return
            val mask = 1 shl (bit - first)
            val value = player.vars[varp]
            VarPlayerIntMapSetter.set(player, varp, if (stored) value or mask else value and mask.inv())
        }

        /** Every pet stored: the unique pets' objs, then the extras. */
        fun stored(player: Player): List<Int> =
            uniques.filterKeys { has(player, it) }.values.toList() +
                player.menageriePets.indices.mapNotNull { player.menageriePets[it]?.id }

        private fun varpFor(bit: Int): Pair<String, Int>? = BITS.lastOrNull { bit >= it.second }
    }
}
