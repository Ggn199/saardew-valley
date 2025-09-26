package de.unisaarland.cs.se.selab.systemtest.selab25.basictests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * System test to check if parsing works correctly
 */
class OneCloudMovementOther : ExampleSystemTestExtension() {
    override val name = "OneCloudMovementOther"
    override val description = "Tests cloud movement with one cloud. With only one log."

    // Paths are relative from the `src/systemtest/resources` directory.
    override val map = "example/cloud_phase_json/map2_cloud.json"
    override val farms = "example/cloud_phase_json/farms2_cloud.json"
    override val scenario = "example/cloud_phase_json/one_cloud.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 1
    override val startYearTick = 19

    override suspend fun run() {
        skipUntilString("[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles.")
        assertNextLine("[INFO] Cloud Movement: Cloud 1 with 1000 L water moved from tile 26 to tile 25.")
    }
}
