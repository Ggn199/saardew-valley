package de.unisaarland.cs.se.selab.systemtest.selab25.basictests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * System test to check if parsing works correctly
 */
class DroughtMutantCatcher : ExampleSystemTestExtension() {
    override val name = "DroughtMutantCatcher"
    override val description = "DroughtMutantCatcher"

    // Paths are relative from the `src/systemtest/resources` directory.
    override val map = "example/droughtTest/Atlantis.json"
    override val farms = "example/droughtTest/farms_simple.json"
    override val scenario = "example/droughtTest/scenario_drought.json"

    override val logLevel = "IMPORTANT"
    override val maxTicks = 5
    override val startYearTick = 7

    override suspend fun run() {
        skipUntilString("[IMPORTANT] Farm Action: Machine 0 performs SOWING on tile 36 for 4 days.")
        assertNextLine("[IMPORTANT] Farm Sowing: Machine 0 has sowed OAT according to sowing plan 0.")
        assertNextLine("[IMPORTANT] Farm Machine: Machine 0 is finished and returns to the shed at 18.")

        skipUntilString("[IMPORTANT] Incident: Incident 1 of type DROUGHT happened and affected tiles 9,24,35,36.")
        assertNextLine("[IMPORTANT] Incident: Incident 2 of type DROUGHT happened and affected tiles 0,38.")
        assertNextLine("[IMPORTANT] Incident: Incident 3 of type DROUGHT happened and affected tiles 9,21,35.")

        skipUntilString("[IMPORTANT] Farm Action: Machine 1 performs SOWING on tile 35 for 4 days.")
        assertNextLine("[IMPORTANT] Farm Sowing: Machine 1 has sowed PUMPKIN according to sowing plan 1.")
        assertNextLine("[IMPORTANT] Farm Machine: Machine 1 is finished and returns to the shed at 25.")

        skipUntilString("[IMPORTANT] Simulation Statistics: Farm 1 collected 0 g of harvest.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Farm 2 collected 0 g of harvest.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Total amount of POTATO harvested: 0 g.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Total amount of WHEAT harvested: 0 g.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Total amount of OAT harvested: 0 g.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Total amount of PUMPKIN harvested: 0 g.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Total amount of APPLE harvested: 0 g.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Total amount of GRAPE harvested: 0 g.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Total amount of ALMOND harvested: 0 g.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Total amount of CHERRY harvested: 0 g.")
        assertNextLine(
            "[IMPORTANT] Simulation Statistics: Total harvest" +
                " estimate still in fields and plantations: 229641 g."
        )
    }
}
