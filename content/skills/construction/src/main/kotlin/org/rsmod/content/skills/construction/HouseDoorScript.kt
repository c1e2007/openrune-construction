package org.rsmod.content.skills.construction

import dev.openrune.rscm.RSCM
import dev.openrune.rscm.RSCMType
import jakarta.inject.Inject
import org.rsmod.api.player.protect.ProtectedAccess
import org.rsmod.api.repo.loc.LocRepository
import org.rsmod.api.script.onOpLoc1
import org.rsmod.game.loc.BoundLocInfo
import org.rsmod.game.loc.LocAngle
import org.rsmod.game.loc.LocInfo
import org.rsmod.map.CoordGrid
import org.rsmod.map.zone.ZoneKey
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

/**
 * The double doors on a house's outer walls. The house rooms hang their pairs the other way round
 * from the game's other double doors, so they open here: each half swings into the tile past the
 * doorway and turns away from its other half, leaving the doorway clear. The door hotspot under a
 * closed door is kept hidden while the door stands open.
 */
class HouseDoorScript @Inject constructor(private val locRepo: LocRepository) : PluginScript() {
    override fun ScriptContext.startup() {
        // Basic stone's doors also hang outside houses, where the shared door script opens them.
        for (style in HouseStyle.entries.filter { it != HouseStyle.BasicStone }) {
            val closed = listOf(style.leftDoor, style.rightDoor)
            for (door in closed) {
                onOpLoc1(door) { open(it.loc, closed) }
                val opened = HouseDoors.openName(door) ?: continue
                onOpLoc1(opened) { close(it.loc, closed) }
            }
        }
    }

    private fun ProtectedAccess.open(door: BoundLocInfo, pair: List<String>) {
        soundSynth(DOOR_OPEN)
        val partner = partner(door.coords, door.angleId, pair)
        swingOpen(door.toInfo(), partner?.coords)
        if (partner != null) {
            swingOpen(partner, door.coords)
        }
    }

    private fun swingOpen(door: LocInfo, partner: CoordGrid?) {
        val opened = HouseDoors.openName(Houses.name(door)) ?: return
        val angle =
            if (partner != null) {
                HouseDoors.awayFrom(door.coords, partner)
            } else {
                door.turnAngle(HouseDoors.openTurns(Houses.name(door) in LEFT_DOORS))
            }
        val (dx, dz) = HouseDoors.step(door.angleId)
        locRepo.del(door, Int.MAX_VALUE)
        hideHotspot(door)
        locRepo.add(door.coords.translate(dx, dz), opened, Int.MAX_VALUE, angle, door.shape)
    }

    private fun ProtectedAccess.close(door: BoundLocInfo, pair: List<String>) {
        soundSynth(DOOR_OPEN)
        val opens = pair.mapNotNull(HouseDoors::openName)
        val (dx, dz) = HouseDoors.step(door.angleId)
        val partner =
            locRepo.findAll(door.coords.translate(-dx, -dz)).firstOrNull {
                it.layer == door.layer && Houses.name(it) in opens
            }
        swingClosed(door.toInfo())
        if (partner != null) {
            swingClosed(partner)
        }
    }

    private fun swingClosed(door: LocInfo) {
        val closed = HouseDoors.closedName(Houses.name(door)) ?: return
        val angle = closedAngle(door, closed in LEFT_DOORS)
        val (dx, dz) = HouseDoors.step(angle.id)
        locRepo.del(door, Int.MAX_VALUE)
        locRepo.add(door.coords.translate(-dx, -dz), closed, Int.MAX_VALUE, angle, door.shape)
    }

    /**
     * The wall an open door closes back onto. Doorways stand on the edge of a room, so the closed
     * door is in the next zone over from the tile it swung into.
     */
    private fun closedAngle(door: LocInfo, left: Boolean): LocAngle {
        val zone = ZoneKey.from(door.coords)
        val candidates = listOf(door.turnAngle(1), door.turnAngle(-1))
        val across =
            candidates.filter {
                val (dx, dz) = HouseDoors.step(it.id)
                ZoneKey.from(door.coords.translate(-dx, -dz)) != zone
            }
        return across.singleOrNull() ?: door.turnAngle(-HouseDoors.openTurns(left))
    }

    private fun partner(coords: CoordGrid, angle: Int, pair: List<String>): LocInfo? {
        val along = HouseDoors.step((angle + 1) and 0x3)
        return listOf(1, -1)
            .map { coords.translate(along.first * it, along.second * it) }
            .firstNotNullOfOrNull { tile ->
                locRepo.findAll(tile).firstOrNull { loc ->
                    loc.angleId == angle && Houses.name(loc) in pair
                }
            }
    }

    /** Deleting a door uncovers the hotspot copied under it, which stays hidden while it's open. */
    private fun hideHotspot(door: LocInfo) {
        val hotspot =
            locRepo.findAll(door.coords).firstOrNull {
                it.layer == door.layer && Houses.name(it).startsWith(Houses.DOOR_SPACE)
            }
        if (hotspot != null) {
            locRepo.del(hotspot, Int.MAX_VALUE)
        }
    }

    private fun BoundLocInfo.toInfo(): LocInfo = LocInfo(layer, coords, entity)

    private companion object {
        const val DOOR_OPEN = "synth.door_open"
        val LEFT_DOORS = HouseStyle.entries.map { it.leftDoor }.toSet()
    }
}

/** Names and swings of the house styles' double doors. */
internal object HouseDoors {
    private val SIDE_STEPS = listOf(-1 to 0, 0 to 1, 1 to 0, 0 to -1)

    fun step(angle: Int): Pair<Int, Int> = SIDE_STEPS[angle and 0x3]

    /** A house's left door turns a quarter one way as it opens and its right door the other. */
    fun openTurns(left: Boolean): Int = if (left) 1 else 3

    /** The angle of a wall on the side of [door]'s tile facing away from [partner]. */
    fun awayFrom(door: CoordGrid, partner: CoordGrid): LocAngle {
        val dx = partner.x - door.x
        val dz = partner.z - door.z
        val side = SIDE_STEPS.indexOf(-dx to -dz)
        return LocAngle[side]
    }

    /** The open version of a style's closed [door], named as the cache names it. */
    fun openName(door: String): String? {
        val bare = door.removePrefix("loc.")
        val open = if (bare.startsWith("poordoor")) "loc.open$bare" else "loc.${bare}_open"
        return open.takeIf { RSCM.getRSCMOrNull(it, RSCMType.LOC) != null }
    }

    /** The closed door whose open version is [open]. */
    fun closedName(open: String): String? =
        HouseStyle.entries
            .flatMap { listOf(it.leftDoor, it.rightDoor) }
            .firstOrNull { openName(it) == open }
}
