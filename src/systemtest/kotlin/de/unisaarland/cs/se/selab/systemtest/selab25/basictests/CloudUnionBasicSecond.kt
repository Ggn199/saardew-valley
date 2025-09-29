package de.unisaarland.cs.se.selab.systemtest.selab25.basictests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * System test to check if parsing works correctly
 */

/**
 * System test to check if cloud works correctly
 */
class CloudUnionBasicSecondPart : ExampleSystemTestExtension() {
    override val name = "CloudUnionBasic"
    override val description = "Tests cloud movement with two clouds. " +
        "Cloud move, unite and rain."

    // Paths are relative from the `src/systemtest/resources` directory.
    override val map = "example/cloud_phase_json/map2_cloud.json"
    override val farms = "example/cloud_phase_json/farms2_cloud.json"
    override val scenario = "example/cloud_phase_json/two_clouds.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 1
    override val startYearTick = 19

    override suspend fun run() {
        skipUntilString("[IMPORTANT] Farm: Farm 1 finished its actions.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 46 changed to 1115370 g of APPLE.")
    }
}

/**
 * System test to check if cloud works correctly
 */
class CloudUnionBasicSecond : ExampleSystemTestExtension() {
    override val name = "CloudUnionBasicSecond"
    override val description = "Tests cloud movement with two clouds. " +
        "Cloud move, unite and rain."

    // Paths are relative from the `src/systemtest/resources` directory.
    override val map = "example/cloud_phase_json/map2_cloud.json"
    override val farms = "example/cloud_phase_json/farms2_cloud.json"
    override val scenario = "example/cloud_phase_json/two_clouds.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 1
    override val startYearTick = 19

    override suspend fun run() {
        skipUntilString("[IMPORTANT] Farm: Farm 1 finished its actions.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 46 changed to 1115370 g of APPLE.")
    }
}
