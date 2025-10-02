package de.unisaarland.cs.se.selab.parser

import com.github.erosb.jsonsKema.FormatValidationPolicy
import com.github.erosb.jsonsKema.JsonParser
import com.github.erosb.jsonsKema.SchemaLoader
import com.github.erosb.jsonsKema.ValidationFailure
import com.github.erosb.jsonsKema.Validator
import com.github.erosb.jsonsKema.ValidatorConfig
import de.unisaarland.cs.se.selab.Cloud
import de.unisaarland.cs.se.selab.CloudHandler
import de.unisaarland.cs.se.selab.Constants
import de.unisaarland.cs.se.selab.farm.Farm
import de.unisaarland.cs.se.selab.incidents.AnimalAttackIncident
import de.unisaarland.cs.se.selab.incidents.BeeHappyIncident
import de.unisaarland.cs.se.selab.incidents.BrokenMachineIncident
import de.unisaarland.cs.se.selab.incidents.CityExpansionIncident
import de.unisaarland.cs.se.selab.incidents.CloudCreationIncident
import de.unisaarland.cs.se.selab.incidents.DroughtIncident
import de.unisaarland.cs.se.selab.incidents.Incident
import de.unisaarland.cs.se.selab.map.Tile
import de.unisaarland.cs.se.selab.map.TileMap
import de.unisaarland.cs.se.selab.map.TileType
import org.json.JSONArray
import org.json.JSONObject

/**
 * * ScenarioParser is responsible for parsing scenario JSON files to create Cloud and Incident objects.
 */
class ScenarioParser {
    /**
     * Parses the scenario JSON file and creates CloudHandler and Incident objects.
     * @param jsonString The path to the scenario JSON file
     * @param tileMap The TileMap object representing the  map
     * @param farms The list of Farm objects
     * @return A Pair containing the list of Incident objects and the CloudHandler
     */
    fun parseScenario(
        jsonString: String,
        tileMap: TileMap,
        farms: List<Farm>
    ): Result<Pair<MutableList<Incident>, CloudHandler>> {
        val scenarioSchemaPath = "classpath://schema/scenario.schema"
        val scenarioValidation = validateJson(jsonString, scenarioSchemaPath)
        if (scenarioValidation != null) {
            return Result.failure(ParsingException(scenarioValidation.message))
        }

        val scenarioJson = JSONObject(jsonString)

        val cloudsArray = scenarioJson.getJSONArray("clouds")
        val cloudsResult = parseClouds(cloudsArray, tileMap)
        val cloudsResultCheck = cloudsResult.getOrNull() ?: return Result.failure(
            cloudsResult.exceptionOrNull() ?: Exception("Unknown error parsing clouds")
        )
        val clouds = cloudsResultCheck
            .sortedBy { it.id }
            .toMutableList()

        val cloudHandler = CloudHandler(tileMap, clouds)

        val incidentsArray = scenarioJson.getJSONArray("incidents")
        val incidentsResult = parseIncidents(incidentsArray, tileMap, farms, cloudHandler)
        val incidentsResultCheck = incidentsResult.getOrNull() ?: return Result.failure(
            incidentsResult.exceptionOrNull() ?: Exception("Unknown error parsing incidents")
        )
        val incidents = incidentsResultCheck
            .sortedBy { it.id }
            .sortedBy { it.tick }
            .toMutableList()
        return Result.success(Pair(incidents, cloudHandler))
    }

    private fun validateJson(json: String, schemaPath: String): ValidationFailure? {
        val schema = SchemaLoader.forURL(schemaPath).load()
        val jsonValue = JsonParser(json).parse()
        val validator = Validator.create(schema, ValidatorConfig(FormatValidationPolicy.ALWAYS))
        return validator.validate(jsonValue)
    }

