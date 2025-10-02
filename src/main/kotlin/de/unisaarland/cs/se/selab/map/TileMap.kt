package de.unisaarland.cs.se.selab.map

/**
 * Represents a  map composed of tiles.
 * Provides functionality for tile navigation, adjacency checks, and path finding.
 * Manages both square and octagonal tile layouts.
 *
 * @property idToTile Maps tile IDs to their corresponding Tile objects
 * @property coordinateToTile Maps coordinates to their corresponding Tile objects
 * @function canReach Checks if a path exists between two tiles for a machine
 * @function isValidStep Determines if a tile can be stepped on based on tile type and ownership
 * @function getNextTileInRange Finds the next tile within range 2 from a list of possible tiles
 * @function getTileIdByCoordinate Gets the tile ID at a given coordinate
 * @function getTileByCoordinate Gets the tile at a given coordinate
 * @function getTileById Gets a tile by its ID
 * @function getCoordinateByTileId Gets the coordinate for a given tile ID
 * @function getTileIdInDirection Gets the ID of an adjacent tile in a specific direction
 * @function getTileIdInDirectionSquare Gets adjacent tile ID for square tiles
 * @function getTileIdInDirectionOctagonal Gets adjacent tile ID for octagonal tiles
 * @function getAdjacentTiles Gets all tiles adjacent to a given tile
 * @function getTileIdsInRadius Gets all tile IDs within a specified radius from a center tile
 */
