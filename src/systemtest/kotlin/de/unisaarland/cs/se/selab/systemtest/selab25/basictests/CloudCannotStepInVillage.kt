package de.unisaarland.cs.se.selab.systemtest.selab25.basictests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * System test to check if parsing works correctly
 */
class CloudCannotStepInVillage : ExampleSystemTestExtension() {
    override val name = "CloudCannotStepInVillage"
    override val description = "Tests"

    // Paths are relative from the `src/systemtest/resources` directory.
    override val map = "example/cloud_phase_json/map2_cloud.json"
    override val farms = "example/cloud_phase_json/farms2_cloud.json"
    override val scenario = "example/cloud_phase_json/one_cloud.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 1
    override val startYearTick = 19

    override suspend fun run() {
        skipUntilString(
            "[INFO] Soil Moisture: The soil moisture" +
                " is below threshold in 0 FIELD and 0 PLANTATION tiles."
        )
    }
}
