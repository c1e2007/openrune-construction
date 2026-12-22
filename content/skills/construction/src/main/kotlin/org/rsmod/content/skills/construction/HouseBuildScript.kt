package org.rsmod.content.skills.construction

import dev.openrune.definition.type.widget.IfEvent
import jakarta.inject.Inject
import org.rsmod.api.player.protect.ProtectedAccess
import org.rsmod.api.script.onOpLoc4
import org.rsmod.api.script.onOpLoc5
import org.rsmod.api.table.FurnitureRow
import org.rsmod.game.loc.BoundLocInfo
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

/**
 * Building in build mode: rooms through doorway hotspots, furniture on furniture hotspots, and
 * removing either again.
 */
class HouseBuildScript @Inject constructor(private val houses: Houses) : PluginScript() {
    override fun ScriptContext.startup() {
        // Each house style has its own version of some hotspots and furniture.
        for (door in HouseHotspots.DOORS.flatMap(HouseStyle::variants).distinct()) {
            onOpLoc5(door) { buildRoom(it.loc) }
        }
        for (hotspot in HouseHotspots.FURNITURE.flatMap(HouseStyle::variants).distinct()) {
            onOpLoc5(hotspot) { buildFurniture(it.loc) }
        }
        for (furniture in FurnitureCatalog.locs.flatMap(HouseStyle::variants).distinct()) {
            onOpLoc5(furniture) { removeFurniture(it.loc) }
        }
        for (furniture in FurnitureCatalog.upgradable.keys.flatMap(HouseStyle::variants).distinct()) {
            onOpLoc4(furniture) { upgradeFurniture(it.loc) }
        }
    }

    private suspend fun ProtectedAccess.buildRoom(door: BoundLocInfo) {
        if (!houses.inBuildMode(player)) {
            return
        }
        arriveDelay()
        faceLoc(door)
        // A doorway leads into the next room from inside its own room, and back from outside it.
        val hotspotRoom = houses.positionOf(player, door.coords) ?: return
        val standingIn = houses.positionOf(player, player.coords)
        val position =
            if (standingIn == hotspotRoom) neighbour(hotspotRoom, door.angleId) else hotspotRoom
        if (position == null) {
            mes("Your house can't be any bigger in that direction.")
            return
        }
        val existing = houses.house(player)?.layout?.room(position)
        if (existing != null) {
            removeRoom(houses, position, existing)
            return
        }
        if (!hasRoomSpace(houses, position)) {
            return
        }
        val chosen = chooseRoom() ?: return
        // Halls upstairs are the kind the stairs come up into.
        val type = if (HouseGrid.roomLevel(position) == HouseGrid.UPPER_LEVEL) chosen.upper ?: chosen else chosen
        if (!canPlace(houses, type, position)) {
            return
        }
        if (inv.count(COINS) < roomCost(type)) {
            // UNVERIFIED: wording.
            mes("You need ${"%,d".format(type.cost)} coins to build this room.")
            return
        }
        if (houses.house(player)?.layout?.room(position) != null) {
            return
        }
        // The new room has to open back onto the room the player is building from.
        val facing = Houses.opposite(door.angleId and 0x3)
        val doorways = houses.templateDoorways(type)
        val rotations = (0 until 4).filter { turn -> doorways.any { (it + turn) and 0x3 == facing } }
        if (rotations.isEmpty()) {
            mes("That room can't be joined on there.")
            return
        }
        placeRoom(HouseRoom(type, position, rotations.first()), rotations)
    }

    /**
     * Shows [room] where it would go and lets the player turn it between [rotations], the ways it
     * still joins up, before paying for it. The room goes away again unless it's built.
     */
    private suspend fun ProtectedAccess.placeRoom(room: HouseRoom, rotations: List<Int>) {
        var turn = rotations.indexOf(room.rotation)
        var built = false
        try {
            if (!houses.previewRoom(player, room)) {
                return
            }
            while (true) {
                val choice =
                    choice4(
                        "Rotate clockwise",
                        ROTATE_CLOCKWISE,
                        "Rotate anticlockwise",
                        ROTATE_ANTICLOCKWISE,
                        "Build",
                        BUILD,
                        "Cancel",
                        CANCEL,
                    )
                when (choice) {
                    ROTATE_CLOCKWISE,
                    ROTATE_ANTICLOCKWISE -> {
                        val step = if (choice == ROTATE_CLOCKWISE) 1 else rotations.size - 1
                        turn = (turn + step) % rotations.size
                        houses.previewRoom(player, room.copy(rotation = rotations[turn]))
                    }
                    BUILD -> {
                        if (!payCoins(roomCost(room.type))) {
                            // UNVERIFIED: wording.
                            mes("You need ${"%,d".format(room.type.cost)} coins to build this room.")
                            return
                        }
                        built = houses.keepPreview(player)
                        if (!built) {
                            refundCoins(roomCost(room.type))
                        }
                        return
                    }
                    else -> return
                }
            }
        } finally {
            if (!built) {
                houses.dropPreview(player, room.position)
            }
        }
    }

