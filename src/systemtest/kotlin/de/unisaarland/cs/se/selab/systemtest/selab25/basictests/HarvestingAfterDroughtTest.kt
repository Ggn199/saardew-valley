package de.unisaarland.cs.se.selab.systemtest.selab25.basictests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * Tests harvesting behavior after drought incidents
 */
class HarvestingAfterDroughtTest : ExampleSystemTestExtension() {
    override val name = "HarvestingAfterDroughtTest"
    override val description = "Tests harvesting behavior after drought incidents"

    override val farms = "example/HarvestingAfterDrought/farm_HaD.json"
    override val scenario = "example/HarvestingAfterDrought/Scenario_HaD.json"
    override val map = "example/HarvestingAfterDrought/map_HaD.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 10
    override val startYearTick = 13

    override suspend fun run() {
        skipUntilString(
            "[IMPORTANT] Incident: Incident 0 of type DROUGHT happened and affected tiles 9,19."
        )
        assertNextLine(
            "[IMPORTANT] Incident: Incident 1 of type ANIMAL_ATTACK happened and affected tiles 0."
        )
        assertNextLine(
            "[INFO] Harvest Estimate: Harvest estimate on tile 1 changed to 480127 g of APPLE."
        )
        assertNextLine(
            "[INFO] Harvest Estimate: Harvest estimate on tile 9 changed to 0 g of CHERRY."
        )
        assertNextLine(
            "[INFO] Harvest Estimate: Harvest estimate on tile 19 changed to 0 g of APPLE."
        )
        assertNextLine(
            "[INFO] Simulation Info: Tick 3 started at tick 16 within the year."
        )
        assertNextLine(
            "[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles."
        )
        assertNextLine(
            "[IMPORTANT] Farm: Farm 0 starts its actions."
        )
        assertNextLine(
            "[DEBUG] Farm: Farm 0 has the following active sowing plans it intends to pursue in this tick: 0."
        )
        assertNextLine(
            "[IMPORTANT] Farm: Farm 0 finished its actions."
        )
        assertNextLine(
            "[INFO] Harvest Estimate: Harvest estimate on tile 1 changed to 315009 g of APPLE."
        )
        assertNextLine(
            "[INFO] Simulation Info: Tick 4 started at tick 17 within the year."
        )
        assertNextLine(
            "[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles."
        )
        assertNextLine(
            "[IMPORTANT] Farm: Farm 0 starts its actions."
        )
        assertNextLine(
            "[DEBUG] Farm: Farm 0 has the following active sowing plans it intends to pursue in this tick: 0."
        )
        assertNextLine(
            "[IMPORTANT] Farm Action: Machine 0 performs HARVESTING on tile 1 for 4 days."
        )
        assertNextLine(
            "[IMPORTANT] Farm Harvest: Machine 0 has collected 315009 g of APPLE harvest."
        )
        assertNextLine(
            "[IMPORTANT] Farm Machine: Machine 0 is finished and returns to the shed at 18."
        )
        assertNextLine(
            "[IMPORTANT] Farm Machine: Machine 0 unloads 315009 g of APPLE harvest in the shed."
        )
        skipUntilString(
            "[IMPORTANT] Simulation Info: Simulation ended at tick 10."
        )
        assertCurrentLine(
            "[IMPORTANT] Simulation Info: Simulation ended at tick 10."
        )
        assertNextLine(
            "[IMPORTANT] Simulation Info: Simulation statistics are calculated."
        )
        assertNextLine(
            "[IMPORTANT] Simulation Statistics: Farm 0 collected 315009 g of harvest."
        )
    }
}
