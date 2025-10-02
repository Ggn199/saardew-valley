package de.unisaarland.cs.se.selab.systemtest.selab25.invalidmaptests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * System test for invalid map: FARMSTEAD adjacent to FIELD of another farm.
 * Uses any farm/scenario, expects validation to fail.
 */
class InvalidFarmsteadAdjoinsFieldTest : ExampleSystemTestExtension() {
    override val name = "InvalidFarmsteadAdjoinsFieldTest"
    override val description = "Checks that a FARMSTEAD adjacent to a FIELD of another farm is invalid."

    override val map = "example/invalid_map_jsons/validOrInvalidMap.json"
    override val farms = "example/invalid_map_jsons/invalid_map_6.json" // any farm file, map is invalid
    override val scenario = "example/invalid_map_jsons/invalid_map_5.json" // any scenario file

    override val logLevel = "DEBUG"
    override val maxTicks = 3
    override val startYearTick = 3

    override suspend fun run() {
        assertNextLine("[IMPORTANT] Initialization Info: validOrInvalidMap.json is invalid.")
    }
}
