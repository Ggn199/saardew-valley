package de.unisaarland.cs.se.selab.systemtest.selab25.passingtests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * System test to check if parsing works correctly
 */
class OneCloudMovementRainBefore5K : ExampleSystemTestExtension() {
    override val name = "OneCloudMovementRainBefore5K"
    override val description = "Tests if clouds on ROAD and on FIELD rains correctly."

    // Paths are relative from the `src/systemtest/resources` directory.
    override val map = "example/cloud_phase_json/map2_cloud.json"
    override val farms = "example/cloud_phase_json/farms2_cloud.json"
    override val scenario = "example/cloud_phase_json/two_clouds_5000.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 1
    override val startYearTick = 19

    override suspend fun run() {
        skipUntilString("[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles.")
        assertNextLine("[IMPORTANT] Cloud Rain: Cloud 1 on tile 26 rained down 5000 L water.")
        assertNextLine("[INFO] Cloud Dissipation: Cloud 1 dissipates on tile 26.")
        assertNextLine("[IMPORTANT] Cloud Rain: Cloud 2 on tile 45 rained down 70 L water.")
    }
}
