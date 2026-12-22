package org.rsmod.content.skills.construction

import org.junit.jupiter.api.Test
import org.rsmod.api.registry.region.RegionRegistry
import org.rsmod.api.testing.GameTestState
import org.rsmod.api.testing.scope.GameTestScope
import org.rsmod.map.CoordGrid

class HouseEntryTest {
    @Test
    fun GameTestState.`the Rimmington portal's build mode option takes the player into their house`() =
        runInjectedGameTest(Houses::class, null, HousePortalScript::class) { houses ->
            enterByPortal(op = 3)
            assertInside(houses, buildMode = true)
        }

    @Test
    fun GameTestState.`the Rimmington portal's home option takes the player into their house`() =
        runInjectedGameTest(Houses::class, null, HousePortalScript::class) { houses ->
            enterByPortal(op = 2)
            assertInside(houses, buildMode = false)
        }

    private fun GameTestScope.enterByPortal(op: Int) {
        player.setVarBit("varbit.poh_house_location", RIMMINGTON)
        player.placeAt(STANDING)
        // Each game test starts with an empty loc map, so the portal is put back where it stands.
        val bound = placeMapLoc(PORTAL, "loc.poh_rimmington_portal")
        when (op) {
            2 -> player.opLoc2(bound)
            3 -> player.opLoc3(bound)
        }
        advance(ticks = 6)
    }

    private fun GameTestScope.assertInside(houses: Houses, buildMode: Boolean) {
        val where = "coords=${player.coords}, inside=${houses.isInside(player)}"
        assertTrue(RegionRegistry.inWorkingArea(player.coords)) { "Not in a house copy: $where" }
        assertTrue(houses.isInside(player)) { "Not inside the house: $where" }
        assertEquals(buildMode, houses.inBuildMode(player))
    }

    private companion object {
        val PORTAL = CoordGrid(2951, 3222)
        val STANDING = CoordGrid(2953, 3224)
        const val RIMMINGTON = 1
    }
}
