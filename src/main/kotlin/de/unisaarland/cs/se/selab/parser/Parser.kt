package de.unisaarland.cs.se.selab.parser

import de.unisaarland.cs.se.selab.incidents.Incident
import de.unisaarland.cs.se.selab.farm.Farm
import de.unisaarland.cs.se.selab.map.TileMap
import de.unisaarland.cs.se.selab.CloudHandler
import de.unisaarland.cs.se.selab.SimulationData
import de.unisaarland.cs.se.selab.Logger
import de.unisaarland.cs.se.selab.map.TileType
import de.unisaarland.cs.se.selab.parser.scenarioparser.ScenarioParser

/** A parser to parse the JSON files and create the simulation objects */
class Parser {
    /**
     * Parses the given JSON files and creates the simulation objects.
     *
     * @param mapJsonFile The path to the map JSON file.
     * @param farmJsonFile The path to the farm JSON file.
     * @param scenarioJsonFile The path to the scenario JSON file.
     */
    fun parse(mapJsonFile: String, farmJsonFile: String, scenarioJsonFile: String)
            : Result<Pair<SimulationData, CloudHandler>> {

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
    ): Boolean {
        return crossValidationOnTiles(tileMap)
                && crossValidationOnFarms(tileMap, farms)
                && crossValidationAdjacentTilesCategory(tileMap)
                && crossValidationOnFarmsAndTiles(tileMap, farms)
                && crossValidationBrokenMachineExistInFarms(farms, incidents)
                && crossValidateFarmsAndTheirSowingPlans(farms)
                && crossValidationIncidents(incidents)
                && crossValidationIncidentsAndMap(incidents, tileMap)
                && crossValidateIncidentsAndSowingPlans(incidents, farms)
    }

    fun crossValidationOnTiles(tileMap: TileMap): Boolean {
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
                    return false
                }
            }
        return true
    }

    fun crossValidationOnFarms(tileMap: TileMap, farms: List<Farm>): Boolean {
        for (farm in farms) {
            for (farmsteadId in farm.farmsteads) {
                val tile = tileMap.idToTile[farmsteadId]
                if (tile == null || tile.type != TileType.FARMSTEAD) return false
            }
            for (fieldId in farm.fields) {
                val tile = tileMap.idToTile[fieldId]
                if (tile == null || tile.type != TileType.FIELD) return false
            }
            for (plantationId in farm.plantations) {
                val tile = tileMap.idToTile[plantationId]
                if (tile == null || tile.type != TileType.PLANTATION) return false
            }
        }
        return true
    }

    fun crossValidationAdjacentTilesCategory(tileMap: TileMap): Boolean {
        for (tile in tileMap.idToTile.values) {
            val adjacentTiles = tileMap.getAdjacentTiles(tile)
            for (adjacent in adjacentTiles) {
                // Example: no two adjacent villages
                if (tile.type == TileType.VILLAGE && adjacent.type == TileType.VILLAGE) return false
            }
        }
        return true
    }

    fun crossValidationOnFarmsAndTiles(tileMap: TileMap, farms: List<Farm>): Boolean {
        for (farm in farms) {
            for (fieldId in farm.fields) {
                val tile = tileMap.idToTile[fieldId]
                if (tile == null || tile.type != TileType.FIELD) return false
            }
            for (plantationId in farm.plantations) {
                val tile = tileMap.idToTile[plantationId]
                if (tile == null || tile.type != TileType.PLANTATION) return false
            }
        }
        return true
    }

    fun crossValidationBrokenMachineExistInFarms(farms: List<Farm>, incidents: List<Incident>): Boolean {
        val machineIds = farms.flatMap { it.machines }.map { it.id }.toSet()
        for (incident in incidents) {
            if (incident is de.unisaarland.cs.se.selab.incidents.BrokenMachineIncident) {
                if (incident.machine.id !in machineIds) return false
            }
        }
        return true
    }

    fun crossValidateFarmsAndTheirSowingPlans(farms: List<Farm>): Boolean {
        for (farm in farms) {
            val fieldIds = farm.fields.toSet()
            for (sowingPlan in farm.sowingPlans) {
                if (!sowingPlan.fields.all { it in fieldIds }) return false
            }
        }
        return true
    }

    fun crossValidationIncidents(incidents: List<Incident>): Boolean {
        val ids = mutableSetOf<Int>()
        for (incident in incidents) {
            if (ids.contains(incident.id)) return false
            ids.add(incident.id)
            // Optionally check for valid types if needed
        }
        return true
    }

    fun crossValidationIncidentsAndMap(incidents: List<Incident>, tileMap: TileMap): Boolean {
        val validTileIds = tileMap.idToTile.keys
        for (incident in incidents) {
            when (incident) {
                is de.unisaarland.cs.se.selab.incidents.CloudCreationIncident -> {
                    if (!incident.tileIds.all { it in validTileIds }) return false
                }
                is de.unisaarland.cs.se.selab.incidents.AnimalAttackIncident,
                is de.unisaarland.cs.se.selab.incidents.BeeHappyIncident,
                is de.unisaarland.cs.se.selab.incidents.DroughtIncident -> {
                    val tileIds = when (incident) {
                        is de.unisaarland.cs.se.selab.incidents.AnimalAttackIncident -> incident.tileIds
                        is de.unisaarland.cs.se.selab.incidents.BeeHappyIncident -> incident.tileIds
                        is de.unisaarland.cs.se.selab.incidents.DroughtIncident -> incident.tileIds
                        else -> emptyList()
                    }
                    if (!tileIds.all { it in validTileIds }) return false
                }
                is de.unisaarland.cs.se.selab.incidents.CityExpansionIncident -> {
                    if (incident.tileId !in validTileIds) return false
                }
            }
        }
        return true
    }

    fun crossValidateIncidentsAndSowingPlans(incidents: List<Incident>, farms: List<Farm>): Boolean {
        val sowingPlanIds = farms.flatMap { it.sowingPlans }.map { it.id }.toSet()
        for (incident in incidents) {
            // If you have incidents that reference sowing plans, check here
            // Example: if (incident is SowingPlanIncident) { if (incident.sowingPlanId !in sowingPlanIds) return false }
        }
        return true
    }

}