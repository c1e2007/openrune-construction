package org.rsmod.content.skills.construction

import dev.openrune.ServerCacheManager
import dev.openrune.rscm.RSCM.asRSCM
import dev.openrune.rscm.RSCMType
import jakarta.inject.Inject
import jakarta.inject.Singleton
import kotlin.math.abs
import kotlin.math.max
import org.rsmod.api.npc.hit.NpcHitpointsFloorHook
import org.rsmod.api.repo.npc.NpcRepository
import org.rsmod.game.entity.Npc
import org.rsmod.game.entity.Player
import org.rsmod.game.hit.Hit
import org.rsmod.game.loc.BoundLocInfo
import org.rsmod.map.CoordGrid

/**
 * The combat room's ring and combat dummy.
 * - The ring's ropes, barriers and rails are walls between two tiles, which [across] finds.
 * - An attached combat dummy stands up as its npc, which players always hit for their max hit
 *   with no experience, and which never falls. https://oldschool.runescape.wiki/w/Combat_dummy
 */
@Singleton
class CombatRoom @Inject constructor(private val houses: Houses, private val npcRepo: NpcRepository) :
    HouseListener {
    internal class Dummy(val owner: Player, val spot: FurnitureSpot, val npc: Npc)

    private val dummies = mutableListOf<Dummy>()

    /** Where each player climbed onto a balance beam from. */
    internal val beamStarts = mutableMapOf<Player, CoordGrid>()

    init {
        houses.listeners += this
    }

    /** Stands the dummy built at [loc] up as its npc. False when it can't be. */
    internal fun attach(player: Player, loc: BoundLocInfo, dummyNpc: String): Boolean {
        val position = houses.positionOf(player, loc.coords) ?: return false
        val spot = FurnitureSpot(position, DUMMY_SLOT)
        if (dummies.any { it.owner == player && it.spot == spot }) {
            return false
        }
        val type = ServerCacheManager.getNpc(dummyNpc.asRSCM(RSCMType.NPC)) ?: return false
        houses.hideFurniture(player, spot)
        val npc = Npc(type, loc.coords)
        npcRepo.add(npc, Int.MAX_VALUE)
        npc.respawns = false
        npc.combatXpMultiplier = 0
        npc.vars[FORCED_MAX_HIT] = ALL_STYLES
        // The ornate dummy has no hitpoints of its own in the cache.
        npc.baseHitpointsLvl = DUMMY_HITPOINTS
        npc.hitpoints = DUMMY_HITPOINTS
        dummies += Dummy(player, spot, npc)
        return true
    }

    internal fun dummyOf(npc: Npc): Dummy? = dummies.firstOrNull { it.npc === npc }

    /** Takes the sandbag off [dummy], putting the furniture back. */
    internal fun detach(dummy: Dummy) {
        dummies.remove(dummy)
        despawn(dummy.npc)
        houses.showFurniture(dummy.owner, dummy.spot)
    }

    internal fun isDummy(npc: Npc): Boolean = dummies.any { it.npc === npc }

    override fun built(player: Player) {
        // A rebuilt house puts the dummy back as furniture; its npc goes.
        val gone = dummies.filter { it.owner == player }
        dummies.removeAll(gone)
        gone.forEach { despawn(it.npc) }
        beamStarts.remove(player)
    }

    override fun left(player: Player) = built(player)

    private fun despawn(npc: Npc) {
        if (npc.isSlotAssigned) {
            npcRepo.del(npc, Int.MAX_VALUE)
        }
    }

    internal companion object {
        const val RING_SLOT = 1
        const val DUMMY_SLOT = 6

        private const val FORCED_MAX_HIT = "varn.forced_max_hit_styles"

        /** Melee, ranged and magic. */
        private const val ALL_STYLES = 7

        private const val DUMMY_HITPOINTS = 1000

        /** The loc shape of a wall that turns a corner, such as a ring's corner post. */
        private const val WALL_SQUARE_CORNER = 3

        /** Each built dummy loc and the npc it stands up as once its sandbag is attached. */
        val DUMMIES: Map<String, String> =
            mapOf(
                "loc.poh_combat_dummy" to "npc.poh_combat_dummy_npc",
                "loc.poh_combat_dummy_undeadslayer" to "npc.poh_combat_dummy_undeadslayer_npc",
                "loc.poh_combat_dummy_upgraded_1_undead" to "npc.poh_combat_dummy_upgraded_npc",
                "loc.poh_combat_dummy_upgraded_1" to "npc.poh_combat_dummy_upgraded_npc",
            )

        /** The ornate dummy's two looks, which Swap changes between. */
        val ORNATE: List<String> =
            listOf("loc.poh_combat_dummy_upgraded_1_undead", "loc.poh_combat_dummy_upgraded_1")

        /**
         * The two tiles wall [loc] stands between: its own tile, outside the ring, and the tile
         * past the side it faces, or past the corner it turns.
         */
        fun across(loc: BoundLocInfo): Pair<CoordGrid, CoordGrid> {
            val (dx, dz) =
                if (loc.shapeId == WALL_SQUARE_CORNER) {
                    when (loc.angleId) {
                        0 -> -1 to 1
                        1 -> 1 to 1
                        2 -> 1 to -1
                        else -> -1 to -1
                    }
                } else {
                    when (loc.angleId) {
                        0 -> -1 to 0
                        1 -> 0 to 1
                        2 -> 1 to 0
                        else -> 0 to -1
                    }
                }
            return loc.coords to loc.coords.translate(dx, dz)
        }

        /** Whichever of the wall's two tiles [from] is further from: the side to cross to. */
        fun otherSide(loc: BoundLocInfo, from: CoordGrid): CoordGrid {
            val (a, b) = across(loc)
            return if (distance(from, a) >= distance(from, b)) a else b
        }

        private fun distance(a: CoordGrid, b: CoordGrid): Int = max(abs(a.x - b.x), abs(a.z - b.z))
    }
}

/** Combat dummies take every hit and never fall. */
class CombatDummyFloor @Inject constructor(private val combatRoom: CombatRoom) : NpcHitpointsFloorHook {
    override fun floor(npc: Npc, hit: Hit): Int {
        if (!combatRoom.isDummy(npc)) {
            return 0
        }
        // Heal the dummy before each hit so it can always take the next one.
        npc.hitpoints = npc.baseHitpointsLvl
        return 0
    }
}
