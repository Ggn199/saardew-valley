package de.unisaarland.cs.se.selab.systemtest.selab25.basictests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * System test to check if parsing works correctly
 */
class FarmActionsAndCloudsTesting : ExampleSystemTestExtension() {
    override val name = "FarmActionsAndCloudsTesting"
    override val description = "FarmActionsAndCloudsTesting"

    // Paths are relative from the `src/systemtest/resources` directory.
    override val map = "example/farmactions/Atlantis.json"
    override val farms = "example/farmactions/farms_simple.json"
    override val scenario = "example/farmactions/scenario_empty.json"

    override val logLevel = "IMPORTANT"
    override val maxTicks = 5
    override val startYearTick = 7

    override suspend fun run() {
        skipUntilString("[IMPORTANT] Farm Action: Machine 0 performs SOWING on tile 35 for 4 days.")

        assertNextLine("[IMPORTANT] Farm Sowing: Machine 0 has sowed OAT according to sowing plan 0.")
        assertNextLine(
            "[IMPORTANT] Farm Machine: Machine 0 is" +
                " finished and returns to the shed at 18."
        )
        assertNextLine(
            "[IMPORTANT] Farm: Farm 1 finished its" +
                " actions."
        )
        assertNextLine("[IMPORTANT] Incident: Incident 3 of type CLOUD_CREATION happened and affected tiles 0,1,5,8.")
        assertNextLine(
            "[IMPORTANT] Incident: Incident 4 of type CLOUD_CREATION happened and affected tiles 19,21,22,23,30."
        )
        assertNextLine(
            "[IMPORTANT] Incident: Incident 5 of type CLOUD_CREATION" +
                " happened and affected tiles 24,26,27."
        )
        assertNextLine(
            "[IMPORTANT] Cloud Union: Clouds 5 and 4 united to cloud 12 with 2000 L water and duration 1 on tile 21."
        )

        assertNextLine(
            "[IMPORTANT] Cloud Union: Clouds 12 and 6 united to cloud 13 with 3000 L water and duration 1 on tile 21."
        )

        skipUntilString("[IMPORTANT] Incident: Incident 2 of type CLOUD_CREATION happened and affected tiles 2.")
        assertNextLine("[IMPORTANT] Incident: Incident 7 of type CITY_EXPANSION happened and affected tiles 28.")
        assertNextLine("[IMPORTANT] Incident: Incident 8 of type CITY_EXPANSION happened and affected tiles 29.")
        assertNextLine("[IMPORTANT] Incident: Incident 9 of type CITY_EXPANSION happened and affected tiles 36.")
        assertNextLine(
            "[IMPORTANT] Farm: Farm 1" +
                " starts its actions."
        )
        assertNextLine("[IMPORTANT] Farm Action: Machine 0 performs WEEDING on tile 35 for 4 days.")
        assertNextLine("[IMPORTANT] Farm Machine: Machine 0 is finished and returns to the shed at 18.")
        assertNextLine(
            "[IMPORTANT] Farm: Farm 1 finished" +
                " its actions."
        )
        assertNextLine("[IMPORTANT] Farm: Farm 1 starts its actions.")
        assertNextLine("[IMPORTANT] Farm Action: Machine 0 performs WEEDING on tile 35 for 4 days.")
        assertNextLine("[IMPORTANT] Farm Machine: Machine 0 is finished and returns to the shed at 18.")
        assertNextLine("[IMPORTANT] Farm: Farm 1 finished its actions.")
        assertNextLine("[IMPORTANT] Farm: Farm 1 starts its actions.")
        assertNextLine("[IMPORTANT] Farm: Farm 1 finished its actions.")
        assertNextLine("[IMPORTANT] Simulation Info: Simulation ended at tick 5.")
        assertNextLine("[IMPORTANT] Simulation Info: Simulation statistics are calculated.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Farm 1 collected 0 g of harvest.")

        skipUntilString("[IMPORTANT] Simulation Statistics: Total amount of CHERRY harvested: 0 g.")
        assertNextLine(
            "[IMPORTANT] Simulation Statistics: Total harvest estimate still in fields and plantations: 1162581 g."
        )
    }
}
