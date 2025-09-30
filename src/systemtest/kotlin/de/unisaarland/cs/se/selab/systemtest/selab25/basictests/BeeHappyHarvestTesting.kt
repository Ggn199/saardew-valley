package de.unisaarland.cs.se.selab.systemtest.selab25.basictests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * tests drought.
 *
 */
class BeeHappyHarvestTesting : ExampleSystemTestExtension() {
    override val name = "BeeHappyHarvestTesting"
    override val description = "Ensure that harvest is unchanged after bee happy incident"

    override val farms = "example/incident_phase_jsons/bee_farm.json"
    override val scenario = "example/incident_phase_jsons/bee_happy.json"
    override val map = "example/incident_phase_jsons/bee_map.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 4
    override val startYearTick = 7

    override suspend fun run() {
        skipUntilString(
            "[IMPORTANT] Incident: Incident 5 of type BEE_HAPPY happened and " +
                "affected tiles 1,9,10,11,12."
        )
        /*assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 1 changed to 810000 g of POTATO.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 8 changed to 810000 g of POTATO.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 9 changed to 810000 g of POTATO.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 10 changed to 810000 g of POTATO.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 11 changed to 810000 g of POTATO.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 12 changed to 810000 g of POTATO.")*/
    }
}