class TileMap(
    val idToTile: MutableMap<Int, Tile>,
    val coordinateToTile: MutableMap<Coordinate, Tile>
) {

    /**
     * Checks if there is a valid path between two tiles for a machine.
     * @param startingTileId The ID of the starting tile
     * @param targetTileId The ID of the target tile
     * @param withHarvest Whether the machine is in harvest mode
     * @return true if a valid path exists, false otherwise
     */
    fun canReach(startingTileId: Int, targetTileId: Int, withHarvest: Boolean): Boolean {
        // val machineTile = idToTile[startingTileId]
        val machineFarmId = targetTileId.let { idToTile[it]?.ownerId }
        val toVisit = ArrayDeque<Int>()
        val visited = mutableSetOf<Int>()

        // Start search from the starting tile
        toVisit.add(startingTileId)
        visited.add(startingTileId)

        // -- BFS Loop--
        while (toVisit.isNotEmpty()) {
            val currentTileId = toVisit.removeFirst()
            if (currentTileId == targetTileId) {
                return true
            }
            val currentTile = idToTile[currentTileId] ?: continue // Skip if tile not found
            val adjacentTiles = getAdjacentTiles(currentTile)

            for (adjTile in adjacentTiles) {
                if (!visited.contains(adjTile.id) &&
                    machineFarmId != null &&
                    isValidStep(adjTile, machineFarmId, withHarvest)
                ) {
                    visited.add(adjTile.id)
                    toVisit.add(adjTile.id)
                }
            }
        }
        return false
    }

    /**
     * Determines if a tile can be stepped on based on tile type and ownership.
     * @param tile The tile to check
     * @param machineFarmId The farm ID of the machine
     * @param withHarvest Whether the machine is in harvest mode
     */
    fun isValidStep(tile: Tile, machineFarmId: Int?, withHarvest: Boolean): Boolean {
        return when (tile.type) {
            TileType.FOREST -> false
            TileType.ROAD -> true
            TileType.MEADOW -> true
            TileType.VILLAGE -> !withHarvest
            TileType.FARMSTEAD,
            TileType.FIELD,
            TileType.PLANTATION -> tile.ownerId == machineFarmId
        }
    }

    /**
     * Finds the next tile within range 2 from a list of possible tiles.
     * @param centerTileId The starting tile ID
     * @param searchList List of tiles to search from
     * @return The closest tile from the search list or null if none found
     */
    fun getNextTileInRange(centerTileId: Int, searchList: List<Tile>): Tile? {
        if (searchList.isEmpty()) return null

        val searchSet = searchList.map { it.id }.toSet()
        val visited = mutableSetOf<Int>()
        val queue = ArrayDeque<Pair<Int, Int>>() // (tileId, distance)
        val result = mutableListOf<Tile>()

        queue.add(Pair(centerTileId, 0))
        visited.add(centerTileId)

        while (queue.isNotEmpty()) {
            val (currentId, distance) = queue.removeFirst()

            if (distance > 2) continue

            if (currentId in searchSet) {
                result.add(searchList.first { it.id == currentId })
            }
            val currentTile = idToTile[currentId] ?: continue
            val adjacentTiles = getAdjacentTiles(currentTile)

            for (adjTile in adjacentTiles) {
                if (!visited.contains(adjTile.id)) {
                    visited.add(adjTile.id)
                    queue.add(Pair(adjTile.id, distance + 1))
                }
            }
        }
        return result.minByOrNull { it.id }
    }

    /**
     * Gets the tile ID at a given coordinate.
     */
    fun getTileIdByCoordinate(coord: Coordinate): Int? {
        return coordinateToTile[coord]?.id
    }

    /**
     * Gets the tile at a given coordinate.
     */
    fun getTileByCoordinate(coord: Coordinate): Tile? {
        return coordinateToTile[coord]
    }

    /**
     * Gets a tile by its ID.
     */
    fun getTileById(id: Int): Tile? {
        return idToTile[id]
    }

    /**
     * Gets the coordinate for a given tile ID.
     */
   /* fun getCoordinateByTileId(id: Int): Coordinate? {
        // Check if the tile exists
        val tile: Tile = idToTile[id] ?: return null
        return tile.coordinates
    }
*/
    /**
     * Gets the ID of an adjacent tile in a specific direction.
     */
    fun getTileIdInDirection(tileId: Int, direction: Direction): Int? {
        // Handle different logics for square tile and octagonal tile
        val tile: Tile = idToTile[tileId] ?: return null

        // Square tile has odd coordinates
        // Octagonal tile has even coordinates
        if (tile.coordinates.x % 2 != 0 && tile.coordinates.y % 2 != 0) {
            return getTileIdInDirectionSquare(tileId, direction)
        }
        return getTileIdInDirectionOctagonal(tileId, direction)
    }

    /**
     * Gets adjacent tile ID for square tiles.
     */
    fun getTileIdInDirectionSquare(tileId: Int, direction: Direction): Int? {
        val tile: Tile = idToTile[tileId] ?: return null
        val x: Int = tile.coordinates.x
        val y: Int = tile.coordinates.y
        // Direction for square tile are NW, NE, SW, SE
        val newCoord: Coordinate = when (direction) {
            Direction.NORTHWEST -> Coordinate(x - 1, y - 1)
            Direction.NORTHEAST -> Coordinate(x + 1, y - 1)
            Direction.SOUTHWEST -> Coordinate(x - 1, y + 1)
            Direction.SOUTHEAST -> Coordinate(x + 1, y + 1)
            else -> null
        } ?: return null

        return coordinateToTile[newCoord]?.id
    }

    /**
     * Gets adjacent tile ID for octagonal tiles.
     */
    fun getTileIdInDirectionOctagonal(tileId: Int, direction: Direction): Int? {
        val tile: Tile = idToTile[tileId] ?: return null
        val x: Int = tile.coordinates.x
        val y: Int = tile.coordinates.y
        // Direction for octagonal tile are N, E, S, W, NE, SE, SW, NW
        val newCoord: Coordinate = when (direction) {
            Direction.NORTH -> Coordinate(x, y - 2)
            Direction.EAST -> Coordinate(x + 2, y)
            Direction.SOUTH -> Coordinate(x, y + 2)
            Direction.WEST -> Coordinate(x - 2, y)
            Direction.NORTHEAST -> Coordinate(x + 1, y - 1)
            Direction.SOUTHEAST -> Coordinate(x + 1, y + 1)
            Direction.SOUTHWEST -> Coordinate(x - 1, y + 1)
            Direction.NORTHWEST -> Coordinate(x - 1, y - 1)
        }
        return coordinateToTile[newCoord]?.id
    }

    /**
     * Gets all tiles adjacent to a given tile.
     */
    fun getAdjacentTiles(tile: Tile): List<Tile> {
        val adjacentTiles = mutableListOf<Tile>()
        val directions = if (tile.coordinates.x % 2 != 0 && tile.coordinates.y % 2 != 0) {
            // Square tile
            listOf(
                Direction.NORTHWEST,
                Direction.NORTHEAST,
                Direction.SOUTHWEST,
                Direction.SOUTHEAST
            )
        } else {
            // Octagonal tile
            listOf(
                Direction.NORTH,
                Direction.EAST,
                Direction.SOUTH,
                Direction.WEST,
                Direction.NORTHEAST,
                Direction.SOUTHEAST,
                Direction.SOUTHWEST,
                Direction.NORTHWEST
            )
        }

        for (direction in directions) {
            val adjacentTileId = getTileIdInDirection(tile.id, direction)
            if (adjacentTileId != null) {
                val adjacentTile = idToTile[adjacentTileId]
                if (adjacentTile != null) {
                    adjacentTiles.add(adjacentTile)
                }
            }
        }
        return adjacentTiles
    }

    /**
     * Gets all tile IDs within a specified radius from a center tile.
     * @param tileId Center tile ID
     * @param radius Search radius
     * @return List of tile IDs within the radius
     */
    fun getTileIdsInRadius(tileId: Int, radius: Int): List<Int> {
        // Radius 0: Just the central tile itself.
        // Radius 1: The central tile plus all tiles directly adjoining it.
        // Radius 2: All the tiles from Radius 1 plus all tiles directly adjoining the Radius 1 tiles
        // (that haven't already been included).
        // ...
        val toVisit = ArrayDeque<Pair<Int, Int>>() // Pair of (tileId, currentRadius)
        val visited = mutableSetOf<Int>()
        val result = mutableListOf<Int>()

        // Start with the center tile
        toVisit.add(Pair(tileId, 0))
        visited.add(tileId)
        result.add(tileId)

        while (toVisit.isNotEmpty()) {
            val (currentTileId, currentRadius) = toVisit.removeFirst()
            if (currentRadius >= radius) continue

            val currentTile = idToTile[currentTileId] ?: continue
            val adjacentTiles = getAdjacentTiles(currentTile)

            adjacentTiles
                .filterNot { visited.contains(it.id) }
                .forEach { adjacentTile ->
                    visited.add(adjacentTile.id)
                    result.add(adjacentTile.id)
                    toVisit.add(Pair(adjacentTile.id, currentRadius + 1))
                }
        }

        return result
    }

    /**
     * Gets the lattice neighbors of a coordinate.
     * Used for radius calculations in getAllTileIdsInRadius.
     */
    private fun latticeNeighbors(coord: Coordinate): List<Coordinate> {
        val (x, y) = coord
        return if (x % 2 != 0 && y % 2 != 0) {
            listOf(
                Coordinate(x - 1, y - 1),
                Coordinate(x + 1, y - 1),
                Coordinate(x - 1, y + 1),
                Coordinate(x + 1, y + 1)
            )
        } else {
            listOf(
                Coordinate(x, y - 2),
                Coordinate(x + 2, y),
                Coordinate(x, y + 2),
                Coordinate(x - 2, y),
                Coordinate(x + 1, y - 1),
                Coordinate(x + 1, y + 1),
                Coordinate(x - 1, y + 1),
                Coordinate(x - 1, y - 1)
            )
        }
    }

    /**
     * Gets all tile IDs within a specified lattice radius from a center tile,
     * ignoring map connectivity (holes won’t block the search).
     */
    fun getAllTileIdsInRadius(tileId: Int, radius: Int): List<Int> {
        val start = idToTile[tileId] ?: return emptyList()

        val visited = mutableSetOf<Coordinate>()
        val queue = ArrayDeque<Pair<Coordinate, Int>>()
        val coordsInRadius = mutableSetOf<Coordinate>()

        val startCoord = start.coordinates
        visited.add(startCoord)
        queue.add(startCoord to 0)
        coordsInRadius.add(startCoord)

        while (queue.isNotEmpty()) {
            val (cur, dist) = queue.removeFirst()
            if (dist >= radius) continue

            for (nbr in latticeNeighbors(cur)) {
                if (visited.add(nbr)) {
                    queue.add(nbr to dist + 1)
                    coordsInRadius.add(nbr)
                }
            }
        }

        // Keep only coordinates that actually have a tile in the map
        return coordsInRadius.mapNotNull { coordinateToTile[it]?.id }
            .distinct()
            .sorted()
    }
}
