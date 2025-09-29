package general

import de.unisaarland.cs.se.selab.Cloud
import de.unisaarland.cs.se.selab.CloudHandler
import de.unisaarland.cs.se.selab.incidents.CityExpansionIncident
import de.unisaarland.cs.se.selab.map.Coordinate
import de.unisaarland.cs.se.selab.map.Direction
import de.unisaarland.cs.se.selab.map.Plantable
import de.unisaarland.cs.se.selab.map.PlantableState
import de.unisaarland.cs.se.selab.map.Tile
import de.unisaarland.cs.se.selab.map.TileMap
import de.unisaarland.cs.se.selab.map.TileType
import org.junit.jupiter.api.Test

class CityExpansionTesting {
    // small helpers

    private fun road(id: Int, x: Int, y: Int, owner: Int? = null, direction: Direction?) =
        Tile(id = id, coordinates = Coordinate(x, y), type = TileType.ROAD, ownerId = owner, direction)

    private fun field(id: Int, x: Int, y: Int, owner: Int? = null, direction: Direction?) =
        Plantable(
            id = id, coordinates = Coordinate(x, y), type = TileType.FIELD, ownerId = owner, direction,
            PlantableState.EMPTY, emptyList(), 500, null
        )

    /*private fun plantation(id: Int, x: Int, y: Int, owner: Int? = null) =
        Tile(id = id, coordinates = Coordinate(x, y), type = TileType.PLANTATION, ownerId = owner)

    private fun village(id: Int, x: Int, y: Int, owner: Int? = null) =
        Tile(id = id, coordinates = Coordinate(x, y), type = TileType.VILLAGE, ownerId = owner)

    private fun forest(id: Int, x: Int, y: Int, owner: Int? = null) =
        Tile(id = id, coordinates = Coordinate(x, y), type = TileType.FOREST, ownerId = owner)
    */
    private fun tileMapOf(vararg tiles: Tile): TileMap {
        val idTo = tiles.associateBy { it.id }
        val coordTo = tiles.associateBy { it.coordinates }
        return TileMap(idTo.toMutableMap(), coordTo.toMutableMap())
    }

    @Test
    fun multipleRoad() {
        val road1 = road(1, 8, 2, null, null)
        val road2 = road(2, 8, 4, null, null)
        val road3 = road(3, 8, 6, null, null)
        val field = field(4, 2, 2, null, null)
        val field2 = field(5, 4, 4, null, null)
        val map = tileMapOf(road1, road2, road3)
        // Create city expansion incident at road at road 1, 2, 3
        val incident1 = CityExpansionIncident(1, 1, road1.id)
        val incident2 = CityExpansionIncident(2, 1, road2.id)
        val incident3 = CityExpansionIncident(3, 1, road3.id)
        val incident5 = CityExpansionIncident(4, 1, field.id)
        val incident6 = CityExpansionIncident(5, 1, field2.id)

        incident1.execute(map, 1)
        incident2.execute(map, 1)
        incident3.execute(map, 1)
        incident5.execute(map, 1)
        incident6.execute(map, 1)
        // Check that all roads are now villages
        assert(map.getTileById(road1.id)?.type == TileType.VILLAGE)
        assert(map.getTileById(road2.id)?.type == TileType.VILLAGE)
        assert(map.getTileById(road3.id)?.type == TileType.VILLAGE)
    }

    @Test
    fun withCloud() {
        val road0 = road(0, 8, 0, null, Direction.SOUTH)
        val road1 = road(1, 8, 2, null, Direction.SOUTH)
        val road2 = road(2, 8, 4, null, Direction.SOUTH)
        val field0 = field(3, 8, 6, 1, Direction.NORTH)
        val field1 = field(4, 8, 8, owner = 1, Direction.NORTH)
        val field2 = field(5, 10, 6, owner = 1, Direction.WEST)
        val map = tileMapOf(road0, road1, road2, field0, field1, field2)

        val cloud1 = Cloud(1, road0.id, 1000, 5, 10)
        val cloud2 = Cloud(2, road1.id, 1000, 5, 10)
        val cloud3 = Cloud(3, field2.id, 1000, 5, 10)
        val cloud4 = Cloud(4, field0.id, 1000, 5, 10)

        val incident0 = CityExpansionIncident(0, 1, road0.id)
        val incident1 = CityExpansionIncident(1, 1, road1.id)
        val incident2 = CityExpansionIncident(2, 1, road2.id)
        val incident3 = CityExpansionIncident(3, 1, field0.id)
        val incident4 = CityExpansionIncident(4, 1, field1.id)

        val cloudHandler = CloudHandler(map, mutableListOf(cloud1, cloud2, cloud3, cloud4))

        incident0.execute(map, 1)
        incident1.execute(map, 1)
        incident2.execute(map, 1)
        incident3.execute(map, 1)
        incident4.execute(map, 1)

        assert(map.getTileById(road0.id)?.type == TileType.VILLAGE)
        assert(map.getTileById(road1.id)?.type == TileType.VILLAGE)
        assert(map.getTileById(road2.id)?.type == TileType.VILLAGE)
        assert(map.getTileById(field0.id)?.type == TileType.VILLAGE)
        assert(map.getTileById(field1.id)?.type == TileType.VILLAGE)

        cloudHandler.moveClouds()
        // assert(cloudHandler.isEmpty())
    }
}
