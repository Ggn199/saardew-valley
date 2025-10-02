package de.unisaarland.cs.se.selab.systemtest.selab25.basictests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * Tests the order of harvesting operations across different tiles
 */
class HarvestingOrderTest : ExampleSystemTestExtension() {
    override val name = "HarvestingOrderTest"
    override val description = "Tests the order of harvesting operations across different tiles"

    override val farms = "example/HarvestingOrder/ho_Farm.json"
    override val scenario = "example/HarvestingOrder/ho_Scenario.json"
    override val map = "example/HarvestingOrder/ho_Map.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 10
    override val startYearTick = 10

    override suspend fun run() {
        skipUntilString("[INFO] Simulation Info: Tick 8 started at tick 18 within the year.")
        assertNextLine("[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles.")
        assertNextLine("[IMPORTANT] Farm: Farm 0 starts its actions.")
        assertNextLine(
            "[DEBUG] Farm: Farm 0 has the following active " +
                "sowing plans it intends to pursue in this tick: ."
        )
        assertNextLine("[IMPORTANT] Farm Action: Machine 1 performs HARVESTING on tile 1 for 10 days.")
        assertNextLine("[IMPORTANT] Farm Harvest: Machine 1 has collected 52531 g of APPLE harvest.")
        assertNextLine("[IMPORTANT] Farm Machine: Machine 1 is finished and returns to the shed at 18.")
        assertNextLine("[IMPORTANT] Farm Machine: Machine 1 unloads 52531 g of APPLE harvest in the shed.")
        assertNextLine("[IMPORTANT] Farm Action: Machine 0 performs HARVESTING on tile 4 for 12 days.")
        assertNextLine("[IMPORTANT] Farm Harvest: Machine 0 has collected 430466 g of POTATO harvest.")
        assertNextLine("[IMPORTANT] Farm Machine: Machine 0 is finished and returns to the shed at 18.")
        assertNextLine("[IMPORTANT] Farm Machine: Machine 0 unloads 430466 g of POTATO harvest in the shed.")
        assertNextLine("[IMPORTANT] Farm: Farm 0 finished its actions.")
    }
}
