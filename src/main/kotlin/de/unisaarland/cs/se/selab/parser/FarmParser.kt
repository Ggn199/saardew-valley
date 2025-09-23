package de.unisaarland.cs.se.selab.parser

import com.github.erosb.jsonsKema.FormatValidationPolicy
import com.github.erosb.jsonsKema.JsonParser
import com.github.erosb.jsonsKema.JsonValue
import com.github.erosb.jsonsKema.Schema
import com.github.erosb.jsonsKema.SchemaLoader
import com.github.erosb.jsonsKema.ValidationFailure
import com.github.erosb.jsonsKema.Validator
import com.github.erosb.jsonsKema.ValidatorConfig
import de.unisaarland.cs.se.selab.ActionType
import de.unisaarland.cs.se.selab.Constants
import de.unisaarland.cs.se.selab.farm.Farm
import de.unisaarland.cs.se.selab.farm.Machine
import de.unisaarland.cs.se.selab.farm.SowingPlan
import de.unisaarland.cs.se.selab.map.TileMap
import de.unisaarland.cs.se.selab.map.TileType
import de.unisaarland.cs.se.selab.plant.FieldPlantType
import de.unisaarland.cs.se.selab.plant.PlantationPlantType
import org.json.JSONArray
import org.json.JSONObject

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
        val duplicateError = mutableListOf<String>()
        for (idx in 0 until farmsJsonArray.length()) {
            val farmObj = farmsJsonArray.getJSONObject(idx)
            val farmID = farmObj.getInt(Constants.ID)
            if (farms.any { it.id == farmID }) {
                duplicateError.add("Duplicate farm ID $farmID")
            }
            val farmName = farmObj.getString(Constants.NAME)
            if (farms.any { it.name == farmName }) {
                return Result.failure(ParsingException("Duplicate farm name $farmName"))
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
        return Result.success(farms)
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
        val farmSchema: Schema = SchemaLoader.forURL(farmSchemaPath).load()
        val farmJsonValue: JsonValue = JsonParser(farmObj.toString()).parse()
        val farmValidator: Validator = Validator.create(farmSchema, ValidatorConfig(FormatValidationPolicy.ALWAYS))
        val farmValidation: ValidationFailure? = farmValidator.validate(farmJsonValue)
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

        val validationError = validateFarmComponents(farmsteads, fields, plantations, tileMap)
        if (validationError != null) {
            return Result.failure(ValidationException(validationError))
        }

        val machinesArray = farmObj.getJSONArray("machines")
        val machines: List<Machine> = parseMachines(machinesArray, farmsteads)
            .getOrElse { ex -> return Result.failure(ex) }

        val sowingPlansArray = farmObj.getJSONArray("sowingPlans")
        val sowingPlans: List<SowingPlan> = parseSowingPlans(sowingPlansArray, tileMap, machines, fields)
            .getOrElse { ex -> return Result.failure(ex) }

        return Result.success(
            Farm(
                id = id,
                name = name,
                farmsteads = farmsteads,
                fields = fields,
                plantations = plantations,
                machines = machines.toMutableList(),
                sowingPlans = sowingPlans
            )
        )
    }

    private fun validateFarmComponents(
        farmsteads: List<Int>,
        fields: List<Int>,
        plantations: List<Int>,
        tileMap: TileMap
    ): String? {
        val errors = mutableListOf<String>()
        if (farmsteads.isEmpty()) {
            errors.add("Farm must have at least one farmstead")
        }
        for ((idx, farmsteadId) in farmsteads.withIndex()) {
            checkTileType(
                tileMap,
                farmsteadId,
                TileType.FARMSTEAD,
                "Farmstead ID $farmsteadId is not a FARMSTEAD tile",
                errors
            )
            if (farmsteads.indexOf(farmsteadId) != idx) {
                errors.add("Duplicate farmstead ID $farmsteadId")
            }
        }
        for (field in fields) {
            checkTileType(tileMap, field, TileType.FIELD, "Field ID $field is not a FIELD tile", errors)
        }
        for (plantationId in plantations) {
            checkTileType(
                tileMap,
                plantationId,
                TileType.PLANTATION,
                "Plantation ID $plantationId is not a PLANTATION tile",
                errors
            )
        }
        if (plantations.isEmpty() && fields.isEmpty()) {
            errors.add("Farm must have at least one field or plantation")
        }
        return if (errors.isNotEmpty()) errors.joinToString("; ") else null
    }

    private fun checkTileType(
        tileMap: TileMap,
        id: Int,
        expectedType: TileType,
        errorMsg: String,
        errors: MutableList<String>
    ) {
        val tile = tileMap.getTileById(id)
        if (tile?.type != expectedType) {
            errors.add(errorMsg)
        }
    }

    private fun parseMachines(
        machinesArray: JSONArray,
        farmsteads: List<Int>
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
                return Result.failure(ParsingException("Duplicate farm name $machineName"))
            }
            val machine = parseMachine(obj, farmsteads, machineId, machineName)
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
        name: String
    ): Result<Machine> {
        val machineSchemaPath = "classpath://schema/machine.schema"
        val machineSchema: Schema = SchemaLoader.forURL(machineSchemaPath).load()
        val machineValidator: Validator = Validator.create(
            machineSchema,
            ValidatorConfig(FormatValidationPolicy.ALWAYS)
        )
        val machineValidation: ValidationFailure? = machineValidator.validate(JsonParser(machineObj.toString()).parse())
        if (machineValidation != null) {
            return Result.failure(ParsingException(machineValidation.message))
        }
        val location = machineObj.getInt("location")
        if (!farmsteads.contains(location)) {
            return Result.failure(ParsingException("Machine location $location is not in farmsteads $farmsteads"))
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
        val seenIds = HashSet<Int>()

        for (i in 0 until sowingPlansArray.length()) {
            val obj = sowingPlansArray.getJSONObject(i)
            val id = obj.getInt(Constants.ID)

            if (!seenIds.add(id)) {
                return Result.failure(ParsingException("Duplicate sowing plan ID $id"))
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
        val fld = "fields"
        val fields = if (spObj.has(fld)) {
            spObj.getJSONArray(fld).let { arr -> (0 until arr.length()).map { arr.getInt(it) } }
        } else {
            tileMap.getTileIdsInRadius(spObj.getInt("location"), spObj.getInt("radius"))
        }
        val filteredFields = fields.filter {
            farmFields.contains(it)
        }
        if (filteredFields.isEmpty()) {
            return Result.failure(ParsingException("SowingPlan must target at least one FIELD tile"))
        }
        val plant = FieldPlantType.valueOf(spObj.getString("plant"))
        val sowingMachines = machines.filter { it.actions.contains(ActionType.SOWING) && it.plants.contains(plant) }
        if (sowingMachines.isEmpty()) {
            return Result.failure(ParsingException("No machine available for sowing plant $plant"))
        }
        val id = spObj.getInt(Constants.ID)
        val tick = spObj.getInt("tick")
        return Result.success(SowingPlan(id, tick, plant, filteredFields))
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
