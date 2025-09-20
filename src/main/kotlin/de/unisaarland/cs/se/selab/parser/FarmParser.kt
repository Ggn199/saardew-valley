package de.unisaarland.cs.se.selab.parser

import de.unisaarland.cs.se.selab.ActionType
import kotlinx.serialization.json.Json


import com.github.erosb.jsonsKema.SchemaLoader
import com.github.erosb.jsonsKema.ValidatorConfig
import com.github.erosb.jsonsKema.JsonValue

import com.github.erosb.jsonsKema.JsonParser
import com.github.erosb.jsonsKema.Schema
import com.github.erosb.jsonsKema.Validator
import com.github.erosb.jsonsKema.ValidationFailure
import com.github.erosb.jsonsKema.FormatValidationPolicy

import
import java.io.File

import org.json.JSONObject
import org.json.JSONTokener

import de.unisaarland.cs.se.selab.map.TileMap
import de.unisaarland.cs.se.selab.map.TileType
import de.unisaarland.cs.se.selab.farm.Farm
import de.unisaarland.cs.se.selab.farm.Machine
import de.unisaarland.cs.se.selab.farm.SowingPlan
import de.unisaarland.cs.se.selab.plant.FieldPlantType
import de.unisaarland.cs.se.selab.plant.PlantationPlantType
import kotlinx.serialization.json.jsonArray

import org.json.JSONArray


/**
 * Parses farms from a JSON string.
 */

class FarmParserSkema(
    private val rootSchemaPath: String = "src/main/resources/schema/farms.schema",
    private val farmSchemaPath: String = "src/main/resources/schema/farm.schema",
    private val machineSchemaPath: String = "src/main/resources/schema/machine.schema",
    private val sowingPlanSchemaPath: String = "src/main/resources/schema/sowing-plan.schema"
) {
    private val rootSchema: Schema = SchemaLoader(rootSchemaPath).load()
    private val farmSchema: Schema = SchemaLoader(farmSchemaPath).load()
    private val machineSchema: Schema = SchemaLoader(machineSchemaPath).load()
    private val sowingPlanSchema: Schema = SchemaLoader(sowingPlanSchemaPath).load()

    private fun parseFarm(farmValue: JSONObject): Farm {
        val farmValidator: Validator = Validator.create(farmSchema, ValidatorConfig(FormatValidationPolicy.ALWAYS))
        val farmValidation: ValidationFailure? = farmValidator.validate(farmValue)
        require(farmValidation == null) {
            "Invalid farm JSON: $farmValidation"
        }
        val id = farmValue."id"
        val name = farmValue.name
        val farmsteads = (farmValue["farmsteads"]!!.asArray() as List<JsonValue>).map { it.asInt() }
        val fields = (farmValue["fields"]!!.asArray() as List<JsonValue>).map { it.asInt() }
        val plantations = (farmValue["plantations"]!!.asArray() as List<JsonValue>).map { it.asInt() }
        val machines = (farmValue["machines"]!!.asArray() as List<JsonValue>).map { parseMachine(it) }
        val sowingPlans = (farmValue["sowingPlans"]!!.asArray() as List<JsonValue>).map { parseSowingPlan(it) }
        return Farm(id, name, farmsteads, fields, plantations, machines, sowingPlans)
    }

    private fun parseMachine(machineValue: JsonValue): Machine {
        val machineValidator: Validator = Validator.create(machineSchema, ValidatorConfig(FormatValidationPolicy.ALWAYS))
        val machineValidation: ValidationFailure? = machineValidator.validate(machineValue)
        require(machineValidation == null) {
            "Invalid machine JSON: $machineValidation"
        }
        return Machine(
            id = machineValue["id"]!!.asInt(),
            name = machineValue["name"]!!.asString(),
            actions = (machineValue["actions"]!!.asArray() as List<JsonValue>).map { ActionType.valueOf(it.asString()) },
            plants = (machineValue["plants"]!!.asArray() as List<JsonValue>).map { PlantType.valueOf(it.asString()) },
            duration = machineValue["duration"]!!.asInt(),
            location = machineValue["location"]!!.asInt()
        )
    }

    private fun parseSowingPlan(spValue: JsonValue): SowingPlan {
        val sowingPlanValidator: Validator = Validator.create(sowingPlanSchema, ValidatorConfig(FormatValidationPolicy.ALWAYS))
        val sowingPlanValidation: ValidationFailure? = sowingPlanValidator.validate(spValue)
        require(sowingPlanValidation == null) {
            "Invalid sowing plan JSON: $sowingPlanValidation"
        }
        val fields = spValue["fields"]?.asArray()?.let { (it as List<JsonValue>).map { field -> field.asInt() } }
        val location = spValue["location"]?.asInt()
        val radius = spValue["radius"]?.asInt()
        return SowingPlan(
            id = spValue["id"]!!.asInt(),
            tick = spValue["tick"]!!.asInt(),
            plant = PlantType.valueOf(spValue["plant"]!!.asString()),
            fields = fields,
            location = location,
            radius = radius
        )
    }
}

class FarmParser {


    fun parse(jsonString: String, tileMap: TileMap): List<Farm> {
        val json = Json { ignoreUnknownKeys = true }
        val farmDtos = json.decodeFromString<List<FarmDto>>(jsonString)

        val farms = parseFarms(farmDtos, tileMap)
        if (!validateFarmsAndMachines(farms)) {
            throw IllegalArgumentException("Invalid farm-machine relationships")
        }
        return farms
    }

    private fun parseFarms(farmDtos: List<FarmDto>, tileMap: TileMap): List<Farm> {
        val farms = mutableListOf<Farm>()
        for (dto in farmDtos) {
            try {
                farms.add(validateAndCreateFarm(dto, tileMap))
            } catch (e: Exception) {
                println("Farm ${dto.id} skipped: ${e.message}")
            }
        }
        return farms
    }

