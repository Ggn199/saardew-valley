package de.unisaarland.cs.se.selab.systemtest.selab25.passingtests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * System test to check if parsing works correctly
 */
class OneCloudMovement : ExampleSystemTestExtension() {
    override val name = "OneCloudMovement"
    override val description = "Tests cloud movement with one cloud."

    // Paths are relative from the `src/systemtest/resources` directory.
    override val map = "example/cloud_phase_json/map2_cloud.json"
    override val farms = "example/cloud_phase_json/farms2_cloud.json"
    override val scenario = "example/cloud_phase_json/one_cloud.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 1
    override val startYearTick = 19

    override suspend fun run() {
        skipUntilString("[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles.")
        assertNextLine("[INFO] Cloud Movement: Cloud 1 with 1000 L water moved from tile 26 to tile 27.")
        assertNextLine("[INFO] Cloud Movement: Cloud 1 with 1000 L water moved from tile 27 to tile 28.")
        assertNextLine("[INFO] Cloud Movement: Cloud 1 with 1000 L water moved from tile 28 to tile 29.")
        assertNextLine("[INFO] Cloud Movement: Cloud 1 with 1000 L water moved from tile 29 to tile 30.")
        assertNextLine("[INFO] Cloud Movement: Cloud 1 with 1000 L water moved from tile 30 to tile 20.")
        assertNextLine("[INFO] Cloud Movement: Cloud 1 with 1000 L water moved from tile 20 to tile 21.")
        assertNextLine("[INFO] Cloud Movement: Cloud 1 with 1000 L water moved from tile 21 to tile 22.")
        assertNextLine("[INFO] Cloud Movement: Cloud 1 with 1000 L water moved from tile 22 to tile 23.")
        assertNextLine("[INFO] Cloud Movement: Cloud 1 with 1000 L water moved from tile 23 to tile 24.")
        assertNextLine("[INFO] Cloud Movement: Cloud 1 with 1000 L water moved from tile 24 to tile 25.")
    }
}
