package de.unisaarland.cs.se.selab.systemtest.selab25.basictests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * System test to check if parsing works correctly
 */
class BeeHappyPumpkinRest : ExampleSystemTestExtension() {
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
            "[IMPORTANT] Farm: Farm " +
                "1 finished its actions."
        )
        assertNextLine("[IMPORTANT] Incident: Incident 2 of type BEE_HAPPY happened and affected tiles .")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 9 changed to 324769 g of PUMPKIN.")
        assertNextLine("[INFO] Simulation Info: Tick 4 started at tick 14 within the year.")
        assertNextLine("[INFO] Soil Moisture: The soil moisture is below threshold in 1 FIELD and 0 PLANTATION tiles.")
        assertNextLine(
            "[IMPORTANT] Farm: Farm" +
                " 1 starts its actions."
        )
        assertNextLine(
            "[DEBUG] Farm: Farm 1 has the following " +
                "active sowing plans it intends to pursue in this tick: ."
        )
        assertNextLine(
            "[IMPORTANT] Farm: Farm 1 finished" +
                " its actions."
        )
        assertNextLine(
            "[DEBUG] Harvest Estimate: Required" +
                " actions on tile 9 were not performed: WEEDING."
        )
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 9 changed to 263062 g of PUMPKIN.")
        assertNextLine("[IMPORTANT] Simulation Info: Simulation ended at tick 5.")
        assertNextLine("[IMPORTANT] Simulation Info: Simulation statistics are calculated.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Farm 1 collected 0 g of harvest.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Total amount of POTATO harvested: 0 g.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Total amount of WHEAT harvested: 0 g.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Total amount of OAT harvested: 0 g.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Total amount of PUMPKIN harvested: 0 g.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Total amount of APPLE harvested: 0 g.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Total amount of GRAPE harvested: 0 g.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Total amount of ALMOND harvested: 0 g.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Total amount of CHERRY harvested: 0 g.")
        assertNextLine(
            "[IMPORTANT] Simulation Statistics: Total harvest estimate still in fields and plantations: 263062 g."
        )
    }
}

/**
 * System test to check if parsing works correctly
 */
class BeeHappyPumpkinRestPart : ExampleSystemTestExtension() {
    override val name = "BeeHappyPumpkinPart"
    override val description = "BeeHappyPumpkinPart"

    // Paths are relative from the `src/systemtest/resources` directory.
    override val map = "example/beeHappyExtremeTest/Atlantis.json"
    override val farms = "example/beeHappyExtremeTest/farms_simple.json"
    override val scenario = "example/beeHappyExtremeTest/scenario_beehappy.json"

    override val logLevel = "INFO"
    override val maxTicks = 3
    override val startYearTick = 10

    override suspend fun run() {
        skipUntilString(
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
        assertNextLine("[IMPORTANT] Farm: Farm 1 finished its actions.")
        assertNextLine("[IMPORTANT] Incident: Incident 2 of type BEE_HAPPY happened and affected tiles .")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 9 changed to 324769 g of PUMPKIN.")
        assertNextLine("[INFO] Simulation Info: Tick 4 started at tick 14 within the year.")
        assertNextLine("[INFO] Soil Moisture: The soil moisture is below threshold in 1 FIELD and 0 PLANTATION tiles.")
        assertNextLine("[IMPORTANT] Farm: Farm 1 starts its actions.")
        assertNextLine(
            "[DEBUG] Farm: Farm 1 has the following active sowing plans it intends to pursue in this tick: ."
        )
        assertNextLine("[IMPORTANT] Farm: Farm 1 finished its actions.")
        assertNextLine("[DEBUG] Harvest Estimate: Required actions on tile 9 were not performed: WEEDING.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 9 changed to 263062 g of PUMPKIN.")
        assertNextLine("[IMPORTANT] Simulation Info: Simulation ended at tick 5.")
        assertNextLine("[IMPORTANT] Simulation Info: Simulation statistics are calculated.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Farm 1 collected 0 g of harvest.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Total amount of POTATO harvested: 0 g.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Total amount of WHEAT harvested: 0 g.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Total amount of OAT harvested: 0 g.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Total amount of PUMPKIN harvested: 0 g.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Total amount of APPLE harvested: 0 g.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Total amount of GRAPE harvested: 0 g.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Total amount of ALMOND harvested: 0 g.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Total amount of CHERRY harvested: 0 g.")
        assertNextLine(
            "[IMPORTANT] Simulation Statistics: Total harvest estimate still in fields and plantations: 263062 g."
        )
    }
}
