package de.unisaarland.cs.se.selab.systemtest.selab25.basictests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * System test to check if parsing works correctly
 */
class CloudUnionBasicFirst : ExampleSystemTestExtension() {
    override val name = "CloudUnionBasicFirst"
    override val description = "Tests cloud movement with two clouds. " +
        "Cloud move, unite and rain."

    // Paths are relative from the `src/systemtest/resources` directory.
    override val map = "example/cloud_phase_json/map2_cloud.json"
    override val farms = "example/cloud_phase_json/farms2_cloud.json"
    override val scenario = "example/cloud_phase_json/two_clouds.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 1
    override val startYearTick = 19

    /**
     * The first cloud starts on tile 26 with 5500L of water and rains immediately.
     * The second cloud starts on tile 27 with 3000L of water and moves right (to tile 28).
     * The farm starts on tile 45 and does nothing.
     */
    override suspend fun run() {
        skipUntilString("[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles.")
        assertNextLines(
            listOf(
                "[IMPORTANT] Cloud Rain: Cloud 1 on tile 26 rained down 5500 L water.",
                "[INFO] Cloud Dissipation: Cloud 1 dissipates on tile 26.",
                "[INFO] Cloud Movement: Cloud 2 with 3000 L water moved from tile 27 to tile 28.",
                "[INFO] Cloud Movement: Cloud 2 with 3000 L water moved from tile 28 to tile 29.",
                "[INFO] Cloud Movement: Cloud 2 with 3000 L water moved from tile 29 to tile 30.",
                "[INFO] Cloud Movement: Cloud 2 with 3000 L water moved from tile 30 to tile 20.",
                "[INFO] Cloud Movement: Cloud 2 with 3000 L water moved from tile 20 to tile 21.",
                "[INFO] Cloud Movement: Cloud 2 with 3000 L water moved from tile 21 to tile 22.",
                "[INFO] Cloud Movement: Cloud 2 with 3000 L water moved from tile 22 to tile 23.",
                "[INFO] Cloud Movement: Cloud 2 with 3000 L water moved from tile 23 to tile 24.",
                "[INFO] Cloud Movement: Cloud 2 with 3000 L water moved from tile 24 to tile 25.",
                "[INFO] Cloud Movement: Cloud 2 with 3000 L water moved from tile 25 to tile 26.",
                "[IMPORTANT] Farm: Farm 1 starts its actions.",
                "[DEBUG] Farm: Farm 1 has the following active sowing plans it intends to pursue in this tick: .",
                "[IMPORTANT] Farm: Farm 1 finished its actions."
            )
        )
    }
}
