package de.unisaarland.cs.se.selab.systemtest.selab25.basictests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * System test for the IncidentMadness scenario.
 *
 * This test uses the IncidentMadnessFarm.json, IncidentMadnessMap.json, and IncidentMadnessScen.json files
 * to simulate a scenario with multiple incidents occurring at year tick 15 and only 1 simulation tick.
 *
 * It validates that the simulation logs all expected incidents, cloud dissipation, harvest estimates,
 * simulation end, statistics calculation, and final harvest statistics for each crop and farm.
 *
 * Configuration:
 * - startYearTick = 15
 * - maxTicks = 1
 * - logLevel = DEBUG
 *
 * Expected log output is asserted line by line for correctness.
 */
class IncidentMadnessTest : ExampleSystemTestExtension() {
    override val name = "IncidentMadnessTest"
    override val description = "Tests IncidentMadness scenario with multiple incidents and statistics."

    override val farms = "example/IncidentMadness/IncidentMadnessFarm.json"
    override val scenario = "example/IncidentMadness/IncidentMadnessScen.json"
    override val map = "example/IncidentMadness/IncidentMadnessMap.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 1
    override val startYearTick = 15

    override suspend fun run() {
        skipUntilString("[IMPORTANT] Incident: Incident 1 of type CITY_EXPANSION happened and affected tiles 20.")
        assertNextLine("[IMPORTANT] Incident: Incident 2 of type CITY_EXPANSION happened and affected tiles 6.")
        assertNextLine("[INFO] Cloud Dissipation: Cloud 3 got stuck on tile 6.")
        assertNextLine("[IMPORTANT] Incident: Incident 4 of type BROKEN_MACHINE happened and affected tiles 11.")
        assertNextLine("[IMPORTANT] Incident: Incident 5 of type BROKEN_MACHINE happened and affected tiles 11.")
        assertNextLine("[IMPORTANT] Incident: Incident 6 of type DROUGHT happened and affected tiles 2,5,7,8,9,15.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 8 changed to 0 g of GRAPE.")
        assertNextLine("[IMPORTANT] Simulation Info: Simulation ended at tick 1.")
        assertNextLine("[IMPORTANT] Simulation Info: Simulation statistics are calculated.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Farm 0 collected 360000 g of harvest.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Farm 1 collected 0 g of harvest.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Total amount of POTATO harvested: 0 g.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Total amount of WHEAT harvested: 0 g.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Total amount of OAT harvested: 0 g.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Total amount of PUMPKIN harvested: 0 g.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Total amount of APPLE harvested: 0 g.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Total amount of GRAPE harvested: 0 g.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Total amount of ALMOND harvested: 0 g.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Total amount of CHERRY harvested: 360000 g.")
        assertNextLine(
            "[IMPORTANT] Simulation Statistics: Total harvest estimate " +
                "still in fields and plantations: 0 g."
        )
    }
}
