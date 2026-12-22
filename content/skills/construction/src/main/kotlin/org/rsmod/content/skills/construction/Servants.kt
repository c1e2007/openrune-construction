package org.rsmod.content.skills.construction

import dev.openrune.ServerCacheManager
import dev.openrune.rscm.RSCM.asRSCM
import dev.openrune.rscm.RSCMType
import jakarta.inject.Inject
import jakarta.inject.Singleton
import org.rsmod.api.invtx.invAdd
import org.rsmod.api.repo.npc.NpcRepository
import org.rsmod.game.entity.Npc
import org.rsmod.game.entity.Player
import org.rsmod.map.CoordGrid

/** One trip a servant makes for its owner. */
internal sealed interface Errand {
    /** What "Repeat last task?" offers. */
    val label: String

    data class Fetch(val obj: String, val name: String, val count: Int) : Errand {
        override val label: String
            get() = "Fetch from bank: $count x $name"
    }

    data class Bank(val obj: String, val name: String, val count: Int) : Errand {
        override val label: String
            get() = "Take to bank: $count x $name"
    }

    data class Sawmill(val log: String, val plank: String, val name: String, val count: Int) : Errand {
        override val label: String
            get() = "Take to sawmill: $count x $name"
    }

    data class Unnote(val obj: String, val name: String, val count: Int) : Errand {
        override val label: String
            get() = "Un-note: $count x $name"
    }
}

/**
 * The servants working in players' houses. A servant only appears while its owner is in the house
 * and the house has two bedrooms with a bed; it sleeps in the second of them.
 */
@Singleton
class Servants @Inject constructor(private val houses: Houses, private val npcRepo: NpcRepository) :
    HouseListener {
    internal class Servant(val type: ServantType) {
        var npc: Npc? = null

        /** The trip under way, or null while the servant is in the house. */
        var errand: Errand? = null

        /** What the servant has brought back and not yet handed over. */
        val held = mutableListOf<Goods>()
        var last: Errand? = null
    }

    private val servants = mutableMapOf<Player, Servant>()

    init {
        houses.listeners += this
    }

    internal fun of(player: Player): Servant? = servants[player]

    internal fun owner(npc: Npc): Player? = servants.entries.firstOrNull { it.value.npc === npc }?.key

    override fun built(player: Player) {
        val house = houses.house(player) ?: return
        val type = player.servantType() ?: return
        val servant = servants.getOrPut(player) { Servant(type) }
        despawn(servant)
        if (servant.errand != null) {
            return
        }
        val room = servantRoom(house) ?: return
        spawn(servant, houses.roomCentre(house, room))
    }

    override fun left(player: Player) {
        val servant = servants.remove(player) ?: return
        despawn(servant)
        // Whatever the servant still carries goes to the bank once its owner leaves.
        depositHeld(player, servant)
        servant.errand?.let { finishAway(player, it) }
    }

    /** True when [player]'s house has the two bedrooms with beds a servant needs. */
    internal fun hasServantRooms(player: Player): Boolean =
        bedrooms(HouseStorage.load(player)).size >= 2

    /** Hires [type] for [player]. The caller takes the fee. */
    internal fun hire(player: Player, type: ServantType) {
        player.servantTypeId = type.varValue
        player.servantTrips = 0
        built(player)
    }

    /** Dismisses [player]'s servant, sending what it carries to the bank. */
    internal fun fire(player: Player) {
        player.servantTypeId = 0
        player.servantTrips = 0
        val servant = servants.remove(player) ?: return
        despawn(servant)
        depositHeld(player, servant)
    }

    /** Sends the servant off on [errand]; it comes back after its trip time. */
    internal fun depart(player: Player, servant: Servant, errand: Errand) {
        servant.errand = errand
        servant.last = errand
        player.servantTrips = (player.servantTrips + 1).coerceAtMost(MAX_TRIPS)
        despawn(servant)
        player.timer(SERVANT_TIMER, servant.type.tripTicks)
    }

    /**
     * Brings the servant back beside [player] with what the trip earned. False when the owner is no
     * longer in the house, in which case the goods went to the bank.
     */
    internal fun arrive(player: Player, servant: Servant): Boolean {
        val errand = servant.errand ?: return false
        servant.errand = null
        if (!houses.isInside(player)) {
            finishAway(player, errand)
            return false
        }
        servant.held += goods(errand)
        spawn(servant, beside(player))
        return true
    }

    /** Moves the servant next to [player], as the bell-pull and the house options call it. */
    internal fun call(player: Player, servant: Servant): Boolean {
        if (servant.errand != null) {
            return false
        }
        despawn(servant)
        spawn(servant, beside(player))
        return true
    }

    private fun goods(errand: Errand): List<Goods> =
        when (errand) {
            is Errand.Fetch -> listOf(Goods(errand.obj, errand.count))
            is Errand.Sawmill -> listOf(Goods(errand.plank, errand.count))
            is Errand.Unnote -> listOf(Goods(errand.obj, errand.count))
            // Banked items were put in the bank as the servant left.
            is Errand.Bank -> emptyList()
        }

    private fun finishAway(player: Player, errand: Errand) {
        goods(errand).forEach { bank(player, it) }
    }

    private fun depositHeld(player: Player, servant: Servant) {
        servant.held.forEach { bank(player, it) }
        servant.held.clear()
    }

    private fun bank(player: Player, goods: Goods) {
        val bank = player.invMap.getOrPut("inv.bank")
        player.invAdd(bank, goods.obj, goods.count, strict = false, uncert = true)
    }

    private fun spawn(servant: Servant, coords: CoordGrid) {
        val type = ServerCacheManager.getNpc(servant.type.houseNpc.asRSCM(RSCMType.NPC)) ?: return
        val npc = Npc(type, coords)
        npc.respawns = false
        npcRepo.add(npc, Int.MAX_VALUE)
        servant.npc = npc
    }

    private fun despawn(servant: Servant) {
        val npc = servant.npc ?: return
        servant.npc = null
        if (npc.isSlotAssigned) {
            npcRepo.del(npc, Int.MAX_VALUE)
        }
    }

    private fun beside(player: Player): CoordGrid = player.coords.translate(1, 0)

    /** The room the servant sleeps in: the second bedroom with a bed. */
    private fun servantRoom(house: Houses.House): Int? = bedrooms(house.layout).getOrNull(1)

    private fun bedrooms(layout: HouseLayout): List<Int> =
        layout.rooms
            .filter { it.type == HouseRoomType.Bedroom }
            .map { it.position }
            .filter { FurnitureSpot(it, BED_SLOT) in layout.furniture }
            .sorted()

    internal companion object {
        const val SERVANT_TIMER = "timer.poh_servant"
        const val BED_SLOT = 1

        /** Paid trips between wages. */
        const val TRIPS_PER_PAY = 8
        private const val MAX_TRIPS = 63
    }
}

/** Items a servant carries: [obj] is never noted. */
internal data class Goods(val obj: String, val count: Int)
