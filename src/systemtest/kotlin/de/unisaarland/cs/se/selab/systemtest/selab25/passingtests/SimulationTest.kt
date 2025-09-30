package de.unisaarland.cs.se.selab.systemtest.selab25.passingtests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * System test to check if parsing works correctly
 */
class SimulationTest : ExampleSystemTestExtension() {
    override val name = "SimulationTest"
    override val description = "Tests a simple simulation with" +
        " two farms, one sowing only, the other one with two sowing plans."

    // Paths are relative from the `src/systemtest/resources` directory.
    override val farms = "example/map_atlantis/farms_simple.json"
    override val scenario = "example/map_atlantis/scenario_empty.json"
    override val map = "example/map_atlantis/Atlantis.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 5
    override val startYearTick = 10

    override suspend fun run() {
        skipUntilString("[INFO] Simulation Info: Simulation started at tick 10 within the year.")
        assertNextLine("[INFO] Simulation Info: Tick 0 started at tick 10 within the year.")
        assertNextLine("[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles.")
        assertNextLine("[IMPORTANT] Farm: Farm 1 starts its actions.")
        assertNextLine(
            "[DEBUG] Farm: Farm 1 has the following active sowing plans it intends to pursue in this tick: 1."
        )
        assertNextLine("[IMPORTANT] Farm Action: Machine 1 performs SOWING on tile 35 for 4 days.")
        assertNextLine("[IMPORTANT] Farm Sowing: Machine 1 has sowed PUMPKIN according to sowing plan 1.")
        assertNextLine("[IMPORTANT] Farm Machine: Machine 1 is finished and returns to the shed at 25.")
        assertNextLine("[IMPORTANT] Farm: Farm 1 finished its actions.")
        assertNextLine("[IMPORTANT] Farm: Farm 2 starts its actions.")
        assertNextLine(
            "[DEBUG] Farm: Farm 2 has the following active sowing plans it intends to pursue in this tick: 0,2."
        )
        assertNextLine("[IMPORTANT] Farm: Farm 2 finished its actions.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 9 changed to 1115370 g of APPLE.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 24 changed to 1115370 g of APPLE.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 35 changed to 450000 g of PUMPKIN.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 37 changed to 1115370 g of APPLE.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 38 changed to 1115370 g of APPLE.")
        assertNextLine("[INFO] Simulation Info: Tick 1 started at tick 11 within the year.")
    }
}
