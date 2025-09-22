package de.unisaarland.cs.se.selab.parser.scenarioparser

import com.github.erosb.jsonsKema.SchemaLoader
import com.github.erosb.jsonsKema.ValidatorConfig
import com.github.erosb.jsonsKema.JsonValue
import com.github.erosb.jsonsKema.JsonParser
import com.github.erosb.jsonsKema.Schema
import com.github.erosb.jsonsKema.Validator
import com.github.erosb.jsonsKema.ValidationFailure
import com.github.erosb.jsonsKema.FormatValidationPolicy
import de.unisaarland.cs.se.selab.Cloud
import de.unisaarland.cs.se.selab.CloudHandler
import de.unisaarland.cs.se.selab.farm.Farm
import de.unisaarland.cs.se.selab.incidents.CloudCreationIncident
import de.unisaarland.cs.se.selab.incidents.AnimalAttackIncident
import de.unisaarland.cs.se.selab.incidents.BeeHappyIncident
import de.unisaarland.cs.se.selab.incidents.DroughtIncident
import de.unisaarland.cs.se.selab.incidents.BrokenMachineIncident
import de.unisaarland.cs.se.selab.incidents.CityExpansionIncident
import de.unisaarland.cs.se.selab.incidents.Incident
import de.unisaarland.cs.se.selab.parser.ParsingException
import de.unisaarland.cs.se.selab.parser.ValidationException
import de.unisaarland.cs.se.selab.map.TileMap
import de.unisaarland.cs.se.selab.map.TileType
import de.unisaarland.cs.se.selab.map.Tile
import de.unisaarland.cs.se.selab.Constants
import org.json.JSONObject
import org.json.JSONArray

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
    fun parseScenario(jsonString: String, tileMap: TileMap, farms: List<Farm>):
            Result<Pair<MutableList<Incident>, CloudHandler>> {
        val scenarioSchemaPath = "src/main/resources/schema/scenario.schema"
        val scenarioSchema : Schema = SchemaLoader(scenarioSchemaPath).load()

        val scenarioJsonValue : JsonValue = JsonParser(jsonString).parse()

        val scenarioValidator = Validator.create(scenarioSchema, ValidatorConfig(FormatValidationPolicy.ALWAYS))
        val scenarioValidation : ValidationFailure? = scenarioValidator.validate(scenarioJsonValue)
        if (scenarioValidation != null) {
            return Result.failure(ParsingException(scenarioValidation.message))
        }

        val scenarioJson = JSONObject(jsonString)
        val cloudsArray = scenarioJson.getJSONArray("clouds")
        val cloudsResult = parseClouds(cloudsArray, tileMap)
        if (cloudsResult.isFailure) return Result.failure(cloudsResult.exceptionOrNull()!!)
        val clouds = cloudsResult.getOrNull()!!

        val cloudHandler = CloudHandler(tileMap, clouds)

        val incidentsArray = scenarioJson.getJSONArray("incidents")
        val incidentsResult = parseIncidents(incidentsArray, tileMap, farms, cloudHandler)
        if (incidentsResult.isFailure) return Result.failure(incidentsResult.exceptionOrNull()!!)
        val incidents = incidentsResult.getOrNull()!!

        return Result.success(Pair(incidents.toMutableList(), cloudHandler))
    }

    private fun parseClouds(array: JSONArray, tileMap: TileMap): Result<List<Cloud>> {
        val cloudSchemaPath = "src/main/resources/schema/cloud.schema"
        val cloudSchema = SchemaLoader(cloudSchemaPath).load()
        val clouds = mutableListOf<Cloud>()
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            val cloudId = obj.getInt("cloudId")
            if (clouds.any { it.id == cloudId }) {
                return Result.failure(ParsingException("Duplicate cloud id $cloudId"))
            }
            val cloudValidation = Validator.create(cloudSchema, ValidatorConfig(FormatValidationPolicy.ALWAYS))
                .validate(JsonParser(obj.toString()).parse())
            if (cloudValidation != null) {
                return Result.failure(ParsingException(cloudValidation.message))
            }

            val id = obj.getInt("id")
            val location = getLocationJson(obj)
            val amount = obj.getInt("amount")
            val duration = getDurationJson(obj)
            if (id > Cloud.maxCloudId) Cloud.maxCloudId = id
            val tile = tileMap.getTileById(location)
            if (tile == null || tile.type == TileType.VILLAGE)
            {return Result.failure(ParsingException("Invalid cloud location $location"))}
            clouds.add(Cloud(id, location, amount, duration))
        }
        return Result.success(clouds)
    }

    private fun parseIncidents(array: JSONArray, tileMap: TileMap,
                               farms: List<Farm>, cloudHandler: CloudHandler): Result<List<Incident>> {
        val incidentSchemaPath = "src/main/resources/schema/incident.schema"
        val incidentSchema = SchemaLoader(incidentSchemaPath).load()
        val incidents = mutableListOf<Incident>()
        val cloudCreationMap = mutableMapOf<Pair<Int, Int>, Int>() // (tick, tileId) -> incidentId
        val ids = mutableSetOf<Int>()
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            val result = createIncident(obj, incidentSchema, tileMap, farms, cloudHandler, cloudCreationMap, ids)
            when {
                result.isFailure -> return Result.failure(result.exceptionOrNull()!!)
                else -> incidents.add(result.getOrNull()!!)
            }
        }
        return Result.success(incidents)
    }

    private fun createIncident(
        obj: JSONObject,
        incidentSchema: Schema,
        tileMap: TileMap,
        farms: List<Farm>,
        cloudHandler: CloudHandler,
        cloudCreationMap: MutableMap<Pair<Int, Int>, Int>,
        ids: MutableSet<Int>
    ): Result<Incident> {
        val incidentValidation = Validator.create(incidentSchema, ValidatorConfig(FormatValidationPolicy.ALWAYS))
            .validate(JsonParser(obj.toString()).parse())
        if (incidentValidation != null) {
            return Result.failure(ParsingException(incidentValidation.message))
        }
        val id = obj.getInt("id")
        if (ids.contains(id)) return Result.failure(ParsingException("Duplicate incident id $id"))
        ids.add(id)
        val type = obj.getString("type")
        val tick = obj.getInt("tick")
        val (location, radius) = if (type != "AnimalAttack")
            {Pair(getLocationJson(obj), obj.getInt("radius")) }
            else {Pair(-1, -1)}
        val tileTypeMap = if (type != "BrokenMachine") {
            if (tileMap.getTileById(location) == null) {
                return Result.failure(ParsingException("Incident id: $id has invalid location $location"))
            }
            val tileIdsInRadius = tileMap.getTileIdsInRadius(location, radius)
            tileMap.idToTile.filterKeys { it in tileIdsInRadius }.mapValues { it.value.type }
        } else {
            emptyMap()
        }

        return when (type) {
            "CloudCreation" -> createCloudCreationIncident(obj, id, tick, tileTypeMap, cloudHandler,cloudCreationMap)
            "AnimalAttack" -> createAnimalAttackIncident(id, tick, tileTypeMap)
            "BeeHappy" -> createBeeHappyIncident(obj, id, tick, tileTypeMap)
            "Drought" -> createDroughtIncident(id, tick, tileTypeMap)
            "BrokenMachine" -> createBrokenMachineIncident(obj, id, tick, farms)
            "CityExpansion" -> createCityExpansionIncident(obj, id, tick, tileMap.getTileById(location))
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
        val tileIds = tiles.keys.toList()
        if (tiles.values.all { it == TileType.VILLAGE }) {
            return Result.failure(ParsingException("CloudCreation incident id: $id has no valid tiles to create cloud"))
        }
        for (tileId in tileIds) {
            val key = Pair(tick, tileId)
            if (cloudCreationMap.containsKey(key)) {
                return Result.failure(ParsingException("Conflicting CloudCreation at tick $tick and tile $tileId"))
            }
            cloudCreationMap[key] = id
        }
        return Result.success(CloudCreationIncident(id, tick, cloudHandler, tileIds, amount, duration))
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
        return Result.success(AnimalAttackIncident(id, tick, tileIds))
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
        return Result.success(BeeHappyIncident(id, tick, tileIds, effect))
    }

    private fun createDroughtIncident(
        id: Int,
        tick: Int,
        tiles: Map<Int, TileType>
    ): Result<Incident> {
        val tileIds = tiles.filterValues { it == TileType.FIELD || it == TileType.PLANTATION }.keys.toList()
        if (tileIds.isEmpty()) {
            return Result.failure(ParsingException
                ("Drought incident id: $id has no field or plantation tiles in radius"))
        }
        return Result.success(DroughtIncident(id, tick, tileIds))
    }

    private fun createBrokenMachineIncident(
        obj: JSONObject,
        id: Int,
        tick: Int,
        farms: List<Farm>
    ): Result<Incident> {
        val machineId = obj.getInt("machineid")
        val duration = getDurationJson(obj)
        val machine = farms.flatMap { it.machines }.firstOrNull { it.id == machineId }
            ?: return Result.failure(ParsingException
                ("BrokenMachine incident id: $id references non-existent machine id: $machineId"))
        return Result.success(BrokenMachineIncident(id, tick, machine, duration))
    }

    private fun createCityExpansionIncident(
        obj: JSONObject,
        id: Int,
        tick: Int,
        tile: Tile?
    ): Result<Incident> {
        if (tile == null) {
            return Result.failure(ParsingException
                (String.format(Constants.INVALID_LOCATION_ERROR, id, getLocationJson(obj))))
        }
        if (tile.type != TileType.ROAD && tile.type != TileType.FIELD) {
            return Result.failure(ParsingException
                ("CityExpansion incident id: $id is not expanding into a valid tile type"))
        }
        return Result.success(CityExpansionIncident(id, tick, tile.id))
    }

    private fun getLocationJson(obj: JSONObject): Int {
            return obj.getInt("location")
    }
    private fun getDurationJson(obj: JSONObject): Int {
            return obj.getInt("duration")
    }
}