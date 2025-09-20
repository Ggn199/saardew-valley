package de.unisaarland.cs.se.selab.parser

import com.github.erosb.jsonsKema.Schema
import com.github.erosb.jsonsKema.SchemaLoader
import kotlin.math.absoluteValue

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.decodeFromJsonElement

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
import de.unisaarland.cs.se.selab.plant.Plant
import org.gradle.internal.impldep.org.jsoup.helper.ValidationException
import org.yaml.snakeyaml.util.Tuple


class MapParserSkema {

    fun parseMap(jsonString: String): Result<TileMap> {
        val mapSchemaPath: String = "src/main/resources/schema/map.schema"
        val mapSchema: Schema = SchemaLoader(mapSchemaPath).load()

        val mapJsonInstance: JsonValue = JsonParser(jsonString).parse()

        val mapValidator = Validator.create(mapSchema, ValidatorConfig(FormatValidationPolicy.ALWAYS))

        val failure: ValidationFailure? = mapValidator.validate(mapJsonInstance)
        if (failure != null) {
            return Result.failure(ParsingException(failure.message))
        }

        val mapJson = JSONObject(jsonString)
        val tilesJsonArray = mapJson.getJSONArray("tiles")

        val tiles = parseTiles(tilesJsonArray).getOrElse { return Result.failure(it) }
        return Result.success(TileMap(tiles))
    }

    /* Parses tiles from a JSONArray and returns two maps:
     * 1. Map of tile IDs to Tile objects
     * 2. Map of Coordinates to Tile objects
     */
    private fun parseTiles(tilesJsonArray: JSONArray): Result<Pair<MutableMap<Int, Tile>, MutableMap<Coordinate, Tile>>> {
        val idTileMap = mutableMapOf<Int, Tile>()
        val coordinateMap = mutableMapOf<Coordinate, Tile>()
        tilesJsonArray.forEach {tileJson ->
            if (tileJson is JSONObject) {
                val tile = validateAndCreateTile(tileJson).getOrElse { return Result.failure(it) }
                idTileMap[tile.id] = tile
                coordinateMap[tile.coordinates] = tile
            } else {
                return Result.failure(ParsingException("Invalid tile format"))
            }
        }
        return Result.success(Pair(idTileMap, coordinateMap))
    }

private fun validateAndCreateTile(tileJson: JSONObject): Result<Tile> {
    validateParameters(dto)
    validateLocationAndCategory(dto)
    val tileSchemaPath: String = "src/main/resources/schema/tile.schema"
    val tileSchema: Schema = SchemaLoader(tileSchemaPath).load()

    val tileValidator = Validator.create(tileSchema, ValidatorConfig(FormatValidationPolicy.ALWAYS))
    val tileJsonVal : JsonValue = JsonParser(tileJson.toString()).parse()
    val failure: ValidationFailure? = tileValidator.validate(tileJsonVal)
    if (failure != null) {
        return Result.failure(ParsingException(failure.message))
    }

    val coord = Coordinate(tileJson.getJSONObject("coordinates").getInt("x"), tileJson.getJSONObject("coordinates").getInt("y"))
    val type = TileType.valueOf(tileJson.getString("category"))
    val dir: Direction = if (tileJson.getBoolean("airflow"){
        Direction.createDirection(tileJson.getString("direction").toInt())
    } else {
        null
    }

    if (tile.id in idTileMap.keys) {
        return Result.failure(ValidationException("Duplicate tile id ${tile.id}"))
    }
    if (tile.coordinates in coordinateMap.keys) {
        return Result.failure(ValidationException("Duplicate tile coordinate ${tile.coordinates}"))
    }

    return if (type == TileType.FIELD || type == TileType.PLANTATION) {
        val plants = when (type) {
            TileType.FIELD -> dto.possiblePlants.map { FieldPlantType.valueOf(it) }
            TileType.PLANTATION -> listOf(dto.plant)
            else -> null
        }
        val growingPlant = when (type) {
            TileType.FIELD -> null
            TileType.PLANTATION -> PlantationPlant(PlantationPlantType.valueOf(dto.plant))
            else -> null
        }
        val state = when (type) {
            TileType.FIELD -> PlantableState.EMPTY
            TileType.PLANTATION -> PlantableState.GROWING
            else -> null
        }

        Plantable(
            dto.id,
            coord,
            type,
            dto.farm,
            dto.airflow,
            dir,
            dto.capacity,
            plants,
            dto.shed,
            state,
            growingPlant
        )
    } else {
        Tile(dto.id, type, coord, dir, dto.airflow, dto.farm, dto.shed)
    }
}

}


class MapParser {

