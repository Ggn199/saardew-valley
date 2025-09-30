package de.unisaarland.cs.se.selab.systemtest.selab25.basictests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

const val FARMPATH = "example/cloud_phase_json/farms2_cloud.json"
const val SCENARIOPATH = "example/cloud_phase_json/scenario2_cloud.json"
const val MAPPATH = "example/cloud_phase_json/map2_cloud.json"

const val LOGLEVEL = "DEBUG"

/**
 * Example system test
 */
class CloudMergeTest2 : ExampleSystemTestExtension() {
    override val name = "CloudMergeTest2"
    override val description = "The id of hanging cloud appear first, then the moving cloud"

    // Paths are relative from the `src/systemtest/resources` directory.
    override val farms = FARMPATH
    override val scenario = SCENARIOPATH
    override val map = MAPPATH

    override val logLevel = LOGLEVEL
    override val maxTicks = 3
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
        assertEnd()
    }
}

/**
 * Should a merged cloud keep moving after union if that is the only cloud left.
 */
class CloudMergeTest3 : ExampleSystemTestExtension() {
    override val name = "CloudMergeTest3"
    override val description = "Should a merged cloud keep moving after union if that is the only cloud left."

    // Paths are relative from the `src/systemtest/resources` directory.
    override val farms = FARMPATH
    override val scenario = SCENARIOPATH
    override val map = MAPPATH

    override val logLevel = LOGLEVEL
    override val maxTicks = 3
    override val startYearTick = 16

    override suspend fun run() {
        // Find our starting point in the log.
        val movecloud1 = "[IMPORTANT] Cloud Union: Clouds 3 and 1 united to cloud 4" +
            " with 3000 L water and duration 1 on tile 25."
        skipUntilString(movecloud1)

        assertNextLine(
            "[INFO] Cloud Movement: Cloud 4 with 3000 L water moved from tile 25 to tile 26."
        )
    }
}

/**
 * Opposite of Test 3
 */
class CloudMergeTest4 : ExampleSystemTestExtension() {
    override val name = "CloudMergeTest4"
    override val description = "Opposite of Test 3"

    // Paths are relative from the `src/systemtest/resources` directory.
    override val farms = FARMPATH
    override val scenario = SCENARIOPATH
    override val map = MAPPATH

    override val logLevel = LOGLEVEL
    override val maxTicks = 3
    override val startYearTick = 16

    override suspend fun run() {
        // Find our starting point in the log.
        val movecloud1 = "[IMPORTANT] Cloud Union: Clouds 3 and 1 united to cloud 4" +
            " with 3000 L water and duration 1 on tile 25."
        skipUntilString(movecloud1)

        assertNextLine(
            "[IMPORTANT] Farm: Farm 1 starts its actions."
        )
    }
}
