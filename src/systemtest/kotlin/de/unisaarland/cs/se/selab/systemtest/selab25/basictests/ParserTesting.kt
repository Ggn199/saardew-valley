package de.unisaarland.cs.se.selab.systemtest.selab25.basictests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * System test to check if parsing works correctly
 */
class ParserTesting : ExampleSystemTestExtension() {
    override val name = "ParserTesting"
    override val description = "Ensure the main Parser are working"

    override val farms = "example/mutantsParser/farm4.json"
    override val scenario = "example/mutantsParser/scenario4.json"
    override val map = "example/mutantsParser/map4.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 6
    override val startYearTick = 7

    override suspend fun run() {
        assertNextLine("[INFO] Initialization Info: map4.json successfully parsed and validated.")
        assertNextLine("[IMPORTANT] Initialization Info: farm4.json is invalid.")
    }
}
