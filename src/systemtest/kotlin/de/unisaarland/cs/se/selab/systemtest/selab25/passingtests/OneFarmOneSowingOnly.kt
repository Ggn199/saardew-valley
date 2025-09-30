package de.unisaarland.cs.se.selab.systemtest.selab25.passingtests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * System test to check if parsing works correctly
 */
class OneFarmOneSowingOnly : ExampleSystemTestExtension() {
    override val name = "OneFarmOneSowingOnly"
    override val description = "Tests statistics after 0 ticks with one farm that only sows once."

    // Paths are relative from the `src/systemtest/resources` directory.
    override val farms = "example/OneFarmOneSowingOnly_configs/farms.json"
    override val scenario = "example/OneFarmOneSowingOnly_configs/scenario_empty.json"
    override val map = "example/OneFarmOneSowingOnly_configs/BigMap22.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 1
    override val startYearTick = 19

    override suspend fun run() {
        skipUntilString("[INFO] Initialization Info: BigMap22.json successfully parsed and validated.")
        assertNextLine("[INFO] Initialization Info: farms.json successfully parsed and validated.")
        assertNextLine("[INFO] Initialization Info: scenario_empty.json successfully parsed and validated.")
        assertNextLine("[INFO] Simulation Info: Simulation started at tick 19 within the year.")
        assertNextLine("[INFO] Simulation Info: Tick 0 started at tick 19 within the year.")
        assertNextLine("[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles.")
        assertNextLine("[IMPORTANT] Farm: Farm 0 starts its actions.")
        assertNextLine(
            "[DEBUG] Farm: Farm 0 has the following active sowing plans" +
                " it intends to pursue in this tick: 0."
        )
        assertNextLine("[IMPORTANT] Farm Action: Machine 0 performs SOWING on tile 19 for 4 days.")
        assertNextLine("[IMPORTANT] Farm Sowing: Machine 0 has sowed WHEAT according to sowing plan 0.")
        assertNextLine("[IMPORTANT] Farm Machine: Machine 0 is finished and returns to the shed at 18.")
        assertNextLine("[IMPORTANT] Farm: Farm 0 finished its actions.")
        assertNextLine("[DEBUG] Harvest Estimate: Required actions on tile 1 were not performed: HARVESTING.")
        // above is 100 percent correct
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 1 changed to 688500 g of APPLE.")
        assertNextLine("[IMPORTANT] Simulation Info: Simulation ended at tick 1.")
        assertNextLine("[IMPORTANT] Simulation Info: Simulation statistics are calculated.")
        // assertNextLine("[IMPORTANT] Simulation Statistics: Farm 0 collected 0 g of harvest.")
        /*
        listOf("POTATO", "WHEAT", "OAT", "PUMPKIN", "APPLE", "GRAPE", "ALMOND", "CHERRY").forEach { plant ->
            assertNextLine("[IMPORTANT] Simulation Statistics: Total amount of $plant harvested: 0 g.")
        }
        */
        // assertNextLine(
        //    "[IMPORTANT] Simulation Statistics: Total harvest estimate still in fields and plantations: 4400000 g."
        // )
    }
}
