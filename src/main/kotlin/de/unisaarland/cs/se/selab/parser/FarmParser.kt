package de.unisaarland.cs.se.selab.parser

import com.github.erosb.jsonsKema.FormatValidationPolicy
import com.github.erosb.jsonsKema.JsonParser
import com.github.erosb.jsonsKema.SchemaLoader
import com.github.erosb.jsonsKema.ValidationFailure
import com.github.erosb.jsonsKema.Validator
import com.github.erosb.jsonsKema.ValidatorConfig
import de.unisaarland.cs.se.selab.ActionType
import de.unisaarland.cs.se.selab.Constants
import de.unisaarland.cs.se.selab.farm.Farm
import de.unisaarland.cs.se.selab.farm.Machine
import de.unisaarland.cs.se.selab.farm.SowingPlan
import de.unisaarland.cs.se.selab.map.Plantable
import de.unisaarland.cs.se.selab.map.Tile
import de.unisaarland.cs.se.selab.map.TileMap
import de.unisaarland.cs.se.selab.map.TileType
import de.unisaarland.cs.se.selab.plant.FieldPlantType
import de.unisaarland.cs.se.selab.plant.PlantationPlantType
import org.json.JSONArray
import org.json.JSONObject
import kotlin.collections.filter

/**
 * Parses a JSON string into a list of farms.
 * Validates the JSON against the farm schema.
 */
class FarmParser {
    /**
     * Parses the given JSON string into a list of farms.
     * Validates the JSON against the farm schema.
     *
     * @param jsonString The JSON string to parse.
     * @param tileMap The tile map to validate farmsteads and fields.
     * @return A Result containing a list of farms if successful, or a ParsingException if parsing fails.
     */
    fun parseFarms(jsonString: String, tileMap: TileMap): Result<MutableList<Farm>> {
        val farmsSchemaPath = "classpath://schema/farms.schema"
        val farmsValidation = validateJsonAgainstSchema(jsonString, farmsSchemaPath)
        if (farmsValidation != null) {
            return Result.failure(ParsingException(farmsValidation.message))
        }
        val farmsJson = JSONObject(jsonString)
        val farmsJsonArray = farmsJson.getJSONArray("farms")
        val farms = mutableListOf<Farm>()
        for (idx in 0 until farmsJsonArray.length()) {
            val farmObj = farmsJsonArray.getJSONObject(idx)
            val farmID = farmObj.getInt(Constants.ID)
            val farmName = farmObj.getString(Constants.NAME)
            if (farms.any { it.id == farmID } || farms.any { it.name == farmName }) {
                return Result.failure(ParsingException("Duplicate farm name or id"))
            }
            val farmResult = parseFarm(farmObj, tileMap, farmID, farmName)
            if (farmResult.isFailure) {
                return Result.failure(farmResult.exceptionOrNull() ?: ParsingException(Constants.UNKNOWN_PARSING_ERROR))
            }
            val farm = farmResult.getOrNull()
            if (farm != null) {
                farms.add(farm)
            } else {
                return Result.failure(ParsingException(Constants.UNKNOWN_PARSING_ERROR))
            }
        }
        return Result.success(farms.sortedBy { it.id }.toMutableList())
    }

    /**
     * Parses a single farm JSON object into a Farm instance.
     *
     * @param farmObj The JSON object representing the farm.
     * @param tileMap The tile map to validate farmsteads and fields.
     * @return A Result containing the Farm if successful, or a ParsingException if parsing fails.
     */
    private fun parseFarm(farmObj: JSONObject, tileMap: TileMap, id: Int, name: String): Result<Farm> {
        val farmSchemaPath = "classpath://schema/farm.schema"
        val farmValidation: ValidationFailure? = validateJsonAgainstSchema(farmObj, farmSchemaPath)
        if (farmValidation != null) {
            return Result.failure(ParsingException(farmValidation.message))
        }

        val farmsteads = farmObj.getJSONArray("farmsteads").let { arr ->
            (0 until arr.length()).map { idx -> arr.getInt(idx) }
        }
        val fields = farmObj.getJSONArray("fields").let { arr ->
            (0 until arr.length()).map { idx -> arr.getInt(idx) }
        }
        val plantations = farmObj.getJSONArray("plantations").let { arr ->
            (0 until arr.length()).map { idx -> arr.getInt(idx) }
        }

        val validationError = validateFarmComponents(id, farmsteads, fields, plantations, tileMap)
        if (validationError.isFailure) {
            return Result.failure(validationError.exceptionOrNull() ?: ValidationException("unknown validation error"))
        }

        val machinesArray = farmObj.getJSONArray("machines")
        val machines: List<Machine> = parseMachines(machinesArray, farmsteads, tileMap)
            .getOrElse { ex -> return Result.failure(ex) }

        val sowingPlansArray = farmObj.getJSONArray("sowingPlans")
        val sowingPlans: List<SowingPlan> = parseSowingPlans(sowingPlansArray, tileMap, machines, fields)
            .getOrElse { ex -> return Result.failure(ex) }

        return Result.success(
            Farm(
                id = id,
                name = name,
                farmsteads = farmsteads.sortedBy { it },
                fields = fields.sortedBy { it },
                plantations = plantations.sortedBy { it },
                machines = machines.sortedWith(compareBy<Machine> { it.duration }.thenBy { it.id }).toMutableList(),
                sowingPlans = sowingPlans.sortedBy { it.id }
            )
        )
    }

