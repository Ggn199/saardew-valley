package de.unisaarland.cs.se.selab.systemtest.selab25.basictests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * System test to check if parsing works correctly
 */
class ReducingMoistureShouldNotLogZero : ExampleSystemTestExtension() {
    override val name = "ReducingMoistureShouldNotLogZero"
    override val description = "Tests if reducing moisture should not be logged as 0."

    // Paths are relative from the `src/systemtest/resources` directory.
    override val map = "example/reducing_moisture_config/BigMap22_highcap.json"
    override val farms = "example/reducing_moisture_config/farms.json"
    override val scenario = "example/reducing_moisture_config/scenario_empty.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 70
    override val startYearTick = 19

    override suspend fun run() {
        val expectedLine = "[INFO] Simulation Info: Tick 0 started at tick 19 within the year."
        skipUntilString(expectedLine)
        assertNextLine("[IMPORTANT] Farm: Farm 0 starts its actions.")
    }
}
