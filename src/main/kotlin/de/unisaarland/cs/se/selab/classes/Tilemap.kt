package de.unisaarland.cs.se.selab.classes

data class TileMap(
    val idToTile: Map<Int, Tile>,
    val coordinateToTile: Map<Coordinate, Tile>
) {
    fun canReach(startingTileId: Int, targetTileId: Int, withHarvest: Boolean): Boolean {
        TODO("Not yet implemented")
        return false
    }

    fun getNextTileInRange(centerTileId: Int, searchList: List<Tile>): Tile? {
        TODO("Not yet implemented")
        return null
    }

    fun getTileIdByCoordinate(coord: Coordinate): Int? {
        TODO("Not yet implemented")
    }

    fun getTileByCoordinate(coord: Coordinate): Tile? {
        TODO("Not yet implemented")
    }

    fun getTileById(id: Int): Tile? {
        TODO("Not yet implemented")
    }

    fun getCoordinateByTileId(id: Int): Coordinate?{
        TODO("Not yet implemented")
    }

    fun getTileIdInDirection(tileId: Int, direction: Direction): Int? {
        TODO("Not yet implemented")
        return null
    }

    fun getAdjacentTiles(tile: Tile): List<Tile> {
        TODO("Not yet implemented")
        return emptyList()
    }

    fun getTileIdsInRadius(tileId: Int, radius: Int): List<Int> {
        TODO("Not yet implemented")
        return emptyList()
    }
}