    fun parse(jsonString: String): TileMap {
        val json = Json { ignoreUnknownKeys = true }
        val root = json.decodeFromString<JsonObject>(jsonString)
        val tileDTOs = root["tiles"]?.jsonArray?.map {
            json.decodeFromJsonElement<TileDTO>(it)
        } ?: throw IllegalArgumentException("Missing 'tiles' array in JSON")

        val tiles = parseTiles(tileDTOs)
        return TileMap(tiles)
    }

    private fun parseTiles(tileDTOs: List<TileDTO>): List<Tile> {
        val tiles = mutableListOf<Tile>()
        for (dto in tileDTOs) {
            try {
                val tile = validateAndCreateTile(dto)
                tiles.add(tile)
            } catch (e: Exception) {
                println("Tile ${dto.id} skipped: ${e.message}")
            }
        }
        return tiles
    }

    private fun validateAndCreateTile(dto: TileDTO): Tile {
        validateParameters(dto)
        validateLocationAndCategory(dto)

        val coord = Coordinate(dto.coordinates.x, dto.coordinates.y)
        val type = TileType.valueOf(dto.category)
        val dir: Direction? = dto.direction?.let {Direction.createDirection(it.toInt())}

        return if (type == TileType.FIELD || type == TileType.PLANTATION) {
            val plants = when (type) {
                TileType.FIELD -> dto.possiblePlants.map { FieldPlantType.valueOf(it) }
                TileType.PLANTATION -> listOf(dto.plant)
                else -> null
            }
            val growingPlant = when (type) {
                TileType.FIELD -> null
                TileType.PLANTATION -> PlantationPlant(PlantationPlantType.valueOf(dto.plant))
                else -> null
            }
            val state = when (type) {
                TileType.FIELD -> PlantableState.EMPTY
                TileType.PLANTATION -> PlantableState.GROWING
                else -> null
            }

            Plantable(
                dto.id,
                coord,
                type,
                dto.farm,
                dto.airflow,
                dir,
                dto.capacity,
                plants,
                dto.shed,
                state,
                growingPlant
            )
        } else {
            Tile(dto.id, type, coord, dir, dto.airflow, dto.farm, dto.shed)
        }
    }

    private fun validateParameters(dto: TileDTO) {
        if (dto.id < 0) throw IllegalArgumentException("Invalid 'id'")
        val x = dto.coordinates.x
        val y = dto.coordinates.y
        if (!((x.absoluteValue % 2 == 0 && y.absoluteValue % 2 == 0) ||
               (x.absoluteValue % 2 == 1 && y.absoluteValue % 2 == 1))) {
            throw IllegalArgumentException("Coordinates must be both even (octagonal) or both odd (square)")
        }
        val validCategories = TileType.entries.map { it.name }
        if (dto.category !in validCategories) {
            throw IllegalArgumentException("Invalid category '${dto.category}'")
        }
    }

