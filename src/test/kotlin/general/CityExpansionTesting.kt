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
    private fun cloudhandler(): CloudHandler {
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
        val cloudHandler = CloudHandler(map, mutableListOf(cloud1, cloud2, cloud3, cloud4))
        return cloudHandler
    }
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
        val incident1 = CityExpansionIncident(1, 1, road1.id, cloudhandler())
        val incident2 = CityExpansionIncident(2, 1, road2.id, cloudhandler())
        val incident3 = CityExpansionIncident(3, 1, road3.id, cloudhandler())
        val incident5 = CityExpansionIncident(4, 1, field.id, cloudhandler())
        val incident6 = CityExpansionIncident(5, 1, field2.id, cloudhandler())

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

    /*@Test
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

        val cloudHandler = CloudHandler(map, mutableListOf(cloud1, cloud2, cloud3, cloud4))

        val incident0 = CityExpansionIncident(0, 1, road0.id, cloudHandler)
        val incident1 = CityExpansionIncident(1, 1, road1.id, cloudHandler)
        val incident2 = CityExpansionIncident(2, 1, road2.id, cloudHandler)
        val incident3 = CityExpansionIncident(3, 1, field0.id, cloudHandler)
        val incident4 = CityExpansionIncident(4, 1, field1.id, cloudHandler)

        cloudHandler.setMaxCloudId(4)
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
        assert(cloudHandler.isEmpty())
    }*/

    @Test
    fun expansionOnPlantation() {
        val plantation = Tile(10, Coordinate(5, 5), TileType.PLANTATION, null, Direction.EAST)
        val map = tileMapOf(plantation)
        val incident = CityExpansionIncident(10, 2, plantation.id, cloudhandler())
        incident.execute(map, 2)
        assert(map.getTileById(plantation.id)?.type == TileType.VILLAGE)
    }

    @Test
    fun expansionOnForest() {
        val forest = Tile(11, Coordinate(6, 6), TileType.FOREST, null, Direction.WEST)
        val map = tileMapOf(forest)
        val incident = CityExpansionIncident(11, 3, forest.id, cloudhandler())
        incident.execute(map, 3)
        assert(map.getTileById(forest.id)?.type == TileType.VILLAGE)
    }

    @Test
    fun expansionWithDifferentOwner() {
        val road = road(12, 7, 7, 99, Direction.NORTH)
        val map = tileMapOf(road)
        val incident = CityExpansionIncident(12, 99, road.id, cloudhandler())
        incident.execute(map, 99)
        assert(map.getTileById(road.id)?.type == TileType.VILLAGE)
    }

    @Test
    fun expansionWithDifferentCloudDuration() {
        val road = road(13, 8, 8, null, Direction.SOUTH)
        val map = tileMapOf(road)
        val cloud = Cloud(13, road.id, 1000, 20, 10)
        val cloudHandler = CloudHandler(map, mutableListOf(cloud))
        cloudHandler.setMaxCloudId(13)
        val incident = CityExpansionIncident(13, 1, road.id, cloudhandler())
        incident.execute(map, 1)
        assert(map.getTileById(road.id)?.type == TileType.VILLAGE)
    }

    @Test
    fun expansionWithDifferentCloudIntensity() {
        val road = road(14, 9, 9, null, Direction.EAST)
        val map = tileMapOf(road)
        val cloud = Cloud(14, road.id, 2000, 5, 50)
        val cloudHandler = CloudHandler(map, mutableListOf(cloud))
        cloudHandler.setMaxCloudId(14)
        val incident = CityExpansionIncident(14, 1, road.id, cloudhandler())
        incident.execute(map, 1)
        assert(map.getTileById(road.id)?.type == TileType.VILLAGE)
    }

    @Test
    fun expansionOnTileWithNoOwner() {
        val field = field(15, 10, 10, null, Direction.WEST)
        val map = tileMapOf(field)
        val incident = CityExpansionIncident(15, 1, field.id, cloudhandler())
        incident.execute(map, 1)
        assert(map.getTileById(field.id)?.type == TileType.VILLAGE)
    }

    @Test
    fun expansionOnTileWithDifferentDirection() {
        val road = road(16, 11, 11, null, Direction.NORTH)
        val map = tileMapOf(road)
        val incident = CityExpansionIncident(16, 1, road.id, cloudhandler())
        incident.execute(map, 1)
        assert(map.getTileById(road.id)?.type == TileType.VILLAGE)
    }
}
