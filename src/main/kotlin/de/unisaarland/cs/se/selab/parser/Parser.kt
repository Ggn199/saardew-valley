package de.unisaarland.cs.se.selab.parser

import de.unisaarland.cs.se.selab.incidents.Incident
import de.unisaarland.cs.se.selab.farm.Farm
import de.unisaarland.cs.se.selab.map.TileMap
import de.unisaarland.cs.se.selab.CloudHandler

/** A parser to parse the JSON files and create the simulation objects */
class Parser {
    /**
     * Parses the given JSON files and creates the simulation objects.
     *
     * @param mapJsonFile The path to the map JSON file.
     * @param farmJsonFile The path to the farm JSON file.
     * @param scenarioJsonFile The path to the scenario JSON file.
     */
    fun parse(mapJsonFile: String, farmJsonFile: String, scenarioJsonFile: String) {
        TODO()
    }

    /**
     * Parses the map JSON file and creates the TileMap object.
     */
    private fun parseMap(mapJsonFile: String) : TileMap {
        TODO()
    }

    /**
     * Parses the farm JSON file and creates the list of Farm objects.
     */
    private fun parseFarm(tileMap : TileMap, farmJsonFile: String) : MutableList<Farm> {
        TODO()
    }

    /**
     * Parses the scenario JSON file and creates the list of Incident objects and CloudHandler.
     */
    private fun parseScenario(scenarioJsonFile: String,
                              tileMap: TileMap,
                              farms: List<Farm>
    ): Pair<List<Incident>, CloudHandler> {
        TODO()
    }


}