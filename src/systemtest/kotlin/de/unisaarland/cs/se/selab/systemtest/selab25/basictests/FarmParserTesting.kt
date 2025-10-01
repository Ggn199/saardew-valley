package de.unisaarland.cs.se.selab.systemtest.selab25.basictests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * System test to check if parsing works correctly
 */
class FarmParserTesting : ExampleSystemTestExtension() {
    override val name = "FarmParserTesting"
    override val description = "Ensure the farm file are fails because of logic validation"

    override val farms = "example/mutantsParser/farm2.json"
    override val scenario = "example/mutantsParser/scenario2.json"
    override val map = "example/mutantsParser/map2.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 6
    override val startYearTick = 7

    override suspend fun run() {
        assertNextLine("[INFO] Initialization Info: map2.json successfully parsed and validated.")
        assertNextLine("[IMPORTANT] Initialization Info: farm2.json is invalid.")
    }
}