    private fun validateLocationAndCategory(dto: TileDTO) {
        val type = TileType.valueOf(dto.category)
        val x = dto.coordinates.x
        val y = dto.coordinates.y

        // Determine tile shape based on coordinates
        val shape = if (x.absoluteValue % 2 == 0) { "OCTAGONAL" } else { "SQUARE" }

        // Validate direction based on tile shape
        if (dto.airflow) {
            val angle = dto.direction
                ?: throw IllegalStateException("Tiles with airflow must specify 'direction'")

            val allowedAngles = if (shape=="SQUARE") setOf(45, 135, 225, 315)
                                else setOf(0, 45, 90, 135, 180, 225, 270, 315)
            if (angle !in allowedAngles) {
                throw IllegalStateException("Invalid direction $angle° for tile at ($x,$y)")
            }
        }

        when (type) {
            TileType.FARMSTEAD -> {
                if (shape!="SQUARE") throw IllegalStateException("FARMSTEAD must be square (odd/odd coordinates)")
                if (dto.farm == null || dto.farm < 0) throw IllegalStateException("FARMSTEAD must have valid 'farm'")
                if (dto.shed == null) throw IllegalStateException("FARMSTEAD must specify 'shed'")

                // forbidden for FARMSTEAD
                if (dto.capacity != null) throw IllegalStateException("FARMSTEAD cannot have 'capacity'")
                if (dto.possiblePlants != null) throw IllegalStateException("FARMSTEAD cannot have 'possiblePlants'")
                if (dto.plant != null) throw IllegalStateException("FARMSTEAD cannot have 'plant'")
            }

            TileType.FIELD -> {
                if (shape!="OCTAGONAL") throw IllegalStateException("FIELD must be octagonal (even/even coordinates)")
                if (dto.farm == null || dto.farm < 0) throw IllegalStateException("FIELD must have valid 'farm'")
                if (dto.capacity == null || dto.capacity <= 0) throw IllegalStateException("FIELD must have valid 'capacity'")
                if (dto.possiblePlants.isNullOrEmpty()) throw IllegalStateException("FIELD must specify 'possiblePlants'")
                val validCategories = FieldPlantType.entries.map { it.name }
                for (plant in dto.possiblePlants) {
                    if (plant !in validCategories) {
                        throw IllegalStateException("Invalid plant type '$plant' for FIELD")
                    }
                }

                // forbidden for FIELD
                if (dto.plant != null) throw IllegalStateException("FIELD cannot have 'plant'")
                if (dto.shed != null) throw IllegalStateException("FIELD cannot have 'shed'")
            }

            TileType.PLANTATION -> {
                if (shape!="OCTAGONAL") throw IllegalStateException("PLANTATION must be octagonal (even/even coordinates)")
                if (dto.farm == null || dto.farm < 0) throw IllegalStateException("PLANTATION must have valid 'farm'")
                if (dto.capacity == null || dto.capacity <= 0) throw IllegalStateException("PLANTATION must have valid 'capacity'")
                if (dto.plant == null) throw IllegalStateException("PLANTATION must specify 'plant'")
                val validCategories = PlantationPlantType.entries.map { it.name }
                if (dto.plant !in validCategories) {
                    throw IllegalStateException("Invalid plant type '$dto.plant}' for PLANTATION")
                }



                // forbidden for PLANTATION
                if (dto.possiblePlants != null) throw IllegalStateException("PLANTATION cannot have 'possiblePlants'")
                if (dto.shed != null) throw IllegalStateException("PLANTATION cannot have 'shed'")
            }

            TileType.MEADOW, TileType.FOREST, TileType.ROAD -> {
                if (type == TileType.MEADOW && (shape!="SQUARE"))
                    throw IllegalStateException("MEADOW must be square (odd/odd coordinates)")

                // forbidden props
                if (dto.farm != null) throw IllegalStateException("$type cannot have 'farm'")
                if (dto.capacity != null) throw IllegalStateException("$type cannot have 'capacity'")
                if (dto.shed != null) throw IllegalStateException("$type cannot have 'shed'")
                if (dto.plant != null) throw IllegalStateException("$type cannot have 'plant'")
                if (dto.possiblePlants != null) throw IllegalStateException("$type cannot have 'possiblePlants'")
            }

            TileType.VILLAGE -> {
                // Only id, category, coordinates allowed
                if (dto.airflow != false) throw IllegalStateException("VILLAGE cannot have 'airflow'")
                if (dto.farm != null) throw IllegalStateException("VILLAGE cannot have 'farm'")
                if (dto.capacity != null) throw IllegalStateException("VILLAGE cannot have 'capacity'")
                if (dto.shed != null) throw IllegalStateException("VILLAGE cannot have 'shed'")
                if (dto.plant != null) throw IllegalStateException("VILLAGE cannot have 'plant'")
                if (dto.possiblePlants != null) throw IllegalStateException("VILLAGE cannot have 'possiblePlants'")
            }
        }

    }
    }


    private fun parsePlant(name: String, tileType: TileType): Plant {
        val plantType = when (tileType) {
            TileType.FIELD -> FieldPlantType.valueOf(name)
            TileType.PLANTATION -> PlantationPlantType.valueOf(name)
            else -> throw IllegalArgumentException("Invalid plant for tile category")
        }
        return Plant(plantType)
    }
}
