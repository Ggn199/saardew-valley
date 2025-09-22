package de.unisaarland.cs.se.selab.parser

import de.unisaarland.cs.se.selab.incidents.Incident
import de.unisaarland.cs.se.selab.farm.Farm
import de.unisaarland.cs.se.selab.map.TileMap
import de.unisaarland.cs.se.selab.CloudHandler
import de.unisaarland.cs.se.selab.SimulationData
import de.unisaarland.cs.se.selab.Logger
import de.unisaarland.cs.se.selab.map.TileType

/** A parser to parse the JSON files and create the simulation objects */
class Parser {
    /**
     * Parses the given JSON files and creates the simulation objects.
     *
     * @param mapJsonFilePath The path to the map JSON file.
     * @param farmJsonFilePath The path to the farm JSON file.
     * @param scenarioJsonFilePath The path to the scenario JSON file.
     */
    fun parse(mapJsonFilePath: String, farmJsonFilePath: String, scenarioJsonFilePath: String)
            : Result<Pair<SimulationData, CloudHandler>> {
        val mapJsonFile = java.io.File(mapJsonFilePath).readText()
        val farmJsonFile = java.io.File(farmJsonFilePath).readText()
        val scenarioJsonFile = java.io.File(scenarioJsonFilePath).readText()


        val tileMap = parseMap(mapJsonFile).getOrElse { e ->
            Logger.logInvalidFile(mapJsonFile)
            return Result.failure(e)
        }
        Logger.logParsedAndValidated(mapJsonFile)

        val farms = parseFarm(tileMap, farmJsonFile).getOrElse { e ->
            Logger.logInvalidFile(farmJsonFile)
            return Result.failure(e)
        }
        Logger.logParsedAndValidated(farmJsonFile)

        val (incidents, chandler) = parseScenario(scenarioJsonFile, tileMap, farms).getOrElse { e ->
            Logger.logInvalidFile(scenarioJsonFile)
            return Result.failure(e)
        }
        Logger.logParsedAndValidated(scenarioJsonFile)

        val simData = SimulationData(tileMap, farms, incidents, chandler)

        return Result.success(Pair(simData, chandler))
    }

    /**
     * Parses the map JSON file and creates the TileMap object.
     */
    private fun parseMap(mapJsonFile: String): Result<TileMap> {
        val mapParser = MapParser()
        return mapParser.parseMap(mapJsonFile)
    }


    /**
     * Parses the farm JSON file and creates the list of Farm objects.
     */
    private fun parseFarm(tileMap: TileMap, farmJsonFile: String): Result<MutableList<Farm>> {
        val farmParser = FarmParser()
        return farmParser.parseFarms(farmJsonFile, tileMap)
    }

    /**
     * Parses the scenario JSON file and creates the list of Incident objects and CloudHandler.
     */
    private fun parseScenario(
        scenarioJsonFile: String,
        tileMap: TileMap,
        farms: MutableList<Farm>
    ): Result<Pair<MutableList<Incident>, CloudHandler>> {
        val scenarioParser = ScenarioParser()
        return scenarioParser.parseScenario(scenarioJsonFile, tileMap, farms)
    }

    /** Cross Validation functions **/
    fun crossValidate(
        tileMap: TileMap,
        farms: List<Farm>,
        incidents: List<Incident>
    ): Result<Boolean> {
        crossValidationOnTiles(tileMap).onFailure { return Result.failure(it) }
        crossValidationOnFarms(tileMap, farms).onFailure { return Result.failure(it) }
        crossValidationAdjacentTilesCategory(tileMap).onFailure { return Result.failure(it) }
        crossValidationOnFarmsAndTiles(tileMap, farms).onFailure { return Result.failure(it) }
        crossValidationBrokenMachineExistInFarms(farms, incidents).onFailure { return Result.failure(it) }
        crossValidateFarmsAndTheirSowingPlans(farms).onFailure { return Result.failure(it) }
        crossValidationIncidents(incidents).onFailure { return Result.failure(it) }
        crossValidationIncidentsAndMap(incidents, tileMap).onFailure { return Result.failure(it) }
        crossValidateIncidentsAndSowingPlans(incidents, farms).onFailure { return Result.failure(it) }
        return Result.success(true)
    }

    fun crossValidationOnTiles(tileMap: TileMap): Result<Boolean> {
        for (tile in tileMap.idToTile.values) {
            val type = tile.type
            val notAllowedAdjacentTypes = when (type) {
                TileType.FOREST -> setOf(TileType.VILLAGE)
                TileType.ROAD -> setOf(TileType.FOREST)
                TileType.MEADOW, TileType.FARMSTEAD -> setOf(TileType.FARMSTEAD, TileType.MEADOW)
                TileType.VILLAGE -> setOf(TileType.FOREST)
                else -> emptySet()
            }
            if (notAllowedAdjacentTypes.isNotEmpty()) {continue }
            val adjacentTiles = tileMap.getAdjacentTiles(tile)
            if (adjacentTiles.any { it.type in notAllowedAdjacentTypes }) {
                return Result.failure(ValidationException("Tile ${tile.id} of type $type has invalid adjacent tile type."))
            }
        }
        return Result.success(true)
    }

