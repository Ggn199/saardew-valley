package general

import de.unisaarland.cs.se.selab.map.Coordinate
import de.unisaarland.cs.se.selab.map.Direction
import de.unisaarland.cs.se.selab.map.Tile
import de.unisaarland.cs.se.selab.map.TileMap
import de.unisaarland.cs.se.selab.map.TileType
import de.unisaarland.cs.se.selab.parser.MapParser
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

class CityExpansion {
    // small helpers

    private fun road(id: Int, x: Int, y: Int, owner: Int? = null) =
        Tile(id = id, coordinates = Coordinate(x, y), type = TileType.ROAD, ownerId = owner)

    private fun field(id: Int, x: Int, y: Int, owner: Int? = null) =
        Tile(id = id, coordinates = Coordinate(x, y), type = TileType.FIELD, ownerId = owner)

    private fun plantation(id: Int, x: Int, y: Int, owner: Int? = null) =
        Tile(id = id, coordinates = Coordinate(x, y), type = TileType.PLANTATION, ownerId = owner)

    private fun meadow(id: Int, x: Int, y: Int, owner: Int? = null) =
        Tile(id = id, coordinates = Coordinate(x, y), type = TileType.MEADOW, ownerId = owner)

    private fun village(id: Int, x: Int, y: Int, owner: Int? = null) =
        Tile(id = id, coordinates = Coordinate(x, y), type = TileType.VILLAGE, ownerId = owner)

    private fun forest(id: Int, x: Int, y: Int, owner: Int? = null) =
        Tile(id = id, coordinates = Coordinate(x, y), type = TileType.FOREST, ownerId = owner)

    private fun tileMapOf(vararg tiles: Tile): TileMap {
        val idTo = tiles.associateBy { it.id }
        val coordTo = tiles.associateBy { it.coordinates }
        return TileMap(idTo.toMutableMap(), coordTo.toMutableMap())
    }

}