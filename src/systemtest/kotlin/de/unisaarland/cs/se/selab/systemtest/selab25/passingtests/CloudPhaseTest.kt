package de.unisaarland.cs.se.selab.systemtest.selab25.passingtests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * Example system test
 */
class CloudPhaseTest : ExampleSystemTestExtension() {
    override val name = "CloudPhaseTest"
    override val description = "Test move, reduce sunlight and reduce sunlight at the end of 4 clouds"

    // Paths are relative from the `src/systemtest/resources` directory.
    override val farms = "example/cloud_phase_json/farms_cloud.json"
    override val scenario = "example/cloud_phase_json/scenario_cloud.json"
    override val map = "example/cloud_phase_json/map_cloud.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 1
    override val startYearTick = 16

    override suspend fun run() {
        // Find our starting point in the log.
        val tick0Start = "[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles."
        skipUntilString(tick0Start)

        // Now, we assert every important line from  log, in order.
        // This sequence verifies the entire lifecycle of Cloud 1 and the movement of others.

        // 1. First, Cloud 1 rains on its starting tile.
        assertNextLine("[IMPORTANT] Cloud Rain: Cloud 1 on tile 0 rained down 70 L water.")

        // 2. Then, Cloud 1 moves to a new tile.
        assertNextLine("[INFO] Cloud Movement: Cloud 1 with 5930 L water moved from tile 0 to tile 6.")

        // 3.  We check the debug sunlight log.
        assertNextLine("[DEBUG] Cloud Movement: On tile 0, the amount of sunlight is 151.")

        // 4. Cloud 1 rains again on its new tile.
        assertNextLine("[IMPORTANT] Cloud Rain: Cloud 1 on tile 6 rained down 5930 L water.")

        // 5. Having rained all its water, Cloud 1 dissipates.
        assertNextLine("[INFO] Cloud Dissipation: Cloud 1 dissipates on tile 6.")

        // 6. Finally, we verify that the other clouds also moved correctly.
        assertNextLine("[INFO] Cloud Movement: Cloud 2 with 1500 L water moved from tile 11 to tile 19.")
        assertNextLine("[INFO] Cloud Movement: Cloud 3 with 2000 L water moved from tile 12 to tile 9.")
        assertNextLine("[INFO] Cloud Movement: Cloud 4 with 1000 L water moved from tile 2 to tile 14.")
    }
}