    private fun validateFarmComponents(
        ownerId: Int,
        farmsteads: List<Int>,
        fields: List<Int>,
        plantations: List<Int>,
        tileMap: TileMap
    ): Result<Unit> {
        val errors = mutableListOf<String>()
        if (farmsteads.isEmpty()) {
            errors.add("Farm must have at least one farmstead")
        }
        if (fields.isEmpty() && plantations.isEmpty()) {
            return Result.failure(ValidationException("Farm must have at least one field or plantation"))
        }
        checkExistenceOwnershipDuplicates(ownerId, farmsteads, TileType.FARMSTEAD, tileMap, errors)
        checkExistenceOwnershipDuplicates(ownerId, fields, TileType.FIELD, tileMap, errors)
        checkExistenceOwnershipDuplicates(ownerId, plantations, TileType.PLANTATION, tileMap, errors)
        return if (errors.isNotEmpty()) {
            Result.failure(
                ValidationException(errors.first())
            )
        } else { Result.success(Unit) }
    }

    private fun checkExistenceOwnershipDuplicates(
        ownerId: Int,
        tiles: List<Int>,
        expectedType: TileType,
        tileMap: TileMap,
        errors: MutableList<String>
    ) {
        for ((idx, tileId) in tiles.withIndex()) {
            val tile = tileMap.getTileById(tileId)
            if (tile == null) {
                errors.add("Tile ID $tileId does not exist")
                continue
            }
            checkOwner(tile, ownerId).onFailure { msg -> errors.add(msg.message ?: "Unknown parsing error") }
            checkTileType(
                tile,
                expectedType,
                "Tile ID $tileId is not a $expectedType tile",
                errors
            )

            if (tiles.indexOf(tileId) != idx) {
                errors.add("Duplicate $expectedType ID $tileId")
            }
        }
    }

    private fun checkOwner(tile: Tile, ownerId: Int): Result<Unit> {
        if (tile.ownerId != ownerId) {
            return Result.failure(ValidationException("Tile with ID ${tile.id} is not owned by farm ID $ownerId"))
        }
        return Result.success(Unit)
    }

    private fun checkTileType(
        tile: Tile,
        expectedType: TileType,
        errorMsg: String,
        errors: MutableList<String>
    ) {
        if (tile.type != expectedType) {
            errors.add(errorMsg)
        }
    }

    private fun parseMachines(
        machinesArray: JSONArray,
        farmsteads: List<Int>,
        tileMap: TileMap
    ): Result<List<Machine>> {
        val machines = mutableListOf<Machine>()

        for (i in 0 until machinesArray.length()) {
            val obj = machinesArray.getJSONObject(i)

            val machineId = obj.getInt(Constants.ID)
            if (machines.any { it.id == machineId }) {
                return Result.failure(ParsingException("Duplicate machine ID $machineId"))
            }

            val machineName = obj.getString(Constants.NAME)
            if (machines.any { it.name == machineName }) {
                return Result.failure(ParsingException("Duplicate machine name $machineName"))
            }
            val machine = parseMachine(obj, farmsteads, machineId, machineName, tileMap)
                .getOrElse { ex -> return Result.failure(ex) }
            machines.add(machine)
        }
        return Result.success(machines)
    }

