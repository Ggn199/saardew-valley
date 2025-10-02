package de.unisaarland.cs.se.selab.systemtest.selab25.basictests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * tests Wheat.
 *
 */
class SpamWheat : ExampleSystemTestExtension() {
    override val name = "SpamWheat"
    override val description = "Ensure the wheat are sowed, weeded at correct times, and harvested correctly."

    override val farms = "example/WheatTest/wheat2_farm.json"
    override val scenario = "example/WheatTest/wheat2_scenario.json"
    override val map = "example/WheatTest/wheat2_map.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 17
    override val startYearTick = 19

    override suspend fun run() {
        val sow = "[IMPORTANT] Farm Sowing: Machine 20 has sowed WHEAT according to sowing plan 0."
        val sow2 = "[DEBUG] Farm: Farm 1 has the following active sowing plans it intends to pursue in this tick: ."
        val harvest = "[IMPORTANT] Farm Harvest: Machine 20 has collected 423642 g of WHEAT harvest."
        skipUntilString("[INFO] Simulation Info: Tick 0 started at tick 19 within the year.")
        skipUntilString(
            "[DEBUG] Farm: Farm 1 has the following active sowing plans it intends to pursue in this tick: 0."
        )
        assertNextLine("[IMPORTANT] Farm Action: Machine 20 performs SOWING on tile 1 for 1 days.")
        assertNextLine(sow)
        assertNextLine("[IMPORTANT] Farm Action: Machine 20 performs SOWING on tile 2 for 1 days.")
        assertNextLine(sow)
        assertNextLine("[IMPORTANT] Farm Action: Machine 20 performs SOWING on tile 3 for 1 days.")
        assertNextLine(sow)
        assertNextLine("[IMPORTANT] Farm Action: Machine 20 performs SOWING on tile 10 for 1 days.")
        assertNextLine(sow)
        assertNextLine("[IMPORTANT] Farm Action: Machine 20 performs SOWING on tile 8 for 1 days.")
        assertNextLine(sow)
        assertNextLine("[IMPORTANT] Farm Action: Machine 20 performs SOWING on tile 9 for 1 days.")
        assertNextLine(sow)
        assertNextLine("[IMPORTANT] Farm Action: Machine 20 performs SOWING on tile 11 for 1 days.")
        assertNextLine(sow)
        assertNextLine("[IMPORTANT] Farm Action: Machine 20 performs SOWING on tile 12 for 1 days.")
        assertNextLine(sow)

        skipUntilString("[INFO] Simulation Info: Tick 3 started at tick 22 within the year.")
        skipUntilString(
            sow2
        )
        assertNextLine("[IMPORTANT] Farm Action: Machine 20 performs WEEDING on tile 1 for 1 days.")
        assertNextLine("[IMPORTANT] Farm Action: Machine 20 performs WEEDING on tile 2 for 1 days.")
        assertNextLine("[IMPORTANT] Farm Action: Machine 20 performs WEEDING on tile 3 for 1 days.")
        assertNextLine("[IMPORTANT] Farm Action: Machine 20 performs WEEDING on tile 10 for 1 days.")
        assertNextLine("[IMPORTANT] Farm Action: Machine 20 performs WEEDING on tile 8 for 1 days.")
        assertNextLine("[IMPORTANT] Farm Action: Machine 20 performs WEEDING on tile 9 for 1 days.")
        assertNextLine("[IMPORTANT] Farm Action: Machine 20 performs WEEDING on tile 11 for 1 days.")
        assertNextLine("[IMPORTANT] Farm Action: Machine 20 performs WEEDING on tile 12 for 1 days.")

        skipUntilString("[INFO] Simulation Info: Tick 16 started at tick 11 within the year.")
        skipUntilString(sow2)
        assertNextLine("[IMPORTANT] Farm Action: Machine 20 performs HARVESTING on tile 1 for 1 days.")
        assertNextLine(harvest)
        assertNextLine("[IMPORTANT] Farm Action: Machine 20 performs HARVESTING on tile 2 for 1 days.")
        assertNextLine(harvest)
        assertNextLine("[IMPORTANT] Farm Action: Machine 20 performs HARVESTING on tile 3 for 1 days.")
        assertNextLine(harvest)
        assertNextLine("[IMPORTANT] Farm Action: Machine 20 performs HARVESTING on tile 10 for 1 days.")
        assertNextLine(harvest)
        assertNextLine("[IMPORTANT] Farm Action: Machine 20 performs HARVESTING on tile 8 for 1 days.")
        assertNextLine(harvest)
        assertNextLine("[IMPORTANT] Farm Action: Machine 20 performs HARVESTING on tile 9 for 1 days.")
        assertNextLine(harvest)
        assertNextLine("[IMPORTANT] Farm Action: Machine 20 performs HARVESTING on tile 11 for 1 days.")
        assertNextLine(harvest)
        assertNextLine("[IMPORTANT] Farm Action: Machine 20 performs HARVESTING on tile 12 for 1 days.")
        assertNextLine(harvest)
        assertNextLine("[IMPORTANT] Farm Machine: Machine 20 is finished and returns to the shed at 100.")
        assertNextLine("[IMPORTANT] Farm Machine: Machine 20 unloads 3389136 g of WHEAT harvest in the shed.")
    }
}
