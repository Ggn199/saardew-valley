package de.unisaarland.cs.se.selab.systemtest.selab25.basictests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * System test to check if parsing works correctly
 */
class SpamPotato3 : ExampleSystemTestExtension() {
    override val name = "SpamPotato3"
    override val description = "All actions with potato."

    override val farms = "example/incident_phase_jsons/bee_farm.json"
    override val scenario = "example/incident_phase_jsons/bee_happy.json"
    override val map = "example/incident_phase_jsons/bee_map.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 30
    override val startYearTick = 7

    override suspend fun run() {
        val sowNothing = "[DEBUG] Farm: Farm 1 has the " +
            "following active sowing plans it intends to pursue in this tick: ."
        val harvest = "[IMPORTANT] Farm Harvest: Machine 20 has collected 531441 g of POTATO harvest."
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
