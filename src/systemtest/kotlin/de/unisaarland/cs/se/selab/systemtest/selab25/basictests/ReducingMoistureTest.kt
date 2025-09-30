package de.unisaarland.cs.se.selab.systemtest.selab25.basictests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * System test to check if parsing works correctly
 */
class ReducingMoistureTest : ExampleSystemTestExtension() {
    override val name = "ReducingMoistureTest"
    override val description = "Tests if reducing moisture correctly."

    // Paths are relative from the `src/systemtest/resources` directory.
    override val map = "example/reducing_moisture_config/BigMap22.json"
    override val farms = "example/reducing_moisture_config/farms.json"
    override val scenario = "example/reducing_moisture_config/scenario_empty.json"

    override val logLevel = "INFO"
    override val maxTicks = 30
    override val startYearTick = 19

    override suspend fun run() {
        skipUntilString("[INFO] Simulation Info: Tick 0 started at tick 19 within the year.")
        assertNextLine("[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 1 PLANTATION tiles.")

        skipUntilString("[INFO] Simulation Info: Tick 1 started at tick 20 within the year.")
        assertNextLine("[INFO] Soil Moisture: The soil moisture is below threshold in 1 FIELD and 1 PLANTATION tiles.")

        skipUntilString("[INFO] Simulation Info: Tick 4 started at tick 23 within the year.")
        assertNextLine(
            "[INFO] Soil Moisture: The soil moisture is below " +
                "threshold in 1 FIELD and 2 PLANTATION tiles."
        )

        skipUntilString("[INFO] Simulation Info: Tick 5 started at tick 24 within the year.")
        assertNextLine("[INFO] Soil Moisture: The soil moisture is below threshold in 1 FIELD and 1 PLANTATION tiles.")

        skipUntilString("[INFO] Simulation Info: Tick 9 started at tick 4 within the year.")
        assertNextLine("[INFO] Soil Moisture: The soil moisture is below threshold in 1 FIELD and 2 PLANTATION tiles.")

        skipUntilString("[INFO] Simulation Info: Tick 24 started at tick 19 within the year.")
        assertNextLine("[INFO] Soil Moisture: The soil moisture is below threshold in 1 FIELD and 2 PLANTATION tiles.")
    }
}
