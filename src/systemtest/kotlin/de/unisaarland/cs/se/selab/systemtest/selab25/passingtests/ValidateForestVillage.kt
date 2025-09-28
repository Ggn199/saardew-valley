package de.unisaarland.cs.se.selab.systemtest.selab25.passingtests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * System test to check if parsing works correctly
 */
class ValidateForestVillage : ExampleSystemTestExtension() {
    override val name = "ValidateForestVillage"
    override val description = "Tests if the simulation rejects the forest and village next to each other."

    // Paths are relative from the `src/systemtest/resources` directory.
    override val farms = "example/invalid_parsing_test/farms.json"
    val farmConfig = "farms_simple.json"
    override val scenario = "example/invalid_parsing_test/scenario_empty.json"
    val scenarioConfig = "scenario_empty.json"
    override val map = "example/invalid_parsing_test/invalid_map.json"
    val mapConfig = "map.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 1
    override val startYearTick = 1

    override suspend fun run() {
        assertNextLine("[IMPORTANT] Initialization Info: invalid_map.json is invalid.")
    }
}
