package de.unisaarland.cs.se.selab.parser

import com.github.erosb.jsonsKema.FormatValidationPolicy
import com.github.erosb.jsonsKema.JsonParser
import com.github.erosb.jsonsKema.SchemaLoader
import com.github.erosb.jsonsKema.ValidationFailure
import com.github.erosb.jsonsKema.Validator
import com.github.erosb.jsonsKema.ValidatorConfig
import de.unisaarland.cs.se.selab.map.Coordinate
import de.unisaarland.cs.se.selab.map.Direction
import de.unisaarland.cs.se.selab.map.Plantable
import de.unisaarland.cs.se.selab.map.PlantableState
import de.unisaarland.cs.se.selab.map.Tile
import de.unisaarland.cs.se.selab.map.TileMap
import de.unisaarland.cs.se.selab.map.TileType
import de.unisaarland.cs.se.selab.plant.FieldPlantType
import de.unisaarland.cs.se.selab.plant.PlantType
import de.unisaarland.cs.se.selab.plant.PlantationPlant
import de.unisaarland.cs.se.selab.plant.PlantationPlantType
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.absoluteValue

/**
 * Parser for the entire map, including all tiles.
 */
class MapParser {

    /**
     * Parses a JSON string representing the map into a TileMap object.
     * @param jsonString The JSON string containing the map data
     * @return Result containing the TileMap, or an error if parsing fails
     */
    fun parseMap(
        jsonString: String
    ): Result<TileMap> {
        val mapSchemaPath = "classpath://schema/map.schema"
        val mapValidation = validateJsonAgainstSchema(jsonString, mapSchemaPath)
        if (mapValidation != null) {
            return Result.failure(ParsingException(mapValidation.message))
        }
        val mapJson = JSONObject(jsonString)
        val tilesJsonArray = mapJson.getJSONArray("tiles")

        val tiles = parseTiles(tilesJsonArray).getOrElse { return Result.failure(it) }
        return Result.success(TileMap(tiles.first, tiles.second))
    }

    /**
     * Parses a JSON array of tiles into a map of tile IDs to Tile objects and a map of coordinates to Tile objects.
     * @param tilesJsonArray The JSON array containing tile data
     * @return Result containing a pair of maps (ID to Tile, Coordinate to Tile), or an error if parsing fails
     */
    private fun parseTiles(
        tilesJsonArray: JSONArray
    ): Result<Pair<MutableMap<Int, Tile>, MutableMap<Coordinate, Tile>>> {
        val idTileMap = mutableMapOf<Int, Tile>()
        val coordinateMap = mutableMapOf<Coordinate, Tile>()
        tilesJsonArray.forEach { tileJson ->
            if (tileJson is JSONObject) {
                val tileResult = validateAndCreateTile(tileJson)
                if (tileResult.isFailure) return Result.failure(tileResult.exceptionOrNull()!!)
                val tile = tileResult.getOrNull()!!
                if (tile.id in idTileMap.keys) {
                    return Result.failure(ValidationException("Duplicate tile id ${tile.id}"))
                }
                if (tile.coordinates in coordinateMap.keys) {
                    return Result.failure(ValidationException("Duplicate tile coordinate ${tile.coordinates}"))
                }
                idTileMap[tile.id] = tile
                coordinateMap[tile.coordinates] = tile
            } else {
                return Result.failure(ParsingException("Invalid tile format"))
            }
        }
        return Result.success(Pair(idTileMap, coordinateMap))
    }

    /** * Validates a tile JSON object and creates a Tile or Plantable object.
     * @param tileJson The JSON object representing the tile
     * @return Result containing the created Tile or Plantable, or an error if validation fails
     */
    private fun validateAndCreateTile(
        tileJson: JSONObject
    ): Result<Tile> {
        val tileSchemaPath = "classpath://schema/tile.schema"
        val tileValidation = validateJsonAgainstSchema(tileJson, tileSchemaPath)
        if (tileValidation != null) {
            return Result.failure(ParsingException(tileValidation.message))
        }
        return createTile(tileJson)
    }

    /** * Creates a Tile or Plantable object from a validated tile JSON object.
     * @param tileJson The JSON object representing the tile
     * @return Result containing the created Tile or Plantable
     */
    private fun createTile(
        tileJson: JSONObject
    ): Result<Tile> {
        val coordResult = validateAndCreateCoordinates(tileJson.getJSONObject("coordinates"))
        if (coordResult.isFailure) return Result.failure(coordResult.exceptionOrNull()!!)
        val coord = coordResult.getOrNull()!!
        val airflow = tileJson.optBoolean("airflow")
        val dir: Direction? = if (airflow) {
            Direction.createDirection(tileJson.getString("direction"))
        } else {
            null
        }
        val farm = if (tileJson.has("farm")) tileJson.getInt("farm") else null
        val type = TileType.valueOf(tileJson.getString("category"))
        val locCatDirResult = validateLocationCategoryAndDirection(coord, type, dir)
        if (locCatDirResult.isFailure) return Result.failure(locCatDirResult.exceptionOrNull()!!)
        return when (type) {
            TileType.FIELD, TileType.PLANTATION -> createPlantableTile(tileJson, coord, type, farm, dir)
            else -> createBasicTile(tileJson, coord, type, farm, dir)
        }
    }

