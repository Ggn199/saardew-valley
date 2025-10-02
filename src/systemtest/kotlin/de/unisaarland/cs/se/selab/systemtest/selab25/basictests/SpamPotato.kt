package de.unisaarland.cs.se.selab.systemtest.selab25.basictests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * System test to check if parsing works correctly
 */
class SpamPotato : ExampleSystemTestExtension() {
    override val name = "SpamPotato"
    override val description = "All actions with potato."

    override val farms = "example/incident_phase_jsons/bee_farm.json"
    override val scenario = "example/incident_phase_jsons/bee_happy.json"
    override val map = "example/incident_phase_jsons/bee_map.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 30
    override val startYearTick = 7

    override suspend fun run() {
        val farm1Start = "[IMPORTANT] Farm: Farm 1 starts its actions."
        val sow = "[IMPORTANT] Farm Sowing: Machine 20 has sowed POTATO according to sowing plan 5."
        val sowNothing = "[DEBUG] Farm: Farm 1 has the " +
            "following active sowing plans it intends to pursue in this tick: ."
        val harvest = "[IMPORTANT] Farm Harvest: Machine 20 has collected 531441 g of POTATO harvest."
        skipUntilString(farm1Start)
        assertNextLine(
            "[DEBUG] Farm: Farm 1 has the following active sowing plans it intends to pursue in this tick: 5."
        )

        listOf(1, 8, 9, 10, 11, 12).forEach { tile ->
            assertNextLine("[IMPORTANT] Farm Action: Machine 20 performs SOWING on tile $tile for 1 days.")
            assertNextLine(sow)
        }
        skipUntilString("[INFO] Harvest Estimate: Harvest estimate on tile 12 changed to 900000 g of POTATO.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 46 changed to 720000 g of ALMOND.")
        skipUntilString("[INFO] Simulation Info: Tick 4 started at tick 11 within the year.")
        assertNextLine("[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 1 PLANTATION tiles.")

        skipUntilString("[IMPORTANT] Farm: Farm 1 finished its actions.")
        listOf(3, 4, 5).forEach { incident ->
            assertNextLine(
                "[IMPORTANT] Incident: Incident $incident of type BEE_HAPPY happened and affected tiles 1,9,10,11,12."
            )
        }
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 1 changed to 729000 g of POTATO.")
        skipUntilString("[INFO] Simulation Info: Tick 6 started at tick 13 within the year.")
        assertNextLine("[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 4 PLANTATION tiles.")
        skipUntilString("[INFO] Harvest Estimate: Harvest estimate on tile 11 changed to 590490 g of POTATO.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 12 changed to 590490 g of POTATO.")
        assertNextLine("[DEBUG] Harvest Estimate: Required actions on tile 17 were not performed: MOWING,IRRIGATING.")
        skipUntilString("[DEBUG] Harvest Estimate: Required actions on tile 46 were not performed: IRRIGATING.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 46 changed to 424875 g of ALMOND.")
        skipUntilString("[INFO] Simulation Info: Tick 10 started at tick 17 within the year.")
        skipUntilString(sowNothing)
        // Harvesting actions on tiles 1, 8, 9, 10, 11, 12
        listOf(1, 8, 9, 10, 11, 12).forEach { tile ->
            assertNextLine("[IMPORTANT] Farm Action: Machine 20 performs HARVESTING on tile $tile for 1 days.")
            assertNextLine(harvest)
        }
        assertNextLine("[IMPORTANT] Farm Machine: Machine 20 is finished and returns to the shed at 100.")
        assertNextLine("[IMPORTANT] Farm Machine: Machine 20 unloads 3188646 g of POTATO harvest in the shed.")

        skipUntilString("[IMPORTANT] Simulation Info: Simulation ended at tick 30.")
        assertNextLine("[IMPORTANT] Simulation Info: Simulation statistics are calculated.")

        val harvestStats = listOf(
            "Farm 1 collected 3188646 g of harvest.",
            "Total amount of POTATO harvested: 3188646 g.",
            "Total amount of WHEAT harvested: 0 g.",
            "Total amount of OAT harvested: 0 g.",
            "Total amount of PUMPKIN harvested: 0 g.",
            "Total amount of APPLE harvested: 0 g.",
            "Total amount of GRAPE harvested: 0 g.",
            "Total amount of ALMOND harvested: 0 g.",
            "Total amount of CHERRY harvested: 0 g.",
            "Total harvest estimate still in fields and plantations: 0 g."
        )
        harvestStats.forEach { stat ->
            assertNextLine("[IMPORTANT] Simulation Statistics: $stat")
        }
    }
}
