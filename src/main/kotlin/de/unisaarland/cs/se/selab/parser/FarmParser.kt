package de.unisaarland.cs.se.selab.parser

import de.unisaarland.cs.se.selab.Constants
import de.unisaarland.cs.se.selab.ActionType
import de.unisaarland.cs.se.selab.farm.Farm
import de.unisaarland.cs.se.selab.farm.Machine
import de.unisaarland.cs.se.selab.farm.SowingPlan
import de.unisaarland.cs.se.selab.plant.FieldPlantType
import de.unisaarland.cs.se.selab.plant.PlantationPlantType
import com.github.erosb.jsonsKema.SchemaLoader
import com.github.erosb.jsonsKema.ValidatorConfig
import com.github.erosb.jsonsKema.JsonValue
import com.github.erosb.jsonsKema.JsonParser
import com.github.erosb.jsonsKema.Schema
import com.github.erosb.jsonsKema.Validator
import com.github.erosb.jsonsKema.ValidationFailure
import com.github.erosb.jsonsKema.FormatValidationPolicy
import de.unisaarland.cs.se.selab.map.TileMap
import de.unisaarland.cs.se.selab.map.TileType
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
        val farmsSchemaPath: String = "src/main/resources/schema/farms.schema"
        val farmsSchema: Schema = SchemaLoader(farmsSchemaPath).load()

        val farmsJsonValue: JsonValue = JsonParser(jsonString).parse()

        val farmsValidator = Validator.create(farmsSchema, ValidatorConfig(FormatValidationPolicy.ALWAYS))
        val farmsValidation: ValidationFailure? = farmsValidator.validate(farmsJsonValue)
        if (farmsValidation != null) {
            return Result.failure(ParsingException(farmsValidation.message))
        }
        val farmsJson = JSONObject(jsonString)
        val farmsJsonArray = farmsJson.getJSONArray("farms")
        val farms = mutableListOf<Farm>()
        for (idx in 0 until farmsJsonArray.length()) {
            val farmObj = farmsJsonArray.getJSONObject(idx)
            val farmID = farmObj.getInt(Constants.ID)
            if (farms.any { it.id == farmID }) {
                return Result.failure(ParsingException("Duplicate farm ID ${farmID}"))
            }
            val farmResult = parseFarm(farmObj, tileMap)
            if (farmResult.isFailure) {
                return Result.failure(farmResult.exceptionOrNull()!!)
            }
            val farm = farmResult.getOrNull()!!
            farms.add(farm)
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
    private fun parseFarm(farmObj: JSONObject, tileMap: TileMap): Result<Farm> {
        val farmSchemaPath: String = "src/main/resources/schema/farm.schema"
        val farmSchema: Schema = SchemaLoader(farmSchemaPath).load()
        val farmJsonValue: JsonValue = JsonParser(farmObj.toString()).parse()
        val farmValidator: Validator = Validator.create(farmSchema, ValidatorConfig(FormatValidationPolicy.ALWAYS))
        val farmValidation: ValidationFailure? = farmValidator.validate(farmJsonValue)
        val valErrors = mutableListOf<String>()
        if (farmValidation != null) {
            return Result.failure(ParsingException(farmValidation.message))
        }
        val id = farmObj.getInt(Constants.ID)
        val name = farmObj.getString("name")
        val farmsteads = farmObj.getJSONArray("farmsteads").let { arr -> (0 until arr.length()).map { arr.getInt(it) } }
        if (farmsteads.isEmpty()) {
            valErrors.add("Farm must have at least one farmstead")
        }
        for (farmsteadIdx in 0 until farmsteads.size) {
            val farmsteadId = farmsteads[farmsteadIdx]
            if (tileMap.getTileById(farmsteadId)?.type != TileType.FARMSTEAD) {
               valErrors.add("Farmstead ID $farmsteadId is not a FARMSTEAD tile")
            }
        }
        val fields = farmObj.getJSONArray("fields").let { arr -> (0 until arr.length()).map { arr.getInt(it) } }
        for (field in fields) {
            if (tileMap.getTileById(field)?.type != TileType.FIELD) {
                valErrors.add("Field ID $field is not a FIELD tile")
            }
        }
        val plantations = farmObj.getJSONArray("plantations").
        let { arr -> (0 until arr.length()).map { arr.getInt(it) } }

        if (plantations.isEmpty() && fields.isEmpty()) {
            valErrors.add("Farm must have at least one field or plantation")
        }

        if (valErrors.isNotEmpty()) {
            return Result.failure(ValidationException(valErrors[0]))
        }

        val machinesArray = farmObj.getJSONArray("machines")
        val machinesResult = parseMachines(machinesArray, farmsteads)
        if (machinesResult.isFailure) {
            return Result.failure(machinesResult.exceptionOrNull()!!)
        }
        val machines = machinesResult.getOrNull()!!

        val sowingPlansArray = farmObj.getJSONArray("sowingPlans")
        val sowingPlansResult = parseSowingPlans(sowingPlansArray, tileMap, machines, fields)
        if (sowingPlansResult.isFailure) {
            return Result.failure(sowingPlansResult.exceptionOrNull()!!)
        }
        val sowingPlans = sowingPlansResult.getOrNull()!!

        return Result.success(Farm(id, name, farmsteads, fields, plantations, machines, sowingPlans))
    }

    private fun parseMachines(machinesArray: JSONArray, farmsteads: List<Int>): Result<List<Machine>> {
        val machines = mutableListOf<Machine>()
        for (i in 0 until machinesArray.length()) {
            val machineObj = machinesArray.getJSONObject(i)
            val mID = machineObj.getInt(Constants.ID)
            if (machines.any { it.id == mID }) {
                return Result.failure(ParsingException("Duplicate machine ID $mID"))
            }
            val machinesResult = parseMachine(machineObj, farmsteads)
            if (machinesResult.isFailure) {
                return Result.failure(machinesResult.exceptionOrNull()!!)
            }
            machines.add(machinesResult.getOrNull()!!)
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
    private fun parseMachine(machineObj: JSONObject, farmsteads : List<Int>): Result<Machine> {
        val machineSchemaPath: String = "src/main/resources/schema/machine.schema"
        val machineSchema: Schema = SchemaLoader(machineSchemaPath).load()
        val machineValidator: Validator = Validator.
        create(machineSchema, ValidatorConfig(FormatValidationPolicy.ALWAYS))
        val machineValidation: ValidationFailure? = machineValidator.validate(JsonParser(machineObj.toString()).parse())
        if (machineValidation != null) {
            return Result.failure(ParsingException(machineValidation.message))
        }
        val location = machineObj.getInt("location")
        if (!farmsteads.contains(location)) {
            return Result.failure(ParsingException("Machine location $location is not in farmsteads $farmsteads"))
        }
        val id = machineObj.getInt(Constants.ID)
        val name = machineObj.getString("name")
        val actions = machineObj.getJSONArray("actions").
        let { arr -> (0 until arr.length()).map { ActionType.valueOf(arr.getString(it)) } }
        val plants = machineObj.getJSONArray("plants").let { arr -> (0 until arr.length()).map { plantStr ->
            val plant = arr.getString(plantStr)
            if (FieldPlantType.entries.map { it.name }.contains(plant)) {
                FieldPlantType.valueOf(plant)
            } else {
                PlantationPlantType.valueOf(plant)
            }
        } }
        val duration = machineObj.getInt("duration")
        return Result.success(Machine(id, name, actions, duration, plants, location))
    }


    private fun parseSowingPlans
            (sowingPlansArray: JSONArray, tileMap: TileMap,
             machines: List<Machine>, fields: List<Int>): Result<List<SowingPlan>> {
        val sowingPlans = mutableListOf<SowingPlan>()
        for (i in 0 until sowingPlansArray.length()) {
            val sowingPlanObj = sowingPlansArray.getJSONObject(i)
            val sPiD = sowingPlanObj.getInt(Constants.ID)
            if (sowingPlans.any { it.id == sPiD }) {
                return Result.failure(ParsingException("Duplicate sowing plan ID $sPiD"))
            }
            val sowingPlanResult = parseSowingPlan(sowingPlanObj, tileMap, machines, fields)
            if (sowingPlanResult.isFailure) {
                return Result.failure(sowingPlanResult.exceptionOrNull()!!)
            }
            sowingPlans.add(sowingPlanResult.getOrNull()!!)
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
    private fun parseSowingPlan
                (spObj: JSONObject, tileMap: TileMap, machines: List<Machine>,
                 farmFields: List<Int>): Result<SowingPlan> {
        val sPSchemaPath: String = "src/main/resources/schema/sowing-plan.schema"
        val sPSchema: Schema = SchemaLoader(sPSchemaPath).load()
        val sPJsonVal : JsonValue = JsonParser(spObj.toString()).parse()
        val sPValidator: Validator = Validator.create(sPSchema, ValidatorConfig(FormatValidationPolicy.ALWAYS))
        val sPValidation: ValidationFailure? = sPValidator.validate(sPJsonVal)
        if (sPValidation != null) {
            return Result.failure(ParsingException(sPValidation.message))
        }
        val fld = "fields"
        val fields = if (spObj.has(fld)) {
            spObj.getJSONArray(fld).let { arr -> (0 until arr.length()).map { arr.getInt(it) } }
        } else {
            tileMap.getTileIdsInRadius(spObj.getInt("location"), spObj.getInt("radius"))
        }
        val filteredFields = fields.filter {farmFields.contains(it)}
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
}