    fun crossValidationOnFarms(tileMap: TileMap, farms: List<Farm>): Result<Boolean> {
        for (farm in farms) {
            for (farmsteadId in farm.farmsteads) {
                val tile = tileMap.idToTile[farmsteadId]
                if (tile == null || tile.type != TileType.FARMSTEAD) return Result.failure(ValidationException("Farmstead ID $farmsteadId is invalid for farm ${farm.id}"))
            }
            for (fieldId in farm.fields) {
                val tile = tileMap.idToTile[fieldId]
                if (tile == null || tile.type != TileType.FIELD) return Result.failure(ValidationException("Field ID $fieldId is invalid for farm ${farm.id}"))
            }
            for (plantationId in farm.plantations) {
                val tile = tileMap.idToTile[plantationId]
                if (tile == null || tile.type != TileType.PLANTATION) return Result.failure(ValidationException("Plantation ID $plantationId is invalid for farm ${farm.id}"))
            }
        }
        return Result.success(true)
    }

    fun crossValidationAdjacentTilesCategory(tileMap: TileMap): Result<Boolean> {
        for (tile in tileMap.idToTile.values) {
            val adjacentTiles = tileMap.getAdjacentTiles(tile)
            for (adjacent in adjacentTiles) {
                if (tile.type == TileType.VILLAGE && adjacent.type == TileType.VILLAGE) return Result.failure(ValidationException("Adjacent villages found: ${tile.id} and ${adjacent.id}"))
            }
        }
        return Result.success(true)
    }

    fun crossValidationOnFarmsAndTiles(tileMap: TileMap, farms: List<Farm>): Result<Boolean> {
        for (farm in farms) {
            for (fieldId in farm.fields) {
                val tile = tileMap.idToTile[fieldId]
                if (tile == null || tile.type != TileType.FIELD) return Result.failure(ValidationException("Field ID $fieldId is invalid for farm ${farm.id}"))
            }
            for (plantationId in farm.plantations) {
                val tile = tileMap.idToTile[plantationId]
                if (tile == null || tile.type != TileType.PLANTATION) return Result.failure(ValidationException("Plantation ID $plantationId is invalid for farm ${farm.id}"))
            }
        }
        return Result.success(true)
    }

    fun crossValidationBrokenMachineExistInFarms(farms: List<Farm>, incidents: List<Incident>): Result<Boolean> {
        val machineIds = farms.flatMap { it.machines }.map { it.id }.toSet()
        for (incident in incidents) {
            if (incident is de.unisaarland.cs.se.selab.incidents.BrokenMachineIncident) {
                if (incident.machine.id !in machineIds) return Result.failure(ValidationException("BrokenMachineIncident references non-existent machine ID ${incident.machine.id}"))
            }
        }
        return Result.success(true)
    }

    fun crossValidateFarmsAndTheirSowingPlans(farms: List<Farm>): Result<Boolean> {
        for (farm in farms) {
            val fieldIds = farm.fields.toSet()
            for (sowingPlan in farm.sowingPlans) {
                if (!sowingPlan.fields.all { it in fieldIds }) return Result.failure(ValidationException("SowingPlan ${sowingPlan.id} in farm ${farm.id} references invalid field IDs."))
            }
        }
        return Result.success(true)
    }

    fun crossValidationIncidents(incidents: List<Incident>): Result<Boolean> {
        val ids = mutableSetOf<Int>()
        for (incident in incidents) {
            if (ids.contains(incident.id)) return Result.failure(ValidationException("Duplicate incident ID ${incident.id}"))
            ids.add(incident.id)
        }
        return Result.success(true)
    }

    fun crossValidationIncidentsAndMap(incidents: List<Incident>, tileMap: TileMap): Result<Boolean> {
        val validTileIds = tileMap.idToTile.keys
        for (incident in incidents) {
            when (incident) {
                is de.unisaarland.cs.se.selab.incidents.CloudCreationIncident -> {
                    if (!incident.tileIdsInRadius.all { it in validTileIds }) return Result.failure(ValidationException("CloudCreationIncident ${incident.id} references invalid tile IDs."))
                }
                is de.unisaarland.cs.se.selab.incidents.AnimalAttackIncident,
                is de.unisaarland.cs.se.selab.incidents.BeeHappyIncident,
                is de.unisaarland.cs.se.selab.incidents.DroughtIncident -> {
                    val tileIds = when (incident) {
                        is de.unisaarland.cs.se.selab.incidents.AnimalAttackIncident -> incident.tileIdsInRadius
                        is de.unisaarland.cs.se.selab.incidents.BeeHappyIncident -> incident.tileIdsInRadius
                        is de.unisaarland.cs.se.selab.incidents.DroughtIncident -> incident.tileIdsInRadius
                        else -> emptyList()
                    }
                    if (!tileIds.all { it in validTileIds }) return Result.failure(ValidationException("Incident ${incident.id} references invalid tile IDs."))
                }
                is de.unisaarland.cs.se.selab.incidents.CityExpansionIncident -> {
                    if (incident.location !in validTileIds) return Result.failure(ValidationException("CityExpansionIncident ${incident.id} references invalid tile ID ${incident.location}."))
                }
            }
        }
        return Result.success(true)
    }

    fun crossValidateIncidentsAndSowingPlans(incidents: List<Incident>, farms: List<Farm>): Result<Boolean> {
        val sowingPlanIds = farms.flatMap { it.sowingPlans }.map { it.id }.toSet()
        for (incident in incidents) {
            // If you have incidents that reference sowing plans, check here
            // Example: if (incident is SowingPlanIncident) { if (incident.sowingPlanId !in sowingPlanIds) return Result.failure(ValidationException("Incident ${incident.id} references invalid sowing plan ID.")) }
        }
        return Result.success(true)
    }

}