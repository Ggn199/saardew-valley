package de.unisaarland.cs.se.selab.systemtest.selab25.basictests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension
const val DROUGHT_LOG =
    "[IMPORTANT] Incident: Incident 0 of type DROUGHT happened and affected tiles 9,19."
const val ANIMAL_ATTACK_LOG =
    "[IMPORTANT] Incident: Incident 1 of type ANIMAL_ATTACK happened and affected tiles 0."
const val HARVEST_EST_APPLE1 =
    "[INFO] Harvest Estimate: Harvest estimate on tile 1 changed to 480127 g of APPLE."
const val HARVEST_EST_CHERRY0 =
    "[INFO] Harvest Estimate: Harvest estimate on tile 9 changed to 0 g of CHERRY."
const val HARVEST_EST_APPLE0 =
    "[INFO] Harvest Estimate: Harvest estimate on tile 19 changed to 0 g of APPLE."
const val TICK3 =
    "[INFO] Simulation Info: Tick 3 started at tick 16 within the year."
const val SOIL_OK =
    "[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles."
const val FARM_START =
    "[IMPORTANT] Farm: Farm 0 starts its actions."
const val FARM_PLANS =
    "[DEBUG] Farm: Farm 0 has the following active sowing plans it intends to pursue in this tick: 0."
const val FARM_FINISHED =
    "[IMPORTANT] Farm: Farm 0 finished its actions."
const val HARVEST_EST_APPLE2 =
    "[INFO] Harvest Estimate: Harvest estimate on tile 1 changed to 315009 g of APPLE."
const val TICK4 =
    "[INFO] Simulation Info: Tick 4 started at tick 17 within the year."
const val FARM_ACTION =
    "[IMPORTANT] Farm Action: Machine 0 performs HARVESTING on tile 1 for 4 days."
const val FARM_HARVEST =
    "[IMPORTANT] Farm Harvest: Machine 0 has collected 315009 g of APPLE harvest."
const val MACHINE_RETURN =
    "[IMPORTANT] Farm Machine: Machine 0 is finished and returns to the shed at 18."
const val MACHINE_UNLOAD =
    "[IMPORTANT] Farm Machine: Machine 0 unloads 315009 g of APPLE harvest in the shed."
const val SIM_END =
    "[IMPORTANT] Simulation Info: Simulation ended at tick 10."
const val SIM_STATS =
    "[IMPORTANT] Simulation Info: Simulation statistics are calculated."
const val FARM_TOTAL =
    "[IMPORTANT] Simulation Statistics: Farm 0 collected 315009 g of harvest."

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
        // ---- constants for long logs ----

        // ---- actual test flow ----
        skipUntilString(DROUGHT_LOG)
        assertNextLine(ANIMAL_ATTACK_LOG)
        assertNextLine(HARVEST_EST_APPLE1)
        assertNextLine(HARVEST_EST_CHERRY0)
        assertNextLine(HARVEST_EST_APPLE0)
        assertNextLine(TICK3)
        assertNextLine(SOIL_OK)
        assertNextLine(FARM_START)
        assertNextLine(FARM_PLANS)
        assertNextLine(FARM_FINISHED)
        assertNextLine(HARVEST_EST_APPLE2)
        assertNextLine(TICK4)
        assertNextLine(SOIL_OK)
        assertNextLine(FARM_START)
        assertNextLine(FARM_PLANS)
        assertNextLine(FARM_ACTION)
        assertNextLine(FARM_HARVEST)
        assertNextLine(MACHINE_RETURN)
        assertNextLine(MACHINE_UNLOAD)
        skipUntilString(SIM_END)
        assertCurrentLine(SIM_END)
        assertNextLine(SIM_STATS)
        assertNextLine(FARM_TOTAL)
    }
}
