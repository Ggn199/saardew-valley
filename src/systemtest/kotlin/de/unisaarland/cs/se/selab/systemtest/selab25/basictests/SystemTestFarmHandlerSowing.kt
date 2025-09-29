package de.unisaarland.cs.se.selab.systemtest.selab25.basictests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * System test to check FarmHandler’s sowing phase execution.
 */
class SystemTestFarmHandlerSowing : ExampleSystemTestExtension() {
    override val name = "SystemTestFarmHandlerSowing"
    override val description = "Tests that a farm with a sowing plan leads to expected simulation flow and statistics."

    // JSONs located under src/systemtest/resources/example/
    override val farms = "example/sowing_test_jsons/sowing_farm.json"
    override val scenario = "example/scenario_empty.json"
    override val map = "example/sowing_test_jsons/sowing_map.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 2
    override val startYearTick = 9 // May, valid sowing time for POTATO

    override suspend fun run() {
        // Initialization logs
        skipUntilString("[INFO] Simulation Info: Simulation started at tick 9 within the year.")

        assertNextLines(
            listOf(
                "[INFO] Simulation Info: Tick 0 started at tick 9 within the year.",
                "[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 1 PLANTATION tiles.",
                "[IMPORTANT] Farm: Farm 1 starts its actions.",
                "[DEBUG] Farm: Farm 1 has the following active sowing plans it intends to pursue in this tick: 100.",
                "[IMPORTANT] Farm Action: Machine 10 performs SOWING on tile 2 for 4 days.",
                "[IMPORTANT] Farm Sowing: Machine 10 has sowed POTATO according to sowing plan 100.",
                "[IMPORTANT] Farm Machine: Machine 10 is finished and returns to the shed at 1.",
                "[IMPORTANT] Farm: Farm 1 finished its actions.",
                "[DEBUG] Harvest Estimate: Required actions on tile 2 were not performed: IRRIGATING.",
                "[INFO] Harvest Estimate: Harvest estimate on tile 2 changed to 900200 g of POTATO.",
                "[DEBUG] Harvest Estimate: Required actions on tile 3 were not performed: IRRIGATING.",
                "[INFO] Harvest Estimate: Harvest estimate on tile 3 changed to 0 g of APPLE.",
                "[INFO] Simulation Info: Tick 1 started at tick 10 within the year.",
                "[INFO] Soil Moisture: The soil moisture is below threshold in 1 FIELD and 1 PLANTATION tiles.",
                "[IMPORTANT] Farm: Farm 1 starts its actions.",
                "[DEBUG] Farm: Farm 1 has the following active sowing plans it intends to pursue in this tick: .",
                "[IMPORTANT] Farm: Farm 1 finished its actions.",
                "[DEBUG] Harvest Estimate: Required actions on tile 2 were not performed: IRRIGATING.",
                "[DEBUG] Harvest Estimate: Required actions on tile 3 were not performed: IRRIGATING.",
                "[IMPORTANT] Simulation Info: Simulation ended at tick 2.",
                "[IMPORTANT] Simulation Info: Simulation statistics are calculated.",
                "[IMPORTANT] Simulation Statistics: Farm 1 collected 0 g of harvest.",
                "[IMPORTANT] Simulation Statistics: Total amount of POTATO harvested: 0 g.",
                "[IMPORTANT] Simulation Statistics: Total amount of WHEAT harvested: 0 g.",
                "[IMPORTANT] Simulation Statistics: Total amount of OAT harvested: 0 g.",
                "[IMPORTANT] Simulation Statistics: Total amount of PUMPKIN harvested: 0 g.",
                "[IMPORTANT] Simulation Statistics: Total amount of APPLE harvested: 0 g.",
                "[IMPORTANT] Simulation Statistics: Total amount of GRAPE harvested: 0 g.",
                "[IMPORTANT] Simulation Statistics: Total amount of ALMOND harvested: 0 g.",
                "[IMPORTANT] Simulation Statistics: Total amount of CHERRY harvested: 0 g.",
                "[IMPORTANT] Simulation Statistics: Total harvest estimate still in fields and plantations: 0 g."
            )
        )
    }
}
