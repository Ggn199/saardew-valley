package de.unisaarland.cs.se.selab.systemtest.selab25.basictests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * Test for a broken machine incident
 */
class CloudCreationCity : ExampleSystemTestExtension() {
    override val name = "CloudCreationCity"
    override val description = "CloudCreationCity"

    override val farms = "example/farmactions/farms_simple.json"
    override val scenario = "example/farmactions/scenario_empty.json"
    override val map = "example/farmactions/Atlantis.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 1
    override val startYearTick = 21

    override suspend fun run() {
        skipUntilString("[IMPORTANT] Farm Action: Machine 0 performs SOWING on tile 21 for 4 days.")
        assertNextLine("[IMPORTANT] Farm Sowing: Machine 0 has sowed WHEAT according to sowing plan 2.")
        assertNextLine("[IMPORTANT] Farm Machine: Machine 0 is finished and returns to the shed at 18.")
        skipUntilString("[IMPORTANT] Incident: Incident 3 of type CLOUD_CREATION happened and affected tiles 0,1,5,8.")
        assertNextLine(
            "[IMPORTANT] Incident: Incident 4 of type CLOUD_CREATION happened and affected tiles 19,21,22,23,30."
        )
        assertNextLine("[IMPORTANT] Incident: Incident 5 of type CLOUD_CREATION happened and affected tiles 24,26,27.")
        skipUntilString("[INFO] Harvest Estimate: Harvest estimate on tile 9 changed to 1530000 g of APPLE.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 21 changed to 1200000 g of WHEAT.")
        skipUntilString("[IMPORTANT] Simulation Info: Simulation ended at tick 1.")
        assertNextLine("[IMPORTANT] Simulation Info: Simulation statistics are calculated.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Farm 1 collected 0 g of harvest.")
        skipUntilString(
            "[IMPORTANT] Simulation Statistics: Total harvest estimate still in fields and plantations: 7320000 g."
        )
    }
}


