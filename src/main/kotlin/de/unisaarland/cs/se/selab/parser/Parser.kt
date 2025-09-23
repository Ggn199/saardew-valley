package de.unisaarland.cs.se.selab.parser

import de.unisaarland.cs.se.selab.CloudHandler
import de.unisaarland.cs.se.selab.Logger
import de.unisaarland.cs.se.selab.SimulationData
import de.unisaarland.cs.se.selab.farm.Farm
import de.unisaarland.cs.se.selab.incidents.CityExpansionIncident
import de.unisaarland.cs.se.selab.incidents.Incident
import de.unisaarland.cs.se.selab.map.TileMap
import de.unisaarland.cs.se.selab.map.TileType
import java.io.File

/** A parser to parse the JSON files and create the simulation objects */
class Parser {
    /**
     * Parses the given JSON files and creates the simulation objects.
     *
     * @param mapJsonFilePath The path to the map JSON file.
     * @param farmJsonFilePath The path to the farm JSON file.
     * @param scenarioJsonFilePath The path to the scenario JSON file.
     */
    fun parse(
        mapJsonFilePath: String,
        farmJsonFilePath: String,
        scenarioJsonFilePath: String
    ): Result<SimulationData> {
        val mapJsonFile = java.io.File(mapJsonFilePath).readText()
        val farmJsonFile = java.io.File(farmJsonFilePath).readText()
        val scenarioJsonFile = java.io.File(scenarioJsonFilePath).readText()

        val tileMap = parseMap(mapJsonFile).getOrElse { e ->
            Logger.logInvalidFile(File(mapJsonFilePath).name)
            return Result.failure(e)
        }

        val farms = parseFarm(tileMap, farmJsonFile).getOrElse { e ->
            Logger.logInvalidFile(File(farmJsonFilePath).name)
            return Result.failure(e)
        }

        val (incidents, chandler) = parseScenario(scenarioJsonFile, tileMap, farms).getOrElse { e ->
            Logger.logInvalidFile(File(scenarioJsonFilePath).name)
            return Result.failure(e)
        }

        crossValidate(tileMap, farms, incidents).onFailure { e ->
            Logger.logInvalidFile(File(mapJsonFilePath).name)
            Logger.logInvalidFile(File(farmJsonFilePath).name)
            Logger.logInvalidFile(File(scenarioJsonFilePath).name)
            return Result.failure(e)
        }

        Logger.logParsedAndValidated(File(mapJsonFilePath).name)
        Logger.logParsedAndValidated(File(farmJsonFilePath).name)
        Logger.logParsedAndValidated(File(scenarioJsonFilePath).name)

        val simData = SimulationData(tileMap, farms, incidents, chandler)

        return Result.success(simData)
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
    private fun crossValidate(tileMap: TileMap, farms: List<Farm>, incidents: List<Incident>): Result<Boolean> {
        validateMap(tileMap).onFailure { return Result.failure(it) }
        validateFarms(tileMap, farms).onFailure { return Result.failure(it) }
        validateScenario(tileMap, farms, incidents).onFailure { return Result.failure(it) }
        return Result.success(true)
    }

    /**
     * Validates the map structure and tile adjacency rules.
     */
    fun validateMap(tileMap: TileMap): Result<Boolean> {
        crossValidationOnTiles(tileMap).onFailure { return Result.failure(it) }
        crossValidationAdjacentTilesCategory(tileMap).onFailure { return Result.failure(it) }
        return Result.success(true)
    }

    /**
     * Validates farm references, sowing plans, and machine existence.
     */
    fun validateFarms(tileMap: TileMap, farms: List<Farm>): Result<Boolean> {
        crossValidationOnFarms(tileMap, farms).onFailure { return Result.failure(it) }
        crossValidationOnFarmsAndTiles(tileMap, farms).onFailure { return Result.failure(it) }
        crossValidateFarmsAndTheirSowingPlans(farms).onFailure { return Result.failure(it) }
        return Result.success(true)
    }

    /**
     * Validates scenario, their uniqueness, and their references to map and farms.
     */
    fun validateScenario(tileMap: TileMap, farms: List<Farm>, incidents: List<Incident>): Result<Boolean> {
        crossValidationBrokenMachineExistInFarms(farms, incidents).onFailure { return Result.failure(it) }
        crossValidationIncidents(incidents).onFailure { return Result.failure(it) }
        crossValidationIncidentsAndMap(incidents, tileMap).onFailure { return Result.failure(it) }
        crossValidateIncidentsAndSowingPlans(incidents, farms).onFailure { return Result.failure(it) }
        return Result.success(true)
    }

    /**
     * Validates that no invalid adjacent tile types exist.
     * E.g., no FOREST next to VILLAGE, no ROAD next to FOREST, no FARMSTEAD next to FARMSTEAD or MEADOW next to MEADOW.
     */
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
            if (notAllowedAdjacentTypes.isNotEmpty()) {
                continue
            }
            val adjacentTiles = tileMap.getAdjacentTiles(tile)
            if (adjacentTiles.any { it.type in notAllowedAdjacentTypes }) {
                return Result.failure(
                    ValidationException("Tile ${tile.id} of type $type has invalid adjacent tile type.")
                )
            }
        }
        return Result.success(true)
    }

    private fun validateFarmsteads(tileMap: TileMap, farm: Farm): Result<Boolean> {
        for (farmsteadId in farm.farmsteads) {
            val tile = tileMap.idToTile[farmsteadId]
            if (tile == null || tile.type != TileType.FARMSTEAD) {
                return Result.failure(ValidationException("Farmstead ID $farmsteadId is invalid for farm ${farm.id}"))
            }
        }
        return Result.success(true)
    }

    private fun validateFields(tileMap: TileMap, farm: Farm): Result<Boolean> {
        for (fieldId in farm.fields) {
            val tile = tileMap.idToTile[fieldId]
            if (tile == null || tile.type != TileType.FIELD) {
                return Result.failure(ValidationException("Field ID $fieldId is invalid for farm ${farm.id}"))
            }
        }
        return Result.success(true)
    }

    private fun validatePlantations(tileMap: TileMap, farm: Farm): Result<Boolean> {
        for (plantationId in farm.plantations) {
            val tile = tileMap.idToTile[plantationId]
            if (tile == null || tile.type != TileType.PLANTATION) {
                return Result.failure(ValidationException("Plantation ID $plantationId is invalid for farm ${farm.id}"))
            }
        }
        return Result.success(true)
    }

    /**
     * Validates that all farmsteads, fields, and plantations referenced in
     * farms exist in the tile map and are of correct type.
     */
    fun crossValidationOnFarms(tileMap: TileMap, farms: List<Farm>): Result<Boolean> {
        for (farm in farms) {
            validateFarmsteads(tileMap, farm).onFailure { return Result.failure(it) }
            validateFields(tileMap, farm).onFailure { return Result.failure(it) }
            validatePlantations(tileMap, farm).onFailure { return Result.failure(it) }
        }
        return Result.success(true)
    }

    /**
     * Validates that no two villages are adjacent to each other.
     */
    fun crossValidationAdjacentTilesCategory(tileMap: TileMap): Result<Boolean> {
        for (tile in tileMap.idToTile.values) {
            val adjacentTiles = tileMap.getAdjacentTiles(tile)
            for (adjacent in adjacentTiles) {
                if (tile.type == TileType.VILLAGE && adjacent.type == TileType.VILLAGE) {
                    return Result.failure(ValidationException("Adjacent villages found: ${tile.id} and ${adjacent.id}"))
                }
            }
        }
        return Result.success(true)
    }

    /**
     * Validates that all fields and plantations referenced in farms exist in the tile map and are of correct type.
     */
    fun crossValidationOnFarmsAndTiles(tileMap: TileMap, farms: List<Farm>): Result<Boolean> {
        for (farm in farms) {
            for (fieldId in farm.fields) {
                val tile = tileMap.idToTile[fieldId]
                if (tile == null || tile.type != TileType.FIELD) {
                    return Result.failure(ValidationException("Field ID $fieldId is invalid for farm ${farm.id}"))
                }
            }
            for (plantationId in farm.plantations) {
                val tile = tileMap.idToTile[plantationId]
                if (tile == null || tile.type != TileType.PLANTATION) {
                    return Result.failure(
                        ValidationException("Plantation ID $plantationId is invalid for farm ${farm.id}")
                    )
                }
            }
        }
        return Result.success(true)
    }

    /**
     * Validates that all machines referenced in BrokenMachineIncidents exist in the farms.
     */
    fun crossValidationBrokenMachineExistInFarms(farms: List<Farm>, incidents: List<Incident>): Result<Boolean> {
        val machineIds = farms.flatMap { it.machines }.map { it.id }.toSet()
        for (incident in incidents) {
            if (incident is de.unisaarland.cs.se.selab.incidents.BrokenMachineIncident) {
                if (incident.machine.id !in machineIds) {
                    return Result.failure(
                        ValidationException(
                            "BrokenMachineIncident references non-existent machine ID ${incident.machine.id}"
                        )
                    )
                }
            }
        }
        return Result.success(true)
    }

    /**
     * Validates that all fields referenced in a farm's sowing plans belong to that farm.
     */
    fun crossValidateFarmsAndTheirSowingPlans(farms: List<Farm>): Result<Boolean> {
        for (farm in farms) {
            val fieldIds = farm.fields.toSet()
            for (sowingPlan in farm.sowingPlans) {
                if (!sowingPlan.fields.all { it in fieldIds }) {
                    return Result.failure(
                        ValidationException(
                            "SowingPlan ${sowingPlan.id} in farm ${farm.id} references invalid field IDs."
                        )
                    )
                }
            }
        }
        return Result.success(true)
    }

    /**
     * Validates that all incident IDs are unique.
     */
    fun crossValidationIncidents(incidents: List<Incident>): Result<Boolean> {
        val ids = mutableSetOf<Int>()
        for (incident in incidents) {
            if (!ids.add(incident.id)) {
                return Result.failure(
                    ValidationException(
                        "Duplicate incident ID ${incident.id}"
                    )
                )
            }
        }
        return Result.success(true)
    }

    /**
     * Validates that incidents referencing tiles do so correctly.
     * Only CloudCreationIncident is checked for valid tile IDs.
     */
    fun crossValidationIncidentsAndMap(incidents: List<Incident>, tileMap: TileMap): Result<Boolean> {
        val cityExps = incidents.filterIsInstance<CityExpansionIncident>()
        val locationsUntilTick = mutableSetOf<Int>()
        for (cityExp in cityExps) {
            val tile = tileMap.getTileById(cityExp.location) ?: return Result.failure(
                ValidationException("CityExpansionIncident ${cityExp.id} references invalid tile ID.")
            )
            val neighbourTiles = tileMap.getAdjacentTiles(tile)
            if (neighbourTiles.none { it.type == TileType.VILLAGE }) {
                if (neighbourTiles.none { it.id in locationsUntilTick }) {
                    return Result.failure(
                        ValidationException(
                            "CityExpansionIncident ${cityExp.id} is not adjacent to a village or previous expansion."
                        )
                    )
                }
            }
        }
        return Result.success(true)
    }

    /**
     * Validates that incidents referencing sowing plans do so correctly.
     * Fails if a sowing plan's fields are all affected by CityExpansionIncidents.
     */
    fun crossValidateIncidentsAndSowingPlans(incidents: List<Incident>, farms: List<Farm>): Result<Boolean> {
        val cityExpansionTileIds = incidents.filterIsInstance<CityExpansionIncident>().map { it.location }.toSet()
        for (farm in farms) {
            for (sowingPlan in farm.sowingPlans) {
                if (sowingPlan.fields.all { it in cityExpansionTileIds }) {
                    return Result.failure(
                        ValidationException(
                            "SowingPlan ${sowingPlan.id} in farm ${farm.id} is " +
                                "fully affected by CityExpansion (all its tiles are affected)."
                        )
                    )
                }
            }
        }
        return Result.success(true)
    }
}
