package org.rsmod.content.skills.construction

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.rsmod.game.loc.LocAngle
import org.rsmod.map.CoordGrid

class HouseDoorsTest {
    @Test
    fun `each half of a pair on an east wall swings away from the other`() {
        val south = CoordGrid(11127, 123, 1)
        val north = CoordGrid(11127, 124, 1)
        assertEquals(LocAngle.South, HouseDoors.awayFrom(south, north))
        assertEquals(LocAngle.North, HouseDoors.awayFrom(north, south))
    }

    @Test
    fun `each half of a pair on a north wall swings away from the other`() {
        val west = CoordGrid(11131, 119, 1)
        val east = CoordGrid(11132, 119, 1)
        assertEquals(LocAngle.West, HouseDoors.awayFrom(west, east))
        assertEquals(LocAngle.East, HouseDoors.awayFrom(east, west))
    }

    @Test
    fun `an open door stands in the tile past the doorway`() {
        assertEquals(1 to 0, HouseDoors.step(LocAngle.East.id))
        assertEquals(0 to -1, HouseDoors.step(LocAngle.South.id))
    }

    @Test
    fun `a house's left door turns the other way to its right door`() {
        val east = LocAngle.East
        assertEquals(LocAngle.South, east.turn(HouseDoors.openTurns(left = true)))
        assertEquals(LocAngle.North, east.turn(HouseDoors.openTurns(left = false)))
    }
}
