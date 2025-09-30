package de.unisaarland.cs.se.selab.systemtest.selab25.basictests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * tests drought.
 *
 */
class DroughtTestingWithEstimateChanged : ExampleSystemTestExtension() {
    override val name = "DroughtTestingWithEstimateChanged"
    override val description = "DroughtTestingWithEstimateChanged"

    override val farms = "example/droughtTest/farms_simple.json"
    override val scenario = "example/droughtTest/scenario_drought.json"
    override val map = "example/droughtTest/Atlantis.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 1
    override val startYearTick = 1

    override suspend fun run() {
        skipUntilString(
            "[IMPORTANT] Incident: Incident 1 of type" +
                " DROUGHT happened and affected tiles 9,24,35,36."
        )
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 9 changed to 0 g of APPLE.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 24 changed to 0 g of APPLE.")
        assertNextLine("[IMPORTANT] Incident: Incident 2 of type DROUGHT happened and affected tiles 0,38.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 38 changed to 0 g of APPLE.")
        // assertNextLine("[IMPORTANT] Incident: Incident 3 of type DROUGHT happened and affected tiles 9,21,35.")
        // assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 9 changed to 0 g of APPLE.")
    }
}