    private fun validateAndCreateFarm(dto: FarmDto, tileMap: TileMap): Farm {
        validateParameters(dto)
        if (!validateFarmHasAtLeastOneFarmstead(dto)) {
            throw IllegalArgumentException("Farm ${dto.id} must have at least one farmstead")
        }
        if (!validateAtLeastOneMachineExistInFarm(dto)) {
            throw IllegalArgumentException("Farm ${dto.id} must have at least one machine")
        }

        val machines = parseMachines(dto.machines, tileMap)
        val sowingPlans = parseSowingPlans(dto.sowingPlans)

        return Farm(
            id = dto.id,
            name = dto.name,
            farmsteads = dto.farmsteads,
            fields = dto.fields,
            plantations = dto.plantations,
            machines = machines,
            sowingPlans = sowingPlans
        )
    }

    private fun validateParameters(dto: FarmDto) {
        if (dto.id < 0) throw IllegalArgumentException("Invalid farm id ${dto.id}")
        if (dto.name.isBlank()) throw IllegalArgumentException("Farm must have a non-empty name")
    }

    private fun validateFarmHasAtLeastOneFarmstead(dto: FarmDto): Boolean =
        dto.farmsteads.isNotEmpty()

    private fun validateAtLeastOneMachineExistInFarm(dto: FarmDto): Boolean =
        dto.machines.isNotEmpty()

    private fun parseSowingPlans(dtos: List<SowingPlanDto>): List<SowingPlan> {
        val plans = mutableListOf<SowingPlan>()
        for (dto in dtos) {
            try {
                plans.add(validateAndCreateSowingPlan(dto))
            } catch (e: Exception) {
                println("SowingPlan ${dto.id} skipped: ${e.message}")
            }
        }
        return plans
    }

    private fun validateAndCreateSowingPlan(dto: SowingPlanDto): SowingPlan {
        validateParameters(dto)
        if (!validateAtLeastOneFieldExistInSowingPlan(dto) &&
            (dto.location == null || dto.radius == null)
        ) {
            throw IllegalArgumentException("SowingPlan ${dto.id} must specify either fields or location+radius")
        }

        return if (dto.fields != null) {
            SowingPlan.FieldPlan(
                id = dto.id,
                tick = dto.tick,
                plant = FieldPlantType.valueOf(dto.plant),
                fields = dto.fields
            )
        } else {
            SowingPlan.LocationPlan(
                id = dto.id,
                tick = dto.tick,
                plant = FieldPlantType.valueOf(dto.plant),
                location = dto.location!!,
                radius = dto.radius!!
            )
        }
    }

    private fun validateParameters(dto: SowingPlanDto) {
        if (dto.id < 0) throw IllegalArgumentException("Invalid sowing plan id ${dto.id}")
        if (dto.tick < 0) throw IllegalArgumentException("Invalid tick ${dto.tick}")
        if (dto.plant.isBlank()) throw IllegalArgumentException("SowingPlan ${dto.id} missing plant")
    }

    private fun validateAtLeastOneFieldExistInSowingPlan(dto: SowingPlanDto, tileMap: TileMap): Boolean =
        if (dto.fields != null) {
            for (field in dto.fields) {
                if (tileMap.getTileById(field).tileType == TileType.FIELD) return true
            }
        else for (field in tileMap.getTilesInRadius.fields){
                if (tileMap.getTileById(field).tileType == TileType.FIELD) return true
            }

    private fun parseMachines(machineDtos: List<MachineDto>, tileMap: TileMap): List<Machine> {
        val machines = mutableListOf<Machine>()
        for (machineDto in machineDtos) {
            try {
                machines.add(validateAndCreateMachine(machineDto, tileMap))
            } catch (e: Exception) {
                println("Machine ${machineDto.id} skipped: ${e.message}")
            }
        }
        return machines
    }

    private fun validateActions(machineDto: MachineDto): Boolean {
        for (action in machineDto.actions) {
            if (!ActionType.entries.map { it.name }.contains(action)) {
                return false
            } else return true
        }
    }

    private fun validateAndCreateMachine(machineDto: MachineDto, tileMap: TileMap): Machine {
        if (!validateActions(machineDto)) {
            throw IllegalArgumentException("Machine ${machineDto.id} has invalid actions")
        }
        if (!validateInitialLocationFarmstead(machineDto, tileMap)) {
            throw IllegalArgumentException("Machine ${machineDto.id} must start at a valid farmstead")
        }

        val actions = machineDto.actions.map { ActionType.valueOf(it) }
        val plants = machineDto.plants.map { plant ->
            when {
                FieldPlantType.entries.map { it.name }.contains(plant) -> FieldPlantType.valueOf(plant)
                PlantationPlantType.entries.map { it.name }.contains(plant) -> PlantationPlantType.valueOf(plant)
                else -> throw IllegalArgumentException("Unknown plant type $plant for machine ${machineDto.id}")
            }
        }

        return Machine(
            machineDto.id,
            machineDto.name,
            actions,
            machineDto.duration,
            plants,
            machineDto.location,
            machineDto.location
        )
    }

    private fun validateInitialLocationFarmstead(dto: MachineDto, tileMap: TileMap): Boolean {
        return tileMap.getTileById(dto.location)?.type == TileType.FARMSTEAD }
    }

    private fun validateFarmsAndMachines(farms: List<Farm>): Boolean =
        farms.all { validateAtLeastOneMachineExistForSowingPlan(it) }

    private fun validateAtLeastOneMachineExistForSowingPlan(farm: Farm): Boolean {
        if (farm.sowingPlans.isEmpty()) return true
        return farm.machines.isNotEmpty()
    }
}
