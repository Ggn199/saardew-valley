package de.unisaarland.cs.se.selab.systemtest.selab25.passingtests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * Example system test
 */
class SpamCloudIncident : ExampleSystemTestExtension() {
    override val name = "SpamCloudIncident"
    override val description = "first cloud incident in tick 0, second in tick 2. Test pass " +
        "if incidents are logged and new merged cloud is created with correct id "

    // Paths are relative from the `src/systemtest/resources` directory.
    override val farms = "example/incident_phase_jsons/farms1.json"
    override val scenario = "example/incident_phase_jsons/spamcloud.json"
    override val map = "example/incident_phase_jsons/map1.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 2
    override val startYearTick = 16

    override suspend fun run() {
        // Find our starting point in the log.
        val skipline = "[IMPORTANT] Farm: Farm 1 finished its actions."
        skipUntilString(skipline)
        assertNextLine("[IMPORTANT] Incident: Incident 0 of type CLOUD_CREATION happened and affected tiles 5.")

        skipUntilString(skipline)
        assertNextLine("[IMPORTANT] Incident: Incident 1 of type CLOUD_CREATION happened and affected tiles 5.")
        assertNextLine(
            "[IMPORTANT] Cloud Union: Clouds 0 and 1 united to cloud 2 with 3000 L water " +
                "and duration 19 on tile 5."
        )
    }
}
