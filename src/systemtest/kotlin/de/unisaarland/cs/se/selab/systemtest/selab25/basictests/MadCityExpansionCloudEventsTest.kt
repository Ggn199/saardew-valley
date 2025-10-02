package de.unisaarland.cs.se.selab.systemtest.selab25.basictests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * MadCityExpansionCloudEventsTest
 *
 * This test checks that cloud union and rain events are correctly logged in the Mad City Expansion scenario.
 * It ensures that cloud interactions and precipitation are handled and reported as expected.
 */
class MadCityExpansionCloudEventsTest : ExampleSystemTestExtension() {
    override val name = "MadCityExpansionCloudEventsTest"
    override val description = "Checks cloud union and rain events for Mad City Expansion scenario"

    override val map = "example/madCityExpansion/mapMadCityExp.json"
    override val farms = "example/madCityExpansion/farmsMadCityExp.json"
    override val scenario = "example/madCityExpansion/scenMadCityExp.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 6
    override val startYearTick = 18

    override suspend fun run() {
        skipUntilString("[INFO] Simulation Info: Tick 5 started at tick 23 within the year.")
        assertNextLine("[INFO] Soil Moisture: The soil moisture is below threshold in 1 FIELD and 0 PLANTATION tiles.")
        assertNextLine("[IMPORTANT] Cloud Rain: Cloud 4 on tile 2 rained down 200 L water.")
        assertNextLine("[INFO] Cloud Movement: Cloud 4 with 9800 L water moved from tile 2 to tile 4.")
        assertNextLine("[DEBUG] Cloud Movement: On tile 2, the amount of sunlight is 81.")
        assertNextLine("[INFO] Cloud Dissipation: Cloud 4 got stuck on tile 4.")
        assertNextLine("[IMPORTANT] Cloud Rain: Cloud 5 on tile 5 rained down 80 L water.")
        assertNextLine("[INFO] Cloud Dissipation: Cloud 5 dissipates on tile 5.")
        assertNextLine("[IMPORTANT] Cloud Rain: Cloud 6 on tile 7 rained down 600 L water.")
        assertNextLine("[INFO] Cloud Dissipation: Cloud 6 dissipates on tile 7.")
        assertNextLine("[IMPORTANT] Cloud Rain: Cloud 7 on tile 8 rained down 600 L water.")
        assertNextLine("[INFO] Cloud Dissipation: Cloud 7 dissipates on tile 8.")
        assertNextLine("[IMPORTANT] Cloud Rain: Cloud 8 on tile 9 rained down 510 L water.")
        assertNextLine("[INFO] Cloud Dissipation: Cloud 8 dissipates on tile 9.")
        assertNextLine("[IMPORTANT] Cloud Rain: Cloud 9 on tile 10 rained down 10000 L water.")
        assertNextLine("[INFO] Cloud Dissipation: Cloud 9 dissipates on tile 10.")
        assertNextLine("[IMPORTANT] Cloud Rain: Cloud 10 on tile 11 rained down 10000 L water.")
        assertNextLine("[INFO] Cloud Dissipation: Cloud 10 dissipates on tile 11.")
        assertNextLine("[IMPORTANT] Cloud Rain: Cloud 11 on tile 12 rained down 10000 L water.")
        assertNextLine("[INFO] Cloud Dissipation: Cloud 11 dissipates on tile 12.")
        assertNextLine("[IMPORTANT] Cloud Rain: Cloud 12 on tile 15 rained down 80 L water.")
        assertNextLine("[INFO] Cloud Dissipation: Cloud 12 dissipates on tile 15.")
        assertNextLine("[IMPORTANT] Farm: Farm 0 starts its actions.")
    }
}