    /** Opens the room creation menu, which lists only the rooms houses can hold. */
    private suspend fun ProtectedAccess.chooseRoom(): HouseRoomType? {
        ifOpenMainModal(ROOM_MENU)
        for (type in HouseRoomType.entries.filter { it.offered }) {
            ifSetEvents(type.button, -1..-1, IfEvent.Op1)
        }
        ifSetEvents(ROOM_LIST, 0..MAX_ROOM_ID, IfEvent.PauseButton)
        val input = pauseButton()
        if (!input.isComponentType(ROOM_LIST)) {
            return null
        }
        return HouseRoomType.of(input.subcomponent)?.takeIf { it.offered }
    }

    private suspend fun ProtectedAccess.buildFurniture(hotspot: BoundLocInfo) {
        if (!houses.inBuildMode(player)) {
            return
        }
        arriveDelay()
        faceLoc(hotspot)
        val spot = houses.spotAt(player, hotspot.coords, hotspot.layer) ?: return
        val room = houses.house(player)?.layout?.room(spot.position) ?: return
        val options = FurnitureCatalog.options(room.type, spot.slot)
        val rows = room.type.data.hotspot.getOrNull(spot.slot - 1)?.builddata.orEmpty()
        // Upgrades are built over the furniture before them, from its Upgrade option, and
        // reward furniture is put up some other way.
        val buildable =
            options.indices.filter {
                it < rows.size && FurnitureCatalog.offered(room.type, spot.slot, it)
            }
        if (buildable.isEmpty()) {
            return
        }
        val planting = room.type.outdoor && buildable.all { planted(rows[it]) }
        if (!hasTools(planting)) {
            return
        }
        val index = chooseFurniture(buildable.map { rows[it] })?.let(buildable::getOrNull) ?: return
        val row = rows[index]
        val option = options[index] ?: return
        // A flatpack is put up without the level or materials, and gives no experience.
        val flatpack = Flatpacks.of(row)?.takeIf { it in inv }
        if (flatpack != null) {
            if (houses.house(player)?.layout?.furniture?.containsKey(spot) != false) {
                return
            }
            if (invDel(inv, flatpack).failure || !houses.placeFurniture(player, spot, index)) {
                return
            }
            anim(if (hotspot.shapeId < CENTREPIECE_SHAPE) BUILD_WALL_SEQ else BUILD_SEQ)
            return
        }
        if (!hasLevels(row)) {
            return
        }
        val materials = buildMaterials(row)
        if (materials == null) {
            mesbox(missingText(row))
            return
        }
        if (houses.house(player)?.layout?.furniture?.containsKey(spot) != false) {
            return
        }
        if (!takeMaterials(materials)) {
            mesbox(missingText(row))
            return
        }
        if (!houses.placeFurniture(player, spot, index)) {
            return
        }
        anim(if (hotspot.shapeId < CENTREPIECE_SHAPE) BUILD_WALL_SEQ else BUILD_SEQ)
        statAdvance(CONSTRUCTION, option.xp.toDouble())
        // Garden plants train Farming as much as Construction.
        if (planting) {
            statAdvance(FARMING, option.xp.toDouble())
        }
    }

    /** Whether [row] is a plant or tree grown from a bagged sapling, planted with a watering can. */
    private fun planted(row: FurnitureRow): Boolean =
        row.materialCost.any { material ->
            val name = material.t0.internalName.objName()
            name.startsWith(SAPLING_PREFIX) || name == SPIRIT_SAPLING
        }

    /**
     * Opens the furniture creation menu on [rows]. Entries the player can't build yet are greyed
     * out, as on OSRS; a flatpack of the furniture in the inventory always builds it.
     */
    private suspend fun ProtectedAccess.chooseFurniture(rows: List<FurnitureRow>): Int? =
        furnitureMenu(rows) { row ->
            val flatpack = Flatpacks.of(row)
            (flatpack != null && flatpack in inv) ||
                (row.levelRequirement.all {
                    stat(HouseRoomRules.statRef(it.t0.internalName)) >= it.t1
                } && buildMaterials(row) != null)
        }

