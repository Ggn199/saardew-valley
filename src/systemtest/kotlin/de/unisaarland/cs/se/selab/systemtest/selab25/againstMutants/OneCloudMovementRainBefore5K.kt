package de.unisaarland.cs.se.selab.systemtest.selab25.againstMutants

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * System test to check if parsing works correctly
 */
class OneCloudMovementRainBefore5K : ExampleSystemTestExtension() {
    override val name = "OneCloudMovementRainBefore5K"
    override val description = "Tests if cloud rains when it has exactly 5000L of water."

    // Paths are relative from the `src/systemtest/resources` directory.
    override val map = "example/cloud_phase_json/map2_cloud.json"
    override val farms = "example/cloud_phase_json/farms2_cloud.json"
    override val scenario = "example/cloud_phase_json/one_cloud.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 1
    override val startYearTick = 19

    override suspend fun run() {
        skipUntilString("[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles.")
        assertNextLine("[IMPORTANT] Cloud Rain: Cloud 1 on tile 26 rained down 5000 L water.")
        assertNextLine("[INFO] Cloud Dissipation: Cloud 1 dissipates on tile 26.")
    }
}
