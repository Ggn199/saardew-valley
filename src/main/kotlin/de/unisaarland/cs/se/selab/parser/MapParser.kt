package de.unisaarland.cs.se.selab.parser

import com.github.erosb.jsonsKema.Schema
import com.github.erosb.jsonsKema.SchemaLoader
import kotlin.math.absoluteValue

import com.github.erosb.jsonsKema.JsonValue

import com.github.erosb.jsonsKema.JsonParser
import com.github.erosb.jsonsKema.ValidationFailure
import com.github.erosb.jsonsKema.Validator
import com.github.erosb.jsonsKema.ValidatorConfig
import com.github.erosb.jsonsKema.FormatValidationPolicy

import org.json.JSONArray
import org.json.JSONObject

import de.unisaarland.cs.se.selab.map.Coordinate
import de.unisaarland.cs.se.selab.map.Tile
import de.unisaarland.cs.se.selab.map.TileMap
import de.unisaarland.cs.se.selab.map.TileType
import de.unisaarland.cs.se.selab.map.Direction
import de.unisaarland.cs.se.selab.map.Plantable
import de.unisaarland.cs.se.selab.map.PlantableState

import de.unisaarland.cs.se.selab.plant.PlantationPlantType
import de.unisaarland.cs.se.selab.plant.FieldPlantType
import de.unisaarland.cs.se.selab.plant.PlantationPlant

import java.nio.file.Files
import java.nio.file.Paths

/**
 * Parser for the entire map, including all tiles.
 */
class MapParser {