    private fun createPlantableTile(
        tileJson: JSONObject,
        coord: Coordinate,
        type: TileType,
        farm: Int?,
        dir: Direction?
    ): Result<Tile> {
        val plants = getPlants(tileJson, type)
        val growingPlant = getGrowingPlant(tileJson, type)
        val state = getPlantableState(type)
        return Result.success(
            Plantable(
                tileJson.getInt("id"),
                coord,
                type,
                farm,
                dir,
                state,
                plants,
                tileJson.optInt("capacity"),
                growingPlant
            )
        )
    }

    private fun createBasicTile(
        tileJson: JSONObject,
        coord: Coordinate,
        type: TileType,
        farm: Int?,
        dir: Direction?
    ): Result<Tile> {
        return Result.success(
            Tile(
                tileJson.getInt("id"),
                coord,
                type,
                farm,
                dir,
                tileJson.optBoolean("shed")
            )
        )
    }

    private fun getPlants(
        tileJson: JSONObject,
        type: TileType
    ): List<PlantType> {
        return when (type) {
            TileType.FIELD -> tileJson.getJSONArray("possiblePlants").let { arr ->
                (0 until arr.length()).map { FieldPlantType.valueOf(arr.getString(it)) }
            }
            TileType.PLANTATION -> listOf(PlantationPlantType.valueOf(tileJson.getString("plant")))
            else -> emptyList()
        }
    }

    private fun getGrowingPlant(
        tileJson: JSONObject,
        type: TileType
    ): PlantationPlant? {
        return when (type) {
            TileType.FIELD -> null
            TileType.PLANTATION -> PlantationPlant(PlantationPlantType.valueOf(tileJson.getString("plant")))
            else -> null
        }
    }

    private fun getPlantableState(
        type: TileType
    ): PlantableState {
        return when (type) {
            TileType.FIELD -> PlantableState.EMPTY
            TileType.PLANTATION -> PlantableState.GROWING
            else -> PlantableState.EMPTY
        }
    }

    /** * Validates and creates a Coordinate object from a JSON object.
     * @param coordJson The JSON object representing the coordinates
     * @return The created Coordinate object
     * @throws ValidationException if the coordinates are not both even or both odd
     */
    private fun validateAndCreateCoordinates(
        coordJson: JSONObject
    ): Result<Coordinate> {
        val x = coordJson.getInt("x")
        val y = coordJson.getInt("y")
        return if (x.absoluteValue % 2 != y.absoluteValue % 2) {
            Result.failure(ValidationException("Coordinates must be both even (octagonal) or both odd (square)"))
        } else {
            Result.success(Coordinate(x, y))
        }
    }

    /** * Validates the location, category, and direction of a tile based on its coordinates.
     * @param coord The coordinates of the tile
     * @param type The type of the tile
     * @param dir The direction of airflow, if applicable
     * @throws ValidationException if the tile's shape does not match its type or if the direction is invalid
     */
    private fun validateLocationCategoryAndDirection(
        coord: Coordinate,
        type: TileType,
        dir: Direction?
    ): Result<Unit> {
        val x = coord.x
        val y = coord.y
        val shapeSquare = "SQUARE"
        val shapeOctagonal = "OCTAGONAL"
        val shape = if (x.absoluteValue % 2 == 0) shapeOctagonal else shapeSquare
        if (shape == shapeSquare && dir != null) {
            val allowedDirectionsforSquare =
                setOf(Direction.SOUTHEAST, Direction.SOUTHWEST, Direction.NORTHEAST, Direction.NORTHWEST)
            if (dir !in allowedDirectionsforSquare) {
                return Result.failure(ValidationException("Invalid direction $dir for tile at ($x,$y)"))
            }
        }
        when (type) {
            TileType.FARMSTEAD, TileType.MEADOW -> {
                if (shape != shapeSquare) {
                    return Result.failure(
                        ValidationException(
                            "$type must be square (odd/odd coordinates)"
                        )
                    )
                }
            }
            TileType.FIELD, TileType.PLANTATION -> {
                if (shape != shapeOctagonal) {
                    return Result.failure(
                        ValidationException(
                            "$type must be octagonal (even/even coordinates)"
                        )
                    )
                }
            }
            else -> {}
        }
        return Result.success(Unit)
    }

    private fun validateJsonAgainstSchema(
        json: Any,
        schemaPath: String
    ): ValidationFailure? {
        val schema = SchemaLoader.forURL(schemaPath).load()
        val jsonValue = JsonParser(json.toString()).parse()
        val validator = Validator.create(schema, ValidatorConfig(FormatValidationPolicy.ALWAYS))
        return validator.validate(jsonValue)
    }
}
