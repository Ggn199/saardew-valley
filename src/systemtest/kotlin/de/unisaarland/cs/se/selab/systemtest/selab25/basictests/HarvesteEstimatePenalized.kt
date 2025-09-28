package de.unisaarland.cs.se.selab.systemtest.selab25.basictests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * System test to check if parsing works correctly
 */
class HarvesteEstimatePenalized : ExampleSystemTestExtension() {
    override val name = "HarvesteEstimatePenalized"
    override val description = "Tests if harvest estimate is penalized correctly."

    // Paths are relative from the `src/systemtest/resources` directory.
    override val farms = "example/OneFarmOneSowingOnly_configs/farms.json"
    override val scenario = "example/OneFarmOneSowingOnly_configs/scenario_empty.json"
    override val map = "example/OneFarmOneSowingOnly_configs/BigMap22.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 5
    override val startYearTick = 19

    override suspend fun run() {
        skipUntilString("[INFO] Simulation Info: Tick 3 started at tick 22 within the year.")
        assertNextLines(
            listOf(
                "[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles.",
                "[IMPORTANT] Farm: Farm 0 starts its actions.",
                "[DEBUG] Farm: Farm 0 has the following active sowing plans it intends to pursue in this tick: .",
                "[IMPORTANT] Farm: Farm 0 finished its actions.",
                "[DEBUG] Harvest Estimate: Required actions on tile 1 were not performed: CUTTING.",
                "[INFO] Harvest Estimate: Harvest estimate on tile 1 changed to 344250 g of APPLE.",
                "[DEBUG] Harvest Estimate: Required actions on tile 9 were not performed: CUTTING.",
                "[INFO] Harvest Estimate: Harvest estimate on tile 9 changed to 300000 g of CHERRY.",
                "[DEBUG] Harvest Estimate: Required actions on tile 19 were not performed: WEEDING.",
                "[INFO] Harvest Estimate: Harvest estimate on tile 19 changed to 1350000 g of WHEAT."
            )
        )
    }
}
