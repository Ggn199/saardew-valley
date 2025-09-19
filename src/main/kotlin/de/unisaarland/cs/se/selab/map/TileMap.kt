package de.unisaarland.cs.se.selab.map

import kotlin.collections.get


class TileMap(
    val idToTile: Map<Int, Tile>,
    val coordinateToTile: Map<Coordinate, Tile>
) {
    fun canReach(startingTileId: Int, targetTileId: Int, withHarvest: Boolean): Boolean {
        val machineTile = idToTile[startingTileId]
        val machineFarmId = machineTile?.ownerId
        val toVisit = ArrayDeque<Int>()
        val visited = mutableSetOf<Int>()

        //Start search from the starting tile
        toVisit.add(startingTileId)
        visited.add(startingTileId)

        // -- BFS Loop--
        while (toVisit.isNotEmpty()) {
            val currentTileId = toVisit.removeFirst()
            if (currentTileId == targetTileId) {
                return true
            }
            val currentTile = idToTile[currentTileId] ?: continue  // Skip if tile not found
            val adjacentTiles = getAdjacentTiles(currentTile)

            for (adjTile in adjacentTiles) {
                if (!visited.contains(adjTile.id)
                    && machineFarmId != null
                    && isValidStep(adjTile, machineFarmId, withHarvest)
                ) {
                    visited.add(adjTile.id)
                    toVisit.add(adjTile.id)
                }
            }
        }
        return false
    }

    fun isValidStep(tile: Tile, machineFarmId: Int, withHarvest: Boolean): Boolean {
        var ret: Boolean = false
        ret = when(tile.type) {
            TileType.FOREST -> false
            TileType.ROAD -> true
            TileType.MEADOW -> true
            TileType.VILLAGE -> !withHarvest
            TileType.FARMSTEAD,
            TileType.FIELD,
            TileType.PLANTATION -> tile.ownerId  == machineFarmId
        }
        return ret
    }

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

    fun getTileIdByCoordinate(coord: Coordinate): Int? {
        return coordinateToTile[coord]?.id
    }

    fun getTileByCoordinate(coord: Coordinate): Tile? {
        return coordinateToTile[coord]
    }

    fun getTileById(id: Int): Tile? {
        return idToTile[id]
    }

    fun getCoordinateByTileId(id: Int): Coordinate?{
        // Check if the tile exists
        val tile : Tile = idToTile[id] ?: return null
        return tile.coordinates
    }

    fun getTileIdInDirection(tileId: Int, direction: Direction): Int? {
        // Handle different logics for square tile and octagonal tile
        val tile: Tile = idToTile[tileId] ?: return null

        //Square tile has odd coordinates
        //Octagonal tile has even coordinates
        if (tile.coordinates.x % 2 != 0 && tile.coordinates.y % 2 != 0) {
            return getTileIdInDirectionSquare(tileId, direction)
        }
        return getTileIdInDirectionOctagonal(tileId, direction)
    }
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

    fun getTileIdsInRadius(tileId: Int, radius: Int): List<Int> {
        //Radius 0: Just the central tile itself.
        //Radius 1: The central tile plus all tiles directly adjoining it.
        //Radius 2: All the tiles from Radius 1 plus all tiles directly adjoining the Radius 1 tiles
        //(that haven't already been included).
        //...
        val toVisit = ArrayDeque<Pair<Int, Int>>() // Pair of (tileId, currentRadius)
        val visited = mutableSetOf<Int>()
        val result = mutableListOf<Int>()

        //Start with the center tile
        toVisit.add(Pair(tileId, 0))
        visited.add(tileId)
        result.add(tileId)

        while (toVisit.isNotEmpty()) {
            val (currentTileId, currentRadius) = toVisit.removeFirst()
            if (currentRadius < radius) {
                val currentTile = idToTile[currentTileId]
                if (currentTile != null) {
                    val adjacentTiles = getAdjacentTiles(currentTile)
                    for (adjacentTile in adjacentTiles) {
                        if (!visited.contains(adjacentTile.id)) {
                            visited.add(adjacentTile.id)
                            result.add(adjacentTile.id)
                            toVisit.add(Pair(adjacentTile.id, currentRadius + 1))
                        }
                    }
                }
            }
        }
        return result
    }
}
