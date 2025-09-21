package de.unisaarland.cs.se.selab.parser

import de.unisaarland.cs.se.selab.incidents.Incident
import de.unisaarland.cs.se.selab.farm.Farm
import de.unisaarland.cs.se.selab.map.TileMap
import de.unisaarland.cs.se.selab.CloudHandler
import de.unisaarland.cs.se.selab.SimulationData
import de.unisaarland.cs.se.selab.Logger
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

        var tileMap = parseMap(mapJsonFile).getOrElse { e ->
            Logger.logInvalidFile(mapJsonFile)
            return Result.failure(e)
        }
        Logger.logParsedAndValidated(mapJsonFile)

        var farms = parseFarm(tileMap, farmJsonFile).getOrElse { e ->
            Logger.logInvalidFile(farmJsonFile)
            return Result.failure(e)
        }
        Logger.logParsedAndValidated(farmJsonFile)

        var (incidents, chandler) = parseScenario(scenarioJsonFile, tileMap, farms).getOrElse { e ->
            Logger.logInvalidFile(scenarioJsonFile)
            return Result.failure(e)
        }
        Logger.logParsedAndValidated(scenarioJsonFile)

        var simData = SimulationData(tileMap, farms, incidents, chandler)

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
    fun crossValidationOnTiles(tileMap: TileMap): Boolean {
        TODO()
        return true
    }

    fun crossValidationOnFarms(tileMap: TileMap, farms: List<Farm>): Boolean {
        TODO()
        return true
    }

    fun crossValidationAdjacentTilesCategory(tileMap: TileMap): Boolean {
        TODO()
        return true
    }

    fun crossValidationOnFarmsAndTiles(tileMap: TileMap, farms: List<Farm>): Boolean {
        TODO()
        return true
    }

    fun crossValidationBrokenMachineExistInFarms(farms: List<Farm>, incidents: List<Incident>): Boolean {
        TODO()
        return true
    }

    fun crossValidateFarmsAndTheirSowingPlans(): Boolean {
        TODO()
        return true
    }

    fun crossValidationIncidents(incidents: List<Incident>): Boolean {
        TODO()
        return true
    }

    fun crossValidationIncidentsAndMap(incidents: List<Incident>, tileMap: TileMap): Boolean {
        TODO()
        return true
    }

    fun crossValidateIncidentsAndSowingPlans(incidents: List<Incident>, farms: List<Farm>): Boolean {
        TODO()
        return true
    }

}