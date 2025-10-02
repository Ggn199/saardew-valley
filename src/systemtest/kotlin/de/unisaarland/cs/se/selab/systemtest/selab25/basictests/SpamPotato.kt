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
    }
}
