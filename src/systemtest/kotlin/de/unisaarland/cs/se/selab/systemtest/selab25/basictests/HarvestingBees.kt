package de.unisaarland.cs.se.selab.systemtest.selab25.basictests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * System test to check if parsing works correctly
 */
class HarvestingBees : ExampleSystemTestExtension() {
    override val name = "HarvestingBees"
    override val description = "HarvestingBees"

    // Paths are relative from the `src/systemtest/resources` directory.
    override val map = "example/beeHappyTest/Atlantis.json"
    override val farms = "example/beeHappyTest/farms_simple.json"
    override val scenario = "example/beeHappyTest/scenario_beehappy.json"

    override val logLevel = "INFO"
    override val maxTicks = 12
    override val startYearTick = 13

    override suspend fun run() {
        skipUntilString("[INFO] Simulation Info: Tick 0 started at tick 13 within the year.")
        assertNextLine("[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles.")
        assertNextLine("[IMPORTANT] Farm: Farm 1 starts its actions.")
        assertNextLine("[IMPORTANT] Farm Action: Machine 15 performs SOWING on tile 35 for 4 days.")
        assertNextLine("[IMPORTANT] Farm Sowing: Machine 15 has sowed PUMPKIN according to sowing plan 1.")
        assertNextLine("[IMPORTANT] Farm Machine: Machine 15 is finished and returns to the shed at 25.")

        skipUntilString("[IMPORTANT] Farm Action: Machine 4 performs SOWING on tile 21 for 4 days.")
        assertNextLine("[IMPORTANT] Farm Sowing: Machine 4 has sowed PUMPKIN according to sowing plan 2.")
        assertNextLine("[IMPORTANT] Farm Machine: Machine 4 is finished and returns to the shed at 18.")
        skipUntilString("[IMPORTANT] Farm Action: Machine 0 performs WEEDING on tile 21 for 4 days.")
        assertNextLine("[IMPORTANT] Farm Machine: Machine 0 is finished and returns to the shed at 18.")
        skipUntilString("[INFO] Harvest Estimate: Harvest estimate on tile 21 changed to 291600 g of PUMPKIN.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 24 changed to 480127 g of APPLE.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 35 changed to 262440 g of PUMPKIN.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 37 changed to 480127 g of APPLE.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 38 changed to 480127 g of APPLE.")
    }
}
