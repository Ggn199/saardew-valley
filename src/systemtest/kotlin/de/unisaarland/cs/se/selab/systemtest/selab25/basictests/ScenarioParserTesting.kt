package de.unisaarland.cs.se.selab.systemtest.selab25.basictests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * System test to check if parsing works correctly
 */
class ScenarioParserTesting : ExampleSystemTestExtension() {
    override val name = "ScenarioParserTesting"
    override val description = "Ensure the scenario file are fails because of logic validation"

    override val farms = "example/mutantsParser/farm3.json"
    override val scenario = "example/mutantsParser/scenario3.json"
    override val map = "example/mutantsParser/map3.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 6
    override val startYearTick = 7

    override suspend fun run() {
        assertNextLine("[INFO] Initialization Info: map3.json successfully parsed and validated.")
        assertNextLine("[INFO] Initialization Info: farm3.json successfully parsed and validated.")
        assertNextLine("[IMPORTANT] Initialization Info: scenario3.json is invalid.")
    }
}