    /**
     * Parses a JSON string representing the map into a TileMap object.
     * @param jsonString The JSON string containing the map data
     * @return Result containing the TileMap, or an error if parsing fails
     */
    fun parseMap(jsonString: String): Result<TileMap> {
        val mapSchemaPath = "src/main/resources/schema/map.schema"
        val schemaContent = Files.readString(Paths.get(mapSchemaPath))
        val mapSchema: Schema = SchemaLoader(schemaContent).load() // THIS LINE IS AN INFINITE LOOP

        val mapJsonValue: JsonValue = JsonParser(jsonString).parse()

        val mapValidator = Validator.create(mapSchema, ValidatorConfig(FormatValidationPolicy.ALWAYS))
        val mapValidation: ValidationFailure? = mapValidator.validate(mapJsonValue)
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
    private fun parseTiles(tilesJsonArray: JSONArray):
            Result<Pair<MutableMap<Int, Tile>, MutableMap<Coordinate, Tile>>> {
        val idTileMap = mutableMapOf<Int, Tile>()
        val coordinateMap = mutableMapOf<Coordinate, Tile>()
        tilesJsonArray.forEach { tileJson ->
            if (tileJson is JSONObject) {
                val tile = validateAndCreateTile(tileJson).getOrElse { return Result.failure(it) }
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
    private fun validateAndCreateTile(tileJson: JSONObject): Result<Tile> {
        val tileSchemaPath = "src/main/resources/schema/tile.schema"
        val tileSchema: Schema = SchemaLoader(tileSchemaPath).load()

        val tileJsonVal: JsonValue = JsonParser(tileJson.toString()).parse()

        val tileValidator = Validator.create(tileSchema, ValidatorConfig(FormatValidationPolicy.ALWAYS))
        val tileValidation: ValidationFailure? = tileValidator.validate(tileJsonVal)
        if (tileValidation != null) {
            return Result.failure(ParsingException(tileValidation.message))
        }
        return createTile(tileJson)
    }

    /** * Creates a Tile or Plantable object from a validated tile JSON object.
     * @param tileJson The JSON object representing the tile
     * @return Result containing the created Tile or Plantable
     */
    private fun createTile(tileJson: JSONObject): Result<Tile> {
        val coord = validateAndCreateCoordinates(tileJson.getJSONObject("coordinates"))
        val airflow = tileJson.optBoolean("airflow")
        val dir: Direction? = if (airflow) {
            Direction.createDirection(tileJson.getString("direction"))
        } else {
            null
        }
        val farm = if (tileJson.has("farm")) tileJson.getInt("farm") else null
        val type = TileType.valueOf(tileJson.getString("category"))
        validateLocationCategoryAndDirection(coord, type, dir)
        return if (type == TileType.FIELD || type == TileType.PLANTATION) {
            val plants = when (type) {
                TileType.FIELD -> tileJson.getJSONArray("possiblePlants").let { arr ->
                    (0 until arr.length()).map { FieldPlantType.valueOf(arr.getString(it)) }
                }

                TileType.PLANTATION -> listOf(PlantationPlantType.valueOf(tileJson.getString("plant")))
                else -> listOf()
            }
            val growingPlant = when (type) {
                TileType.FIELD -> null
                TileType.PLANTATION -> PlantationPlant(PlantationPlantType.valueOf(tileJson.getString("plant")))
                else -> null
            }
            val state = when (type) {
                TileType.FIELD -> PlantableState.EMPTY
                TileType.PLANTATION -> PlantableState.GROWING
                else -> PlantableState.EMPTY
            }
            Result.success(
                Plantable(
                    tileJson.getInt("id"),
                    coord,
                    type,
                    farm,
                    airflow,
                    dir,
                    state,
                    growingPlant,
                    plants,
                    null,
                    tileJson.optInt("capacity"),
                    tileJson.optInt("capacity")
                )
            )
        } else {
            Result.success(
                Tile(
                    tileJson.getInt("id"),
                    coord,
                    type,
                    farm,
                    airflow,
                    dir,
                    tileJson.optBoolean("shed")
                )
            )
        }

    }

    /** * Validates and creates a Coordinate object from a JSON object.
     * @param coordJson The JSON object representing the coordinates
     * @return The created Coordinate object
     * @throws ValidationException if the coordinates are not both even or both odd
     */
    private fun validateAndCreateCoordinates(coordJson: JSONObject): Coordinate {
        val x = coordJson.getInt("x")
        val y = coordJson.getInt("y")
        if (x.absoluteValue % 2 != y.absoluteValue % 2) {
            throw ValidationException("Coordinates must be both even (octagonal) or both odd (square)")
        }
        return Coordinate(x, y)
    }

    /** * Validates the location, category, and direction of a tile based on its coordinates.
     * @param coord The coordinates of the tile
     * @param type The type of the tile
     * @param dir The direction of airflow, if applicable
     * @throws ValidationException if the tile's shape does not match its type or if the direction is invalid
     */
    private fun validateLocationCategoryAndDirection(coord: Coordinate, type: TileType, dir: Direction?) {
        val x = coord.x
        val y = coord.y
        val shapeSquare = "SQUARE"
        val shapeOctagonal = "OCTAGONAL"

        // Determine tile shape based on coordinates
        val shape = if (x.absoluteValue % 2 == 0) {
            shapeOctagonal
        } else {
            shapeSquare
        }

        // Validate direction based on tile shape
        if (shape == shapeSquare && dir != null) {
            val allowedDirectionsforSquare =
                setOf(Direction.SOUTHEAST, Direction.SOUTHWEST, Direction.NORTHEAST, Direction.NORTHWEST)
            if (dir !in allowedDirectionsforSquare) {
                throw ValidationException("Invalid direction $dir for tile at ($x,$y)")
            }
        }

        when (type) {
            TileType.FARMSTEAD, TileType.MEADOW -> {
                if (shape != shapeSquare) throw ValidationException("$type must be square (odd/odd coordinates)")
            }

            TileType.FIELD, TileType.PLANTATION -> {
                if (shape != shapeOctagonal) throw
                ValidationException("$type must be octagonal (even/even coordinates)")
            }

            else -> {/* no specific shape requirement */
            }
        }
    }
}