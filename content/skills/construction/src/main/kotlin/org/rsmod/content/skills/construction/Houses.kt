package org.rsmod.content.skills.construction

import dev.openrune.rscm.RSCM
import dev.openrune.rscm.RSCMType
import jakarta.inject.Inject
import jakarta.inject.Singleton
import org.rsmod.api.player.vars.intVarBit
import org.rsmod.api.player.vars.intVarp
import org.rsmod.api.registry.loc.LocOpFlags
import org.rsmod.api.repo.loc.LocRepository
import org.rsmod.api.repo.region.RegionRepository
import org.rsmod.api.repo.region.RegionTemplate
import org.rsmod.game.entity.Player
import org.rsmod.game.entity.util.PathingEntityCommon
import org.rsmod.game.loc.LocEntity
import org.rsmod.game.loc.LocInfo
import org.rsmod.game.region.Region
import org.rsmod.game.region.zone.RegionZoneCopy
import org.rsmod.map.CoordGrid
import org.rsmod.map.zone.ZoneKey
import org.rsmod.routefinder.collision.CollisionFlagMap

internal var Player.houseLocation by intVarBit("varbit.poh_house_location")
internal var Player.buildingMode by intVarBit("varbit.poh_building_mode")
internal var Player.houseLocked by intVarBit("varbit.poh_house_locked")

/** House options: 0 closes the doors outside build mode, 1 opens them and 2 takes them away. */
internal var Player.houseDoors by intVarBit("varbit.poh_doors_option")

/** Nonzero while the player is in their house, so a login there puts them back outside. */
internal var Player.insideHouse by intVarp("varp.poh_inside")

/**
 * Every visit to a house builds a private copy of it from the room templates, as OSRS does behind
 * its loading screen. Turning build mode on or off builds it again.
 */
@Singleton
class Houses
@Inject
constructor(
    private val regionRepo: RegionRepository,
    private val locRepo: LocRepository,
    private val collision: CollisionFlagMap,
) {
    private val houses = mutableMapOf<Player, House>()

    /** Told whenever a player's house is built or let go, such as to place their servant. */
    internal val listeners = mutableListOf<HouseListener>()

    internal class House(
        val region: Region,
        val base: ZoneKey,
        var layout: HouseLayout,
        val buildMode: Boolean,
        val style: HouseStyle,
        val doors: Int,
    ) {
        /** The hotspot locs of each furniture spot as copied, so furniture can be swapped in and out. */
        val hotspots = mutableMapOf<FurnitureSpot, MutableList<LocInfo>>()

        /** Furniture shown without its build-mode ops, cleared when the house is pulled down. */
        val hiddenOps = mutableListOf<LocInfo>()

        /** The room position of [coords], or null outside the room grid. */
        fun position(coords: CoordGrid): Int? = HouseGrid.roomPosition(base, ZoneKey.from(coords))

        operator fun contains(coords: CoordGrid): Boolean =
            coords.x in region.southWest.x until region.northEast.x &&
                coords.z in region.southWest.z until region.northEast.z
    }

    internal fun house(player: Player): House? = houses[player]

    fun inBuildMode(player: Player): Boolean = houses[player]?.buildMode == true && isInside(player)

    fun isInside(player: Player): Boolean = houses[player]?.contains(player.coords) == true

    /**
     * Builds [player]'s house and moves them to its exit portal. False only when every instance
     * slot is taken.
     */
    fun enter(player: Player, buildMode: Boolean): Boolean {
        val layout = HouseStorage.load(player)
        if (layout === HouseLayout.NEW) {
            HouseStorage.save(player, layout)
        }
        val house = build(layout, buildMode, player.houseStyle(), player.houseDoors) ?: return false
        houses.put(player, house)?.let { discard(it) }
        player.insideHouse = 1
        player.buildingMode = if (buildMode) 1 else 0
        PathingEntityCommon.telejump(player, collision, arrival(house))
        player.softTimer(PRESENCE_TIMER, PRESENCE_CYCLES)
        listeners.forEach { it.built(player) }
        return true
    }

    /** Builds the house again with build mode switched, keeping the player where they stand. */
    fun setBuildMode(player: Player, buildMode: Boolean): Boolean {
        val old = houses[player] ?: return false
        if (old.buildMode == buildMode) {
            return true
        }
        if (!rebuild(player, old, old.layout, buildMode, old.style, old.doors)) {
            return false
        }
        player.buildingMode = if (buildMode) 1 else 0
        return true
    }

    /**
     * Builds the house again as [layout], keeping the player where they stand unless the room they
     * stood in is gone.
     */
    private fun rebuild(
        player: Player,
        old: House,
        layout: HouseLayout,
        buildMode: Boolean,
        style: HouseStyle = old.style,
        doors: Int = old.doors,
    ): Boolean {
        val house = build(layout, buildMode, style, doors) ?: return false
        houses[player] = house
        val offset = player.coords - old.region.southWest
        val coords = house.region.southWest + offset
        val standing = house.position(coords)?.let(layout::room)
        PathingEntityCommon.telejump(player, collision, if (standing != null) coords else arrival(house))
        discard(old)
        listeners.forEach { it.built(player) }
        return true
    }

    /**
     * Builds the house again in the player's current style and with their door option, after an
     * estate agent redecorated it or the house options changed. Does nothing outside the house.
     */
    fun redecorated(player: Player): Boolean {
        val old = houses[player] ?: return false
        if (!isInside(player)) {
            return false
        }
        return rebuild(player, old, old.layout, old.buildMode, player.houseStyle(), player.houseDoors)
    }

    /** The room position [coords] fall in, in [player]'s house, built or not. */
    internal fun positionOf(player: Player, coords: CoordGrid): Int? =
        houses[player]?.position(coords)

    /**
     * Adds [room] with [furniture] built on its slots, saves the house and builds it again in
     * build mode.
     */
    internal fun addRoom(
        player: Player,
        room: HouseRoom,
        furniture: Map<Int, Int> = emptyMap(),
    ): Boolean =
        change(player) { layout ->
            furniture.entries.fold(layout.withRoom(room)) { built, (slot, option) ->
                built.withFurniture(FurnitureSpot(room.position, slot), option)
            }
        }

    /** Moves [player] to [coords] in their house, such as up or down a staircase. */
    internal fun moveTo(player: Player, coords: CoordGrid) {
        PathingEntityCommon.telejump(player, collision, coords)
    }

    /**
     * Shows [room] in the house without saving it, in place of whatever preview stood at its
     * position, so the player can turn it before paying. [keepPreview] saves it and [dropPreview]
     * takes it away again.
     */
    internal fun previewRoom(player: Player, room: HouseRoom): Boolean =
        change(player, save = false) { it.withoutRoom(room.position).withRoom(room) }

    /** Saves the house as it stands, with the room being previewed. */
    internal fun keepPreview(player: Player): Boolean {
        val house = houses[player] ?: return false
        HouseStorage.save(player, house.layout)
        return true
    }

    /** Takes the unsaved room at [position] away again. */
    internal fun dropPreview(player: Player, position: Int): Boolean {
        val house = houses[player] ?: return false
        if (house.layout.room(position) == null) {
            return false
        }
        return change(player, save = false) { it.withoutRoom(position) }
    }

    /** The sides of [type]'s template room with a doorway, before the room is turned. */
    internal fun templateDoorways(type: HouseRoomType): Set<Int> =
        locRepo
            .findAll(HouseTemplates.room(type, HouseStyle.BasicWood))
            .filter { name(it).startsWith(DOOR_SPACE) }
            .map(::side)
            .toSet()

    /** Removes the room at [position] and its furniture, saves, and builds the house again. */
    internal fun removeRoom(player: Player, position: Int): Boolean =
        change(player) { it.withoutRoom(position) }

    private fun change(
        player: Player,
        save: Boolean = true,
        edit: (HouseLayout) -> HouseLayout,
    ): Boolean {
        val old = houses[player] ?: return false
        val layout = edit(old.layout)
        if (save) {
            HouseStorage.save(player, layout)
        }
        return rebuild(player, old, layout, old.buildMode)
    }

    /** The furniture spot of the hotspot or built furniture at [coords] on [layer]. */
    internal fun spotAt(player: Player, coords: CoordGrid, layer: Int): FurnitureSpot? {
        val house = houses[player] ?: return null
        return house.hotspots.entries
            .firstOrNull { (_, locs) -> locs.any { it.coords == coords && it.layer == layer } }
            ?.key
    }

    /** Builds [option] on [spot] in place and saves it. */
    internal fun placeFurniture(player: Player, spot: FurnitureSpot, option: Int): Boolean {
        val house = houses[player] ?: return false
        val room = house.layout.room(spot.position) ?: return false
        FurnitureCatalog.option(room.type, spot.slot, option) ?: return false
        house.layout = house.layout.withFurniture(spot, option)
        HouseStorage.save(player, house.layout)
        refurnish(house, room, spot)
        return true
    }

    /**
     * Directs the portal on [spot] to destination [index] of [PortalChamber.DESTINATIONS], saves it
     * and shows the portal in place.
     */
    internal fun directPortal(player: Player, spot: FurnitureSpot, index: Int): Boolean {
        val house = houses[player] ?: return false
        val room = house.layout.room(spot.position) ?: return false
        if (room.type != HouseRoomType.PortalChamber || spot.slot !in PortalChamber.PORTAL_SLOTS) {
            return false
        }
        val kept = FurnitureSpot(spot.position, PortalChamber.destinationSlot(spot.slot))
        house.layout = house.layout.withFurniture(kept, index)
        HouseStorage.save(player, house.layout)
        refurnish(house, room, spot)
        return true
    }

    /** Puts what is built on [spot] over its hotspots. */
    private fun refurnish(house: House, room: HouseRoom, spot: FurnitureSpot) {
        for (hotspot in house.hotspots[spot].orEmpty()) {
            val loc = furniture(house, room, name(hotspot)) ?: continue
            replace(hotspot, loc)
        }
    }

    /** Takes whatever stands on [spot] away, hotspot and all, until [showFurniture] puts it back. */
    internal fun hideFurniture(player: Player, spot: FurnitureSpot) {
        val house = houses[player] ?: return
        for (hotspot in house.hotspots[spot].orEmpty()) {
            // Deleting a spawned loc uncovers the hotspot copied underneath, which goes too.
            repeat(HIDE_LAYERS) {
                val loc = locRepo.findAll(hotspot.coords).firstOrNull { it.layer == hotspot.layer }
                if (loc != null) {
                    locRepo.del(loc, Int.MAX_VALUE)
                }
            }
        }
    }

    /** Puts what is built on [spot] back after [hideFurniture]. */
    internal fun showFurniture(player: Player, spot: FurnitureSpot) {
        val house = houses[player] ?: return
        val room = house.layout.room(spot.position) ?: return
        refurnish(house, room, spot)
    }

    /** Takes the furniture off [spot], puts its hotspots back and saves it. */
    internal fun clearFurniture(player: Player, spot: FurnitureSpot): Boolean {
        val house = houses[player] ?: return false
        house.layout = house.layout.withoutFurniture(spot)
        HouseStorage.save(player, house.layout)
        for (hotspot in house.hotspots[spot].orEmpty()) {
            val built = locRepo.findAll(hotspot.coords).firstOrNull { it.layer == hotspot.layer }
            if (built != null && built.id != hotspot.id) {
                // Deleting a spawned loc uncovers the hotspot copied underneath it.
                locRepo.del(built, Int.MAX_VALUE)
            }
            if (locRepo.findAll(hotspot.coords).none { it.layer == hotspot.layer }) {
                locRepo.add(hotspot, Int.MAX_VALUE)
            }
        }
        return true
    }

    /** Moves [player] out to their house portal and lets their copy of the house go. */
    fun leave(player: Player) {
        exit(player)
        val location = HouseLocation.of(player.houseLocation) ?: HouseLocation.Rimmington
        PathingEntityCommon.telejump(player, collision, location.exit)
    }

    /** Lets the copy go when the player left it some other way, such as by teleport. */
    fun exit(player: Player) {
        player.insideHouse = 0
        player.buildingMode = 0
        // The registry reclaims an unprotected copy once nobody is in it.
        houses.remove(player)?.let { discard(it) }
        listeners.forEach { it.left(player) }
    }

    /** Lets the copy go but keeps [insideHouse], so the next login starts outside the portal. */
    fun logout(player: Player) {
        houses.remove(player)?.let { discard(it) }
        listeners.forEach { it.left(player) }
    }

    /** The middle of the room at [position] in [house]. */
    internal fun roomCentre(house: House, position: Int): CoordGrid =
        HouseGrid.roomZone(house.base, position).toCoords().translate(3, 3)

    /** Where a player who logged out in their house arrives, if they did. */
    fun loginExit(player: Player): CoordGrid? {
        if (player.insideHouse == 0) {
            return null
        }
        player.insideHouse = 0
        player.buildingMode = 0
        val location = HouseLocation.of(player.houseLocation) ?: HouseLocation.Rimmington
        return location.exit
    }

    private fun build(
        layout: HouseLayout,
        buildMode: Boolean,
        style: HouseStyle,
        doors: Int,
    ): House? {
        val template = template(layout, style)
        val region = regionRepo.add(template) ?: return null
        regionRepo.protect(region)
        val base = region.southWestZone.translate(HOUSE_OFFSET, HOUSE_OFFSET)
        val house = House(region, base, layout, buildMode, style, doors)
        furnish(house)
        return house
    }

    private fun template(layout: HouseLayout, style: HouseStyle): RegionTemplate =
        RegionTemplate.create {
            val placed = mutableSetOf<Triple<Int, Int, Int>>()
            for (room in layout.rooms) {
                val x = HouseGrid.roomX(room.position) + 1 + HOUSE_OFFSET
                val z = HouseGrid.roomZ(room.position) + 1 + HOUSE_OFFSET
                val level = HouseGrid.roomLevel(room.position)
                placed += Triple(x, z, level)
                this[x, z, level] = RegionZoneCopy(HouseTemplates.room(room.type, style), room.rotation, null)
            }
            // Grass around the ground floor, one room out from its rooms.
            val ground = layout.rooms.filter { HouseGrid.roomLevel(it.position) == HouseGrid.GROUND_LEVEL }
            if (ground.isNotEmpty()) {
                val xs = ground.map { HouseGrid.roomX(it.position) }
                val zs = ground.map { HouseGrid.roomZ(it.position) }
                for (x in xs.min() - 1..xs.max() + 1) {
                    for (z in zs.min() - 1..zs.max() + 1) {
                        val key = Triple(x + 1 + HOUSE_OFFSET, z + 1 + HOUSE_OFFSET, HouseGrid.GROUND_LEVEL)
                        if (placed.add(key)) {
                            this[key.first, key.second, key.third] = HouseTemplates.land(style)
                        }
                    }
                }
            }
        }

    /** Places built furniture, fills doorways and windows, and clears hotspots outside build mode. */
    private fun furnish(house: House) {
        val layout = house.layout
        // Read every room's doorways before any door hotspot is replaced.
        val doorways = layout.rooms.associate { it.position to doorways(house, it.position) }
        for (room in layout.rooms) {
            val zone = HouseGrid.roomZone(house.base, room.position)
            val locs = locRepo.findAll(zone).toList()
            val walled = mutableSetOf<CoordGrid>()
            for (loc in locs) {
                if (name(loc) == WINDOW_SPACE) {
                    val window = window(house, room, side(loc))
                    if (window == house.style.wall) {
                        walled += loc.coords
                    }
                    replace(loc, window)
                }
            }
            for (loc in locs) {
                val name = HouseStyle.canonical(name(loc))
                when {
                    name == WINDOW_SPACE -> continue
                    name.startsWith(DOOR_SPACE) -> {
                        if (house.buildMode) {
                            continue
                        }
                        val door = door(house, room, side(loc), name, doorways)
                        when {
                            door == null -> locRepo.del(loc, Int.MAX_VALUE)
                            door == house.style.wall -> replace(loc, door)
                            house.doors == DOORS_NONE -> locRepo.del(loc, Int.MAX_VALUE)
                            house.doors == DOORS_OPEN -> openDoor(house, loc, door)
                            else -> replace(loc, door)
                        }
                    }
                    HouseHotspots.slot(room.type, name) == null -> continue
                    // Curtains hang on windows, so walled-up windows lose their curtain space.
                    loc.coords in walled && loc.shapeId == WALL_DECOR -> locRepo.del(loc, Int.MAX_VALUE)
                    else -> {
                        val slot = HouseHotspots.slot(room.type, name) ?: continue
                        // Only hotspots with something to build are offered.
                        if (!FurnitureCatalog.buildable(room.type, slot)) {
                            locRepo.del(loc, Int.MAX_VALUE)
                            continue
                        }
                        house.hotspots.getOrPut(FurnitureSpot(room.position, slot)) { mutableListOf() } += loc
                        val furniture = furniture(house, room, name)
                        val built = FurnitureSpot(room.position, slot) in layout.furniture
                        when {
                            furniture != null -> {
                                if (!house.buildMode) {
                                    hideBuildOps(house, loc, furniture)
                                }
                                replace(loc, furniture)
                            }
                            // Furniture that doesn't fill the whole space, like a staircase on
                            // the rug space, leaves its other pieces bare.
                            built -> locRepo.del(loc, Int.MAX_VALUE)
                            house.buildMode -> continue
                            // An empty chapel window space is an ordinary window or wall.
                            name == HouseHotspots.CHAPEL_WINDOW -> replace(loc, window(house, room, side(loc)))
                            else -> locRepo.del(loc, Int.MAX_VALUE)
                        }
                    }
                }
            }
        }
    }

    /** The loc built on hotspot [name] of [room], if any, as the house's style builds it. */
    private fun furniture(house: House, room: HouseRoom, name: String): String? {
        val layout = house.layout
        val canonical = HouseStyle.canonical(name)
        return furniture(layout, room, canonical)?.let(house.style::restyle)
    }

    private fun furniture(layout: HouseLayout, room: HouseRoom, name: String): String? {
        val slot = HouseHotspots.slot(room.type, name) ?: return null
        val piece = HouseHotspots.piece(room.type, name) ?: return null
        val option = layout.furniture[FurnitureSpot(room.position, slot)] ?: return null
        val built = FurnitureCatalog.option(room.type, slot, option)?.loc(piece) ?: return null
        if (piece == HouseStairs.STAIRS_PIECE) {
            return HouseStairs.loc(layout, room, built)
        }
        val destination = PortalChamber.destination(layout, room, slot) ?: return built
        return PortalChamber.portal(option, destination)
    }

    /**
     * Outside build mode furniture shows no Remove, nor Upgrade where it can be upgraded: the
     * cache gives every piece those ops, and the server only answers them in build mode.
     */
    private fun hideBuildOps(house: House, hotspot: LocInfo, furniture: String) {
        val id = RSCM.getRSCMOrNull(furniture, RSCMType.LOC) ?: return
        val upgradable = HouseStyle.basic(furniture) in FurnitureCatalog.upgradable
        val ops = if (upgradable) OPS_WITHOUT_UPGRADE_OR_REMOVE else OPS_WITHOUT_REMOVE
        LocOpFlags.set(hotspot.coords, hotspot.layer, id, ops)
        house.hiddenOps += LocInfo(hotspot.layer, hotspot.coords, LocEntity(id, hotspot.shapeId, 0))
    }

    private fun discard(house: House) {
        regionRepo.unprotect(house.region)
        for (loc in house.hiddenOps) {
            LocOpFlags.clear(loc.coords, loc.layer, loc.id)
        }
        house.hiddenOps.clear()
    }

    private fun replace(loc: LocInfo, into: String) {
        locRepo.add(loc.coords, into, Int.MAX_VALUE, loc.angle, loc.shape)
    }

    /** Windows only look out onto gardens and empty spaces. */
    private fun window(house: House, room: HouseRoom, side: Int): String {
        val neighbour = neighbour(house, room, side)
        if (HouseGrid.roomLevel(room.position) == HouseGrid.DUNGEON_LEVEL) {
            return house.style.wall
        }
        return if (neighbour == null || neighbour.type.outdoor) house.style.window else house.style.wall
    }

    /**
     * Places [door] already open in the tile past the doorway, swung away from the other half of
     * its pair as [HouseDoorScript] opens it.
     */
    private fun openDoor(house: House, loc: LocInfo, door: String) {
        val open = HouseDoors.openName(door)
        if (open == null) {
            replace(loc, door)
            return
        }
        val angle = loc.turnAngle(HouseDoors.openTurns(door == house.style.leftDoor))
        val (dx, dz) = SIDE_STEPS[loc.angleId]
        locRepo.del(loc, Int.MAX_VALUE)
        locRepo.add(loc.coords.translate(dx, dz), open, Int.MAX_VALUE, angle, loc.shape)
    }

    /**
     * What fills a doorway of [room] on [side]: a door where an indoor room opens outside, nothing
     * where the neighbouring room has a doorway back, and a wall otherwise.
     */
    private fun door(
        house: House,
        room: HouseRoom,
        side: Int,
        name: String,
        doorways: Map<Int, Set<Int>>,
    ): String? {
        val neighbour = neighbour(house, room, side)
        val level = HouseGrid.roomLevel(room.position)
        val outside =
            if (neighbour == null) level == HouseGrid.GROUND_LEVEL else neighbour.type.outdoor
        return when {
            outside && !room.type.outdoor ->
                if (name.startsWith(LEFT_DOOR_SPACE)) house.style.leftDoor else house.style.rightDoor
            neighbour != null ->
                if (opposite(side) in doorways[neighbour.position].orEmpty()) null else house.style.wall
            // Upstairs doorways without a room on the other side would open onto the roofs.
            level > HouseGrid.GROUND_LEVEL -> house.style.wall
            else -> null
        }
    }

    /** The sides of the room at [position] with a doorway, as the room is turned. */
    private fun doorways(house: House, position: Int): Set<Int> {
        val zone = HouseGrid.roomZone(house.base, position)
        return locRepo.findAll(zone).filter { name(it).startsWith(DOOR_SPACE) }.map(::side).toSet()
    }

    private fun neighbour(house: House, room: HouseRoom, side: Int): HouseRoom? {
        val (dx, dz) = SIDE_STEPS[side]
        val x = HouseGrid.roomX(room.position) + dx
        val z = HouseGrid.roomZ(room.position) + dz
        if (x !in 0 until HouseGrid.ROOM_GRID || z !in 0 until HouseGrid.ROOM_GRID) {
            return null
        }
        return house.layout.room(HouseGrid.roomPosition(x, z, HouseGrid.roomLevel(room.position)))
    }

    private fun arrival(house: House): CoordGrid {
        val garden = house.layout.rooms.firstOrNull { it.type == HouseRoomType.Garden }
        val room = garden ?: house.layout.rooms.first()
        val zone = HouseGrid.roomZone(house.base, room.position)
        val portal = locRepo.findAll(zone).firstOrNull { name(it) == EXIT_PORTAL }
        return portal?.coords?.translate(0, -1) ?: zone.toCoords().translate(3, 2)
    }

    internal companion object {
        /** Zones between the region's south-west corner and the house's. */
        const val HOUSE_OFFSET = 3

        const val EXIT_PORTAL = "loc.poh_exit_portal"

        /** Checks the owner is still in their house, so a house left by teleport is let go. */
        const val PRESENCE_TIMER = "timer.poh_presence"
        const val PRESENCE_CYCLES = 5

        /** Locs stacked on a hotspot: the furniture and the hotspot copied beneath it. */
        private const val HIDE_LAYERS = 2
        const val DOORS_OPEN = 1
        const val DOORS_NONE = 2

        const val WINDOW_SPACE = "loc.poh_dynamic_window"
        const val OPS_WITHOUT_REMOVE = 0b01111
        const val OPS_WITHOUT_UPGRADE_OR_REMOVE = 0b00111
        const val DOOR_SPACE = "loc.poh_hotspot_door"
        const val LEFT_DOOR_SPACE = "loc.poh_hotspot_doorl"
        const val WALL_DECOR = 5

        /** Steps to the next room for a wall loc's angle: west, north, east and south. */
        private val SIDE_STEPS = listOf(-1 to 0, 0 to 1, 1 to 0, 0 to -1)

        /** The side of its room a wall loc stands on, from its angle as placed. */
        fun side(loc: LocInfo): Int = loc.angleId

        fun opposite(side: Int): Int = (side + 2) and 0x3

        fun name(loc: LocInfo): String =
            runCatching { RSCM.getReverseMapping(RSCMType.LOC, loc.id) }.getOrDefault("")
    }
}

/** Content that follows a player's house being built and let go. */
interface HouseListener {
    /** [player]'s house was built or rebuilt around them. */
    fun built(player: Player)

    fun left(player: Player)
}
