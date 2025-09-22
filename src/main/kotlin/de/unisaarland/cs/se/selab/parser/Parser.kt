package de.unisaarland.cs.se.selab.parser

import de.unisaarland.cs.se.selab.incidents.Incident
import de.unisaarland.cs.se.selab.farm.Farm
import de.unisaarland.cs.se.selab.map.TileMap
import de.unisaarland.cs.se.selab.CloudHandler
import de.unisaarland.cs.se.selab.SimulationData
import de.unisaarland.cs.se.selab.Logger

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
}