    /**
     * Parses a single machine JSON object into a Machine instance.
     *
     * @param machineObj The JSON object representing the machine.
     * @param farmsteads The list of farmstead IDs to validate the machine's location.
     * @return A Result containing the Machine if successful, or a ParsingException if parsing fails.
     */
    private fun parseMachine(
        machineObj: JSONObject,
        farmsteads: List<Int>,
        id: Int,
        name: String,
        tileMap: TileMap
    ): Result<Machine> {
        val machineSchemaPath = "classpath://schema/machine.schema"
        val machineValidation: ValidationFailure? = validateJsonAgainstSchema(machineObj, machineSchemaPath)
        if (machineValidation != null) {
            return Result.failure(ParsingException(machineValidation.message))
        }
        val location = machineObj.getInt(Constants.LOCATION)
        if (!farmsteads.contains(location)) {
            return Result.failure(ParsingException("Machine location $location is not in farmsteads $farmsteads"))
        }
        val farmstead = tileMap.getTileById(location)
            ?: return Result.failure(ParsingException("Machine location $location does not exist in tile map"))
        if (!farmstead.shed) {
            return Result.failure(ParsingException("Machine location $location does not have a shed"))
        }
        val actions = machineObj.getJSONArray("actions").let { arr ->
            (0 until arr.length()).map {
                ActionType.valueOf(arr.getString(it))
            }
        }
        val plants = machineObj.getJSONArray("plants").let { arr ->
            (0 until arr.length()).map { plantStr ->
                val plant = arr.getString(plantStr)
                if (FieldPlantType.entries.map { it.name }.contains(plant)) {
                    FieldPlantType.valueOf(plant)
                } else {
                    PlantationPlantType.valueOf(plant)
                }
            }
        }
        val duration = machineObj.getInt("duration")
        return Result.success(Machine(id, name, actions, duration, plants, location))
    }

    private fun parseSowingPlans(
        sowingPlansArray: JSONArray,
        tileMap: TileMap,
        machines: List<Machine>,
        fields: List<Int>
    ): Result<List<SowingPlan>> {
        val sowingPlans = mutableListOf<SowingPlan>()

        for (i in 0 until sowingPlansArray.length()) {
            val obj = sowingPlansArray.getJSONObject(i)
            val id = obj.getInt(Constants.ID)

            if (sowingPlans.any { it.id == id }) {
                return Result.failure(ParsingException("Duplicate sowing plan $id"))
            }

            val plan = parseSowingPlan(obj, tileMap, machines, fields)
                .getOrElse { ex -> return Result.failure(ex) }

            sowingPlans += plan
        }
        return Result.success(sowingPlans)
    }

    /**
     * Parses a single sowing plan JSON object into a SowingPlan instance.
     *
     * @param spObj The JSON object representing the sowing plan.
     * @param tileMap The tile map to validate field IDs.
     * @param machines The list of machines to validate available sowing machines.
     * @param farmFields The list of field IDs owned by the farm.
     * @return A Result containing the SowingPlan if successful, or a ParsingException if parsing fails.
     */
    private fun parseSowingPlan(
        spObj: JSONObject,
        tileMap: TileMap,
        machines: List<Machine>,
        farmFields: List<Int>
    ): Result<SowingPlan> {
        val sPSchemaPath = "classpath://schema/sowing-plan.schema"
        val sPValidation = validateJsonAgainstSchema(spObj, sPSchemaPath)
        if (sPValidation != null) {
            return Result.failure(ParsingException(sPValidation.message))
        }
        val hasBoth = spObj.has(Constants.FIELDS) && (spObj.has("location") || spObj.has("radius"))
        val fieldsValFil =
            if (spObj.has(Constants.FIELDS)) {
                val fields = spObj.getJSONArray(Constants.FIELDS).let { arr ->
                    (0 until arr.length()).map { arr.getInt(it) }
                }
                val fieldTiles = fields.map { id ->
                    val tile = tileMap.getTileById(id)
                        ?: return Result.failure(ParsingException("SowingPlan field $id does not exist in tile map"))
                    tile
                }
                if (fieldTiles.any { it.type != TileType.FIELD || !farmFields.contains(it.id) }) {
                    emptyList()
                } else {
                    fields
                }
            } else {
                val fields =
                    tileMap.getTileIdsInRadius(spObj.getInt(Constants.LOCATION), spObj.getInt(Constants.RADIUS))
                fields.filter { tileMap.getTileById(it)?.type == TileType.FIELD }
            }
        val belongingToThisFarm = fieldsValFil.filter {
            farmFields.contains(it)
        }
        if (belongingToThisFarm.isEmpty() || hasBoth) {
            return Result.failure(
                ParsingException("SowingPlan fields $fieldsValFil do not belong to the farm")
            )
        }
        val plant = FieldPlantType.valueOf(spObj.getString("plant"))
        val validFieldsForPlant = belongingToThisFarm
            .mapNotNull { tileMap.getTileById(it) as? Plantable }
            .filter { it.possiblePlantTypes.contains(plant) }
            .map { it.id }
        val sowingMachines = machines.filter { it.actions.contains(ActionType.SOWING) && it.plants.contains(plant) }
        if (sowingMachines.isEmpty() || validFieldsForPlant.isEmpty()) {
            return Result.failure(ParsingException("Farm can't sow $plant"))
        }
        val id = spObj.getInt(Constants.ID)
        val tick = spObj.getInt("tick")
        return Result.success(SowingPlan(id, tick, plant, validFieldsForPlant))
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
