package de.unisaarland.cs.se.selab.systemtest.selab25.passingtests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * System test to check if parsing works correctly
 */
class OneFarmOneHarvestingOnly : ExampleSystemTestExtension() {
    override val name = "OneFarmOneHarvestingOnly"
    override val description = "Tests statistics after 0 ticks with one farm that only harvests once."

    // Paths are relative from the `src/systemtest/resources` directory.
    override val farms = "example/OneFarmOneHarvestingOnly_configs/farms.json"
    override val scenario = "example/OneFarmOneHarvestingOnly_configs/scenario_empty.json"
    override val map = "example/OneFarmOneHarvestingOnly_configs/BigMap22.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 1
    override val startYearTick = 19

    override suspend fun run() {
        skipUntilString("[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles.")
        assertNextLine("[IMPORTANT] Farm: Farm 0 starts its actions.")
        assertNextLine(
            "[DEBUG] Farm: Farm 0 has the following active sowing" +
                " plans it intends to pursue in this tick: ."
        )
        assertNextLine("[IMPORTANT] Farm Action: Machine 0 performs HARVESTING on tile 1 for 4 days.")
        assertNextLine("[IMPORTANT] Farm Harvest: Machine 0 has collected 1700000 g of APPLE harvest.")
        assertNextLine("[IMPORTANT] Farm Machine: Machine 0 is finished and returns to the shed at 18.")
        assertNextLine("[IMPORTANT] Farm Machine: Machine 0 unloads 1700000 g of APPLE harvest in the shed.")
        assertNextLine("[IMPORTANT] Farm: Farm 0 finished its actions.")
        // above is 100 percent correct
        assertNextLine("[IMPORTANT] Simulation Info: Simulation ended at tick 1.")
        assertNextLine("[IMPORTANT] Simulation Info: Simulation statistics are calculated.")
        // assertNextLine("[IMPORTANT] Simulation Statistics: Farm 0 collected 1700000 g of harvest.")

        // listOf("POTATO", "WHEAT", "OAT", "PUMPKIN", "APPLE", "GRAPE", "ALMOND", "CHERRY").forEach { plant ->
        //  assertNextLine("[IMPORTANT] Simulation Statistics: Total amount of $plant harvested: 1700000 g.")
        // }
    }
}