    private fun parseClouds(array: JSONArray, tileMap: TileMap): Result<List<Cloud>> {
        val cloudSchemaPath = "classpath://schema/cloud.schema"
        val clouds = mutableListOf<Cloud>()
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            val cloudValidation = validateJson(obj.toString(), cloudSchemaPath)
            if (cloudValidation != null) {
                return Result.failure(ParsingException(cloudValidation.message))
            }
            val cloudId = obj.getInt("id")
            if (clouds.any { it.id == cloudId }) {
                return Result.failure(ParsingException("Duplicate cloud id $cloudId"))
            }
            val location = getLocationJson(obj)
            if (clouds.any { it.location == location }) {
                return Result.failure(ParsingException("2 clouds on tile id $location"))
            }
            val amount = obj.getInt("amount")
            val duration = getDurationJson(obj)
            if (cloudId > CloudHandler.MAX_CLOUD_ID) CloudHandler.MAX_CLOUD_ID = cloudId
            tileMap.getTileById(location) ?: // removing this VILLAGE check " || tile.type == TileType.VILLAGE"
                return Result.failure(ParsingException("Invalid cloud location $location"))
            clouds.add(Cloud(cloudId, location, amount, duration))
        }
        return Result.success(clouds.sortedBy { it.id })
    }

    private fun parseIncidents(
        array: JSONArray,
        tileMap: TileMap,
        farms: List<Farm>,
        cloudHandler: CloudHandler
    ): Result<List<Incident>> {
        val incidentSchemaPath = "classpath://schema/incident.schema"
        val incidents = mutableListOf<Incident>()
        val cloudCreationMap = mutableMapOf<Pair<Int, Int>, Int>() // (tick, tileId) -> incidentId
        val ids = HashSet<Int>() // track seen incident IDs

        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)

            val incident = createIncident(
                obj,
                incidentSchemaPath,
                tileMap,
                farms,
                cloudHandler,
                cloudCreationMap,
                ids
            ).getOrElse { ex ->
                return Result.failure(ex)
            }
            incidents += incident
        }
        return Result.success(incidents.sortedWith(compareBy<Incident> { it.tick }.thenBy { it.id }))
    }

    private fun createIncident(
        obj: JSONObject,
        incidentSchemaPath: String,
        tileMap: TileMap,
        farms: List<Farm>,
        cloudHandler: CloudHandler,
        cloudCreationMap: MutableMap<Pair<Int, Int>, Int>,
        ids: MutableSet<Int>
    ): Result<Incident> {
        val incidentValidation = validateJson(obj.toString(), incidentSchemaPath)
        if (incidentValidation != null) {
            return Result.failure(ParsingException(incidentValidation.message))
        }
        val id = obj.getInt("id")
        if (ids.contains(id)) return Result.failure(ParsingException("Duplicate incident id $id"))
        ids.add(id)
        val type = obj.getString("type")
        val tick = obj.getInt("tick")

        val (location, radius) =
            if (type != "BROKEN_MACHINE") {
                val loc = getLocationJson(obj)
                if (tileMap.getTileById(getLocationJson(obj)) == null) {
                    return Result.failure(ParsingException("Incident id: $id has invalid location $loc"))
                } else if (type != "CITY_EXPANSION") {
                    Pair(getLocationJson(obj), obj.getInt("radius"))
                } else {
                    Pair(loc, -1)
                }
            } else {
                Pair(-1, -1)
            }

        val tileTypeMap = if (radius != -1) {
            val tileIdsInRadius = tileMap.getAllTileIdsInRadius(location, radius)
            tileMap.idToTile.filterKeys { it in tileIdsInRadius }.mapValues { it.value.type }
        } else {
            emptyMap()
        }

        return when (type) {
            "CLOUD_CREATION" -> createCloudCreationIncident(obj, id, tick, tileTypeMap, cloudHandler, cloudCreationMap)
            "ANIMAL_ATTACK" -> createAnimalAttackIncident(id, tick, tileTypeMap)
            "BEE_HAPPY" -> createBeeHappyIncident(obj, id, tick, tileTypeMap)
            "DROUGHT" -> createDroughtIncident(id, tick, tileTypeMap)
            "BROKEN_MACHINE" -> createBrokenMachineIncident(obj, id, tick, farms)
            "CITY_EXPANSION" -> createCityExpansionIncident(obj, id, tick, tileMap.getTileById(location), cloudHandler)
            else -> Result.failure(ParsingException("Unknown incident type: $type"))
        }
    }

    private fun createCloudCreationIncident(
        obj: JSONObject,
        id: Int,
        tick: Int,
        tiles: Map<Int, TileType>,
        cloudHandler: CloudHandler,
        cloudCreationMap: MutableMap<Pair<Int, Int>, Int>
    ): Result<Incident> {
        val amount = obj.getInt("amount")
        val duration = getDurationJson(obj)
        val tileIds = tiles.filterValues { it != TileType.VILLAGE }.keys.toList()
        if (tileIds.isEmpty()) {
            return Result.failure(ParsingException("CloudCreation incident id: $id has no valid tiles to create cloud"))
        }
        for (tileId in tileIds) {
            val key = Pair(tick, tileId)
            if (cloudCreationMap.containsKey(key)) {
                return Result.failure(ParsingException("Conflicting CloudCreation at tick $tick and tile $tileId"))
            }
            cloudCreationMap[key] = id
        }
        return Result.success(CloudCreationIncident(id, tick, cloudHandler, tileIds.sortedBy { it }, amount, duration))
    }

    private fun createAnimalAttackIncident(
        id: Int,
        tick: Int,
        tiles: Map<Int, TileType>
    ): Result<Incident> {
        val tileIds = tiles.filterValues { it == TileType.FOREST }.keys.toList()
        if (tileIds.isEmpty()) {
            return Result.failure(ValidationException("AnimalAttack incident id: $id has no forest tiles in radius"))
        }
        return Result.success(AnimalAttackIncident(id, tick, tileIds.sortedBy { it }))
    }

    private fun createBeeHappyIncident(
        obj: JSONObject,
        id: Int,
        tick: Int,
        tiles: Map<Int, TileType>
    ): Result<Incident> {
        val effect = obj.getInt("effect")
        val tileIds = tiles.filterValues { it == TileType.MEADOW }.keys.toList()
        if (tileIds.isEmpty()) {
            return Result.failure(ParsingException("BeeHappy incident id: $id has no meadow tiles in radius"))
        }
        return Result.success(BeeHappyIncident(id, tick, tileIds.sortedBy { it }, effect))
    }

    private fun createDroughtIncident(
        id: Int,
        tick: Int,
        tiles: Map<Int, TileType>
    ): Result<Incident> {
        val tileIds = tiles.filterValues { it == TileType.FIELD || it == TileType.PLANTATION }.keys.toList()
        if (tileIds.isEmpty()) {
            return Result.failure(
                ParsingException("Drought incident id: $id has no field or plantation tiles in radius")
            )
        }
        return Result.success(DroughtIncident(id, tick, tileIds.sortedBy { it }))
    }

    private fun createBrokenMachineIncident(
        obj: JSONObject,
        id: Int,
        tick: Int,
        farms: List<Farm>
    ): Result<Incident> {
        val machineId = obj.getInt("machineId")
        val duration = getDurationJson(obj)
        val machine = farms.flatMap { it.machines }.firstOrNull { it.id == machineId }
            ?: return Result.failure(
                ParsingException("BrokenMachine incident id: $id references non-existent machine id: $machineId")
            )
        return Result.success(BrokenMachineIncident(id, tick, machine, duration))
    }

    private fun createCityExpansionIncident(
        obj: JSONObject,
        id: Int,
        tick: Int,
        tile: Tile?,
        cloudHandler: CloudHandler
    ): Result<Incident> {
        if (tile == null) {
            return Result.failure(
                ParsingException(String.format(Constants.INVALID_LOCATION_ERROR, id, getLocationJson(obj)))
            )
        }
        if (tile.type != TileType.ROAD && tile.type != TileType.FIELD) {
            return Result.failure(
                ParsingException("CityExpansion incident id: $id is not expanding into a valid tile type")
            )
        }
        return Result.success(CityExpansionIncident(id, tick, tile.id, cloudHandler))
    }

    private fun getLocationJson(obj: JSONObject): Int {
        return obj.getInt("location")
    }
    private fun getDurationJson(obj: JSONObject): Int {
        return obj.getInt("duration")
    }
}
