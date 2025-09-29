package de.unisaarland.cs.se.selab.systemtest.selab25.passingtests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * Example system test
 */
class SpamHarvesting : ExampleSystemTestExtension() {
    /** The expected harvest message, used to verify that the harvest action was performed correctly.
     */
    companion object {
        private const val HARVEST_MESSAGE = "[IMPORTANT] Farm Harvest: Machine 20 has" +
            " collected 1700000 g of APPLE harvest."
    }

    override val name = "SpamHarvesting"
    override val description = "Harvesting Apple multiple times in one tick"

    // Paths are relative from the `src/systemtest/resources` directory.
    override val farms = "example/Plantation_field_json/farm.json"
    override val scenario = "example/Plantation_field_json/scenario.json"
    override val map = "example/Plantation_field_json/map.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 2
    override val startYearTick = 17

    override suspend fun run() {
        // Find our starting point in the log.
        val skipline = "[DEBUG] Farm: Farm 1 has the following active sowing plans it intends to pursue in this tick: ."
        skipUntilString(skipline)

        assertNextLine(
            "[IMPORTANT] Farm Action: Machine 20 performs HARVESTING on tile 17 for 1 days."
        )
        assertNextLine(
            HARVEST_MESSAGE
        )
        assertNextLine(
            "[IMPORTANT] Farm Action: Machine 20 performs HARVESTING on tile 18 for 1 days."
        )
        assertNextLine(
            HARVEST_MESSAGE
        )
        assertNextLine(
            "[IMPORTANT] Farm Action: Machine 20 performs HARVESTING on tile 19 for 1 days."
        )

        assertNextLine(
            HARVEST_MESSAGE
        )
        assertNextLine(
            "[IMPORTANT] Farm Machine: Machine 20 is finished and returns to the shed at 100."
        )
        assertNextLine(
            "[IMPORTANT] Farm Machine: Machine 20 unloads 5100000 g of APPLE harvest in the shed."
        )
        assertNextLine(
            "[IMPORTANT] Farm: Farm 1 finished its actions."
        )
    }
}
