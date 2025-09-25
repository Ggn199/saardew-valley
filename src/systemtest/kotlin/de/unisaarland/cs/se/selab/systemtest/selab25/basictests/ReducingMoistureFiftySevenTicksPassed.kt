package de.unisaarland.cs.se.selab.systemtest.selab25.basictests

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
    override val startYearTick = 1

    val line = "[IMPORTANT] Farm: Farm 0"
    override suspend fun run() {
        val expectedLine = "[INFO] Simulation Info: Tick 57 started at tick 58 within the year."
        skipUntilString(expectedLine)
        assertNextLine("[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles.")
        assertNextLine("$line starts its actions.")
        assertNextLine("$line finished its actions.")
        assertNextLine("[INFO] Simulation Info: Tick 58 started at tick 59 within the year.")
        assertNextLine("[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 1 PLANTATION tiles.")
        assertNextLine("[IMPORTANT] Farm: Farm 0 starts its actions.")
        assertNextLine("[IMPORTANT] Farm: Farm 0 finished its actions.")
        assertNextLine("[INFO] Simulation Info: Tick 59 started at tick 60 within the year.")
        assertNextLine("[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 2 PLANTATION tiles.")
        assertNextLine("[IMPORTANT] Farm: Farm 0 starts its actions.")
        assertNextLine("[IMPORTANT] Farm: Farm 0 finished its actions.")
        assertNextLine("[INFO] Simulation Info: Tick 60 started at tick 61 within the year.")
        assertNextLine("[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 2 PLANTATION tiles.")
    }
}
