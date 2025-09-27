package de.unisaarland.cs.se.selab.systemtest.selab25.basictests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * System test to check if parsing works correctly
 */
class CloudUnionOnField : ExampleSystemTestExtension() {
    override val name = "CloudUnionOnField"
    override val description = "Tests cloud movement with two clouds. " +
        "Cloud move, rain on field, unite and rain."

    // Paths are relative from the `src/systemtest/resources` directory.
    override val map = "example/cloud_phase_json/roads_and_field.json"
    override val farms = "example/cloud_phase_json/farms2_cloud.json"
    override val scenario = "example/cloud_phase_json/two_clouds.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 1
    override val startYearTick = 19

    override suspend fun run() {
        skipUntilString("[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles.")
        assertNextLine("[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles.")
        assertNextLine("[INFO] Cloud Movement: Cloud 1 with 3000 L water moved from tile 26 to tile 27.")
        assertNextLine(
            "[IMPORTANT] Cloud Union: Clouds 1 and 2 united" +
                " to cloud 3 with 6000 L water and duration 3 on tile 27."
        )
        assertNextLine("[IMPORTANT] Cloud Rain: Cloud 3 on tile 27 rained down 6000 L water.")
        assertNextLine("[INFO] Cloud Dissipation: Cloud 3 dissipates on tile 27.")
        assertNextLine("[IMPORTANT] Farm: Farm 1 starts its actions.")
    }
}