    /**
     * Builds a better tier over [furniture], such as a better pool, a jewellery box or the occult
     * altar. The build menu lists the tiers that can go over it, as on OSRS.
     */
    private suspend fun ProtectedAccess.upgradeFurniture(furniture: BoundLocInfo) {
        if (!houses.isInside(player)) {
            return
        }
        if (!houses.inBuildMode(player)) {
            // UNVERIFIED: wording.
            mes("You can only do that in building mode.")
            return
        }
        arriveDelay()
        faceLoc(furniture)
        val spot = houses.spotAt(player, furniture.coords, furniture.layer) ?: return
        val layout = houses.house(player)?.layout ?: return
        val room = layout.room(spot.position) ?: return
        val current = layout.furniture[spot] ?: return
        val builddata = room.type.data.hotspot.getOrNull(spot.slot - 1)?.builddata ?: return
        val upgrades = FurnitureCatalog.upgrades(room.type, spot.slot, current, builddata)
        if (upgrades.isEmpty()) {
            return
        }
        if (!hasTools(planting = false)) {
            return
        }
        val picked = chooseFurniture(upgrades.map { it.row }) ?: return
        val upgrade = upgrades.getOrNull(picked) ?: return
        val option = FurnitureCatalog.option(room.type, spot.slot, upgrade.option) ?: return
        if (!hasLevels(upgrade.row)) {
            return
        }
        val materials = buildMaterials(upgrade.row)
        if (materials == null) {
            mesbox(missingText(upgrade.row))
            return
        }
        if (houses.house(player)?.layout?.furniture?.get(spot) != current) {
            return
        }
        if (!takeMaterials(materials)) {
            mesbox(missingText(upgrade.row))
            return
        }
        if (!houses.placeFurniture(player, spot, upgrade.option)) {
            return
        }
        anim(BUILD_SEQ)
        // UNVERIFIED: a trophy display upgraded rather than built may give less.
        statAdvance(CONSTRUCTION, option.xp.toDouble())
    }

    private suspend fun ProtectedAccess.removeFurniture(furniture: BoundLocInfo) {
        if (!houses.isInside(player)) {
            return
        }
        if (!houses.inBuildMode(player)) {
            // UNVERIFIED: wording.
            mes("You can only do that in building mode.")
            return
        }
        arriveDelay()
        faceLoc(furniture)
        val spot = houses.spotAt(player, furniture.coords, furniture.layer) ?: return
        val layout = houses.house(player)?.layout ?: return
        val room = layout.room(spot.position) ?: return
        val costumes = Costumes.Store.ofSlot(spot.slot)?.takeIf { room.type == HouseRoomType.CostumeRoom }
        if (costumes != null && Costumes.holdsAnything(player, costumes)) {
            // UNVERIFIED: wording.
            mesbox("You need to empty it before you can remove it.")
            return
        }
        val isPortal =
            (room.type == HouseRoomType.Garden || room.type == HouseRoomType.FormalGarden) &&
                spot.slot == 1 &&
                layout.furniture[spot] == HouseLayout.EXIT_PORTAL
        if (isPortal && layout.exitPortals() <= 1) {
            mesbox("Your house must have at least one exit portal.")
            return
        }
        val remove = choice2("Yes", true, "No", false, title = "Really remove it?")
        if (!remove || houses.house(player)?.layout?.furniture?.get(spot) == null) {
            return
        }
        if (houses.clearFurniture(player, spot)) {
            anim(REMOVE_SEQ)
        }
    }

    /** The room position next to [position] on [side], or null past the edge of the grid. */
    private fun neighbour(position: Int, side: Int): Int? {
        val (dx, dz) = SIDE_STEPS[side and 0x3]
        val x = HouseGrid.roomX(position) + dx
        val z = HouseGrid.roomZ(position) + dz
        if (x !in 0 until HouseGrid.ROOM_GRID || z !in 0 until HouseGrid.ROOM_GRID) {
            return null
        }
        return HouseGrid.roomPosition(x, z, HouseGrid.roomLevel(position))
    }

    private companion object {
        const val CONSTRUCTION = "stat.construction"
        const val FARMING = "stat.farming"

        const val SAPLING_PREFIX = "obj.poh_sapling_"
        const val SPIRIT_SAPLING = "obj.plantpot_spirit_tree_sapling"

        const val ROOM_MENU = "interface.poh_add_room"
        /** The room list, whose hidden rows numbered by room id resume the menu when picked. */
        const val ROOM_LIST = "component.poh_add_room:list"
        const val MAX_ROOM_ID = 29


        const val ROTATE_CLOCKWISE = 0
        const val ROTATE_ANTICLOCKWISE = 1
        const val BUILD = 2
        const val CANCEL = 3
        const val COINS = "obj.coins"

        const val BUILD_SEQ = "seq.human_poh_build"
        const val BUILD_WALL_SEQ = "seq.human_poh_build_wall"
        const val REMOVE_SEQ = "seq.human_poh_build"

        /** Locs below this shape are walls and wall decorations, built with the wall animation. */
        const val CENTREPIECE_SHAPE = 10

        /** Steps to the next room for a wall loc's angle: west, north, east and south. */
        val SIDE_STEPS = listOf(-1 to 0, 0 to 1, 1 to 0, 0 to -1)

    }
}

/** The Construction level [this] needs. */
internal val FurnitureRow.level: Int
    get() = levelRequirement.firstOrNull()?.t1 ?: 1
