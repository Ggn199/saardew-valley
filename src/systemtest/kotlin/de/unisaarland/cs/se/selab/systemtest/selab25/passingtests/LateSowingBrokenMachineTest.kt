package de.unisaarland.cs.se.selab.systemtest.selab25.passingtests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * Test to validate the machine sowing sequence after repair
 */
class LateSowingBrokenMachineTest : ExampleSystemTestExtension() {
    override val name = "LateSowingBrokenMachineTest"
    override val description = "Tests the machine sowing sequence after repair"

    override val farms = "example/LateSowing_BrokenMachine/farms_lsbr.json"
    override val scenario = "example/LateSowing_BrokenMachine/scenario_lsbr.json"
    override val map = "example/LateSowing_BrokenMachine/map_lsbr.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 10
    override val startYearTick = 5

    override suspend fun run() {
        // Skip to tick 7 where machine performs sowing after repair
        skipUntilString("[INFO] Simulation Info: Tick 7 started at tick 12 within the year.")
        assertCurrentLine("[INFO] Simulation Info: Tick 7 started at tick 12 within the year.")
        assertNextLine("[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles.")
        assertNextLine("[IMPORTANT] Farm: Farm 0 starts its actions.")
        assertNextLine(
            "[DEBUG] Farm: Farm 0 has the following active" +
                " sowing plans it intends to pursue in this tick: 0."
        )
        assertNextLine("[IMPORTANT] Farm Action: Machine 2 performs SOWING on tile 0 for 3 days.")
        assertNextLine("[IMPORTANT] Farm Sowing: Machine 2 has sowed POTATO according to sowing plan 0.")
        assertNextLine("[IMPORTANT] Farm Machine: Machine 2 is finished and returns to the shed at 18.")
        assertNextLine("[IMPORTANT] Farm: Farm 0 finished its actions.")
    }
}
