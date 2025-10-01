package de.unisaarland.cs.se.selab.systemtest.selab25.basictests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * System test to check if parsing works correctly
 */
class BeeHappyPumpkin : ExampleSystemTestExtension() {
    override val name = "BeeHappyPumpkin"
    override val description = "BeeHappyPumpkin"

    // Paths are relative from the `src/systemtest/resources` directory.
    override val map = "example/beeHappyExtremeTest/Atlantis.json"
    override val farms = "example/beeHappyExtremeTest/farms_simple.json"
    override val scenario = "example/beeHappyExtremeTest/scenario_beehappy.json"

    override val logLevel = "INFO"
    override val maxTicks = 5
    override val startYearTick = 10

    override suspend fun run() {
        skipUntilString(
            "[DEBUG] Farm: Farm 1 has the following active sowing plans it intends to pursue in this tick: 0."
        )
        assertNextLine("[IMPORTANT] Farm Action: Machine 0 performs SOWING on tile 9 for 4 days.")
        assertNextLine("[IMPORTANT] Farm Sowing: Machine 0 has sowed PUMPKIN according to sowing plan 0.")
        assertNextLine("[IMPORTANT] Farm Machine: Machine 0 is finished and returns to the shed at 30.")
        assertNextLine(
            "[IMPORTANT] Farm: Farm " +
                "1 finished its actions."
        )
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 9 changed to 450000 g of PUMPKIN.")
        assertNextLine("[INFO] Simulation Info: Tick 1 started at tick 11 within the year.")
        assertNextLine(
            "[INFO] Soil Moisture: The soil " +
                "moisture is below threshold in 0 FIELD and 0 PLANTATION tiles."
        )
        assertNextLine(
            "[IMPORTANT] Farm: " +
                "Farm 1 starts its actions."
        )
        assertNextLine(
            "[DEBUG] Farm: Farm 1 has the following active" +
                " sowing plans it intends to pursue in this tick: ."
        )
        assertNextLine(
            "[IMPORTANT] Farm: Farm 1 " +
                "finished its actions."
        )
        assertNextLine("[IMPORTANT] Incident: Incident 3 of type BEE_HAPPY happened and affected tiles .")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 9 changed to 405000 g of PUMPKIN.")
        assertNextLine("[INFO] Simulation Info: Tick 2 started at tick 12 within the year.")
        assertNextLine("[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles.")
        assertNextLine(
            "[IMPORTANT] Farm: Farm 1 starts " +
                "its actions."
        )
        assertNextLine(
            "[DEBUG] Farm: Farm 1 has the following active" +
                " sowing plans it intends to pursue in this tick: ."
        )
        assertNextLine(
            "[IMPORTANT] Farm: Farm 1 " +
                "finished its actions."
        )
        assertNextLine("[IMPORTANT] Incident: Incident 1 of type BEE_HAPPY happened and affected tiles 9.")
        assertNextLine("[DEBUG] Harvest Estimate: Required actions on tile 9 were not performed: WEEDING.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 9 changed to 360855 g of PUMPKIN.")
        assertNextLine("[INFO] Simulation Info: Tick 3 started at tick 13 within the year.")
        assertNextLine("[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles.")
        assertNextLine("[IMPORTANT] Farm: Farm 1 starts its actions.")
        assertNextLine(
            "[DEBUG] Farm: Farm 1 has the following active sowing plans it intends to pursue in this tick: ."
        )
    }
}
