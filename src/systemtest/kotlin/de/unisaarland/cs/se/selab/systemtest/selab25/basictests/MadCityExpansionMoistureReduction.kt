package de.unisaarland.cs.se.selab.systemtest.selab25.basictests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * MadCityExpansionMoistureReduction
 *
 * This test verifies that the initialization phase of the Mad City Expansion scenario
 * produces the expected log entries for map, farms, and scenario parsing and validation.
 * It ensures the simulation setup is correct before any simulation ticks are processed.
 */
class MadCityExpansionMoistureReduction : ExampleSystemTestExtension() {
    override val name = "MadCityExpansionMoistureReduction"
    override val description = "Checks initialization logs for Mad City Expansion scenario"

    override val map = "example/madCityExpansion/mapMadCityExp.json"
    override val farms = "example/madCityExpansion/farmsMadCityExp.json"
    override val scenario = "example/madCityExpansion/scenMadCityExp.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 1
    override val startYearTick = 4

    override suspend fun run() {
        skipUntilString("[INFO] Initialization Info: mapMadCityExp.json successfully parsed and validated.")
        assertNextLine("[INFO] Initialization Info: farmsMadCityExp.json successfully parsed and validated.")
        assertNextLine("[INFO] Initialization Info: scenMadCityExp.json successfully parsed and validated.")
    }
}
