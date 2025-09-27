package de.unisaarland.cs.se.selab.systemtest.selab25.passingtests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * System test to check if parsing works correctly
 */
class ReducingMoistureFiftySevenTicksPassed : ExampleSystemTestExtension() {
    override val name = "ReducingMoistureFiftySevenTicksPassed"
    override val description = "Tests if the reducing moisture configuration works correctly."

    // Paths are relative from the `src/systemtest/resources` directory.
    override val map = "example/reducing_moisture_config/BigMap22.json"
    override val farms = "example/reducing_moisture_config/farms.json"
    override val scenario = "example/reducing_moisture_config/scenario_empty.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 70
    override val startYearTick = 19

    val line = "[IMPORTANT] Farm: Farm 0"
    override suspend fun run() {
        val expectedLine = "[INFO] Simulation Info: Tick 58 started at tick 5 within the year."
        skipUntilString(expectedLine)
        assertNextLine("[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 1 PLANTATION tiles.")
    }
}
