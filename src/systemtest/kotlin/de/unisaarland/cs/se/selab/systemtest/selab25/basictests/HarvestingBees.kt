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

    override val logLevel = "IMPORTANT"
    override val maxTicks = 12
    override val startYearTick = 113

    override suspend fun run() {
        skipUntilString("[IMPORTANT] Farm Action: Machine 15 performs SOWING on tile 35 for 4 days.")
        assertNextLine("[IMPORTANT] Farm Sowing: Machine 15 has sowed PUMPKIN according to sowing plan 1.")
        assertNextLine("[IMPORTANT] Farm Machine: Machine 15 is finished and returns to the shed at 25.")

        skipUntilString("[IMPORTANT] Farm Action: Machine 4 performs SOWING on tile 21 for 4 days.")
        assertNextLine("[IMPORTANT] Farm Sowing: Machine 4 has sowed PUMPKIN according to sowing plan 2.")
        assertNextLine("[IMPORTANT] Farm Machine: Machine 4 is finished and returns to the shed at 18.")

        skipUntilString("[INFO] Harvest Estimate: Harvest estimate on tile 21 changed to 360000 g of PUMPKIN.")
        skipUntilString("[INFO] Harvest Estimate: Harvest estimate on tile 35 changed to 360000 g of PUMPKIN.")
        skipUntilString("[INFO] Harvest Estimate: Harvest estimate on tile 9 changed to 1115370 g of APPLE.")

        skipUntilString("[IMPORTANT] Farm Action: Machine 0 performs WEEDING on tile 21 for 4 days.")
        assertNextLine("[IMPORTANT] Farm Machine: Machine 0 is finished and returns to the shed at 18.")
        skipUntilString("[INFO] Harvest Estimate: Harvest estimate on tile 21 changed to 291600 g of PUMPKIN.")
        skipUntilString("[INFO] Harvest Estimate: Harvest estimate on tile 35 changed to 262440 g of PUMPKIN.")

        skipUntilString("[IMPORTANT] Farm Action: Machine 15 performs HARVESTING on tile 35 for 4 days.")
        assertNextLine("[IMPORTANT] Farm Harvest: Machine 15 has collected 236196 g of PUMPKIN harvest.")
        assertNextLine("[IMPORTANT] Farm Machine: Machine 15 is finished and returns to the shed at 25.")
        assertNextLine("[IMPORTANT] Farm Machine: Machine 15 unloads 236196 g of PUMPKIN harvest in the shed.")
        assertNextLine("[IMPORTANT] Farm Action: Machine 0 performs HARVESTING on tile 21 for 4 days.")
        assertNextLine("[IMPORTANT] Farm Harvest: Machine 0 has collected 262440 g of PUMPKIN harvest.")
        assertNextLine("[IMPORTANT] Farm Machine: Machine 0 is finished and returns to the shed at 18.")
        assertNextLine("[IMPORTANT] Farm Machine: Machine 0 unloads 262440 g of PUMPKIN harvest in the shed.")

        skipUntilString(
            "[INFO] Harvest Estimate:" +
                " Harvest estimate on tile 9 changed to 0 g of APPLE."
        )
        skipUntilString(
            "[INFO] Harvest Estimate:" +
                " Harvest estimate on tile 9 changed to 1530000 g of APPLE."
        )

        skipUntilString("[IMPORTANT] Incident: Incident 2 of type BEE_HAPPY happened and affected tiles .")
        skipUntilString("[IMPORTANT] Incident: Incident 3 of type BEE_HAPPY happened and affected tiles .")
        skipUntilString("[IMPORTANT] Incident: Incident 1 of type BEE_HAPPY happened and affected tiles .")

        skipUntilString("[IMPORTANT] Simulation Info: Simulation ended at tick 12.")
        assertNextLine("[IMPORTANT] Simulation Info: Simulation statistics are calculated.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Farm 1 collected 236196 g of harvest.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Farm 2 collected 262440 g of harvest.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Total amount of PUMPKIN harvested: 498636 g.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Total amount of APPLE harvested: 0 g.")
    }
}
