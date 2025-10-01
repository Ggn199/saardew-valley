package de.unisaarland.cs.se.selab.systemtest.selab25.basictests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * System test to check if parsing works correctly
 */
class MapParserTesting : ExampleSystemTestExtension() {
    override val name = "MapParserTesting"
    override val description = "Ensure the map file are fails because of logic validation"

    override val farms = "example/mutantsParser/map_farm.json"
    override val scenario = "example/mutantsParser/map_scenario.json"
    override val map = "example/mutantsParser/map_map.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 6
    override val startYearTick = 7

    override suspend fun run() {
        assertNextLine("[IMPORTANT] Initialization Info: map_map.json is invalid.")
    }
}
