package de.unisaarland.cs.se.selab.systemtest.selab25.basictests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * Example system test
 */
class CloudMergeTest2 : ExampleSystemTestExtension() {
    override val name = "CloudMergeTest2"
    override val description = "The id of hanging cloud appear first, then the moving cloud"

    // Paths are relative from the `src/systemtest/resources` directory.
    override val farms = "example/cloud_phase_json/farms2_cloud.json"
    override val scenario = "example/cloud_phase_json/scenario2_cloud.json"
    override val map = "example/cloud_phase_json/map2_cloud.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 1
    override val startYearTick = 16

    override suspend fun run() {
        // Find our starting point in the log.
        val movecloud1 = "[INFO] Cloud Movement: Cloud 1 with 1000 L water moved from tile 10 to tile 11."
        skipUntilString(movecloud1)

        assertNextLine(
            "[IMPORTANT] Cloud Union: Clouds 4 and 1 united to cloud 5 with 2000 L water and duration 1 on tile 11."
        )

        val movecloud0 = "[INFO] Cloud Movement: Cloud 0 with 1000 L water moved from tile 24 to tile 25."
        skipUntilString(movecloud0)

        assertNextLine(
            "[IMPORTANT] Cloud Union: Clouds 2 and 0 united to cloud 3 with 2000 L water and duration 1 on tile 25."
        )
    }
}
