package de.unisaarland.cs.se.selab.systemtest.selab25.basictests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * System test to check if clouds moving to the same tile at the same tick are handled correctly
 */
class CloudStack : ExampleSystemTestExtension() {
    override val name = "CloudStack"
    override val description = "Some clouds move to village tile at same tick"

    override val farms = "example/cloud_phase_json/floodgates_farm.json"
    override val scenario = "example/cloud_phase_json/floodgates_scenario.json"
    override val map = "example/cloud_phase_json/floodgates_map.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 3
    override val startYearTick = 12

    override suspend fun run() {
        skipUntilString("[INFO] Simulation Info: Simulation started at tick 12 within the year.")
        assertNextLine("[INFO] Simulation Info: Tick 0 started at tick 12 within the year.")
        assertNextLine("[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles.")
        assertNextLine("[INFO] Cloud Movement: Cloud 1 with 1000 L water moved from tile 12 to tile 13.")
        assertNextLine("[INFO] Cloud Dissipation: Cloud 1 got stuck on tile 13.")
        assertNextLine("[INFO] Cloud Movement: Cloud 2 with 1000 L water moved from tile 11 to tile 12.")
        assertNextLine("[INFO] Cloud Movement: Cloud 2 with 1000 L water moved from tile 12 to tile 13.")
        assertNextLine("[INFO] Cloud Dissipation: Cloud 2 got stuck on tile 13.")
        assertNextLine("[INFO] Cloud Movement: Cloud 3 with 1000 L water moved from tile 10 to tile 11.")
        assertNextLine("[INFO] Cloud Movement: Cloud 3 with 1000 L water moved from tile 11 to tile 12.")
        assertNextLine("[INFO] Cloud Movement: Cloud 3 with 1000 L water moved from tile 12 to tile 13.")
        assertNextLine("[INFO] Cloud Dissipation: Cloud 3 got stuck on tile 13.")
        assertNextLine("[IMPORTANT] Farm: Farm 1 starts its actions.")
        skipUntilString("[IMPORTANT] Simulation Statistics: Total amount of CHERRY harvested: 0 g.")
        assertNextLine(
            "[IMPORTANT] Simulation Statistics: Total harvest estimate still in fields and plantations: 480127 g."
        )
    }
}
