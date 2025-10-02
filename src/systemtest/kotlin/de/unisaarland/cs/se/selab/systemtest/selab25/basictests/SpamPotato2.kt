package de.unisaarland.cs.se.selab.systemtest.selab25.basictests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * System test to check if parsing works correctly
 */
class SpamPotato2 : ExampleSystemTestExtension() {
    override val name = "SpamPotato2"
    override val description = "All actions with potato."

    override val farms = "example/incident_phase_jsons/bee_farm.json"
    override val scenario = "example/incident_phase_jsons/bee_happy.json"
    override val map = "example/incident_phase_jsons/bee_map.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 30
    override val startYearTick = 7

    override suspend fun run() {
        skipUntilString("[INFO] Simulation Info: Tick 4 started at tick 11 within the year.")
        assertNextLine("[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 1 PLANTATION tiles.")

        skipUntilString("[IMPORTANT] Farm: Farm 1 finished its actions.")
        listOf(3, 4, 5).forEach { incident ->
            assertNextLine(
                "[IMPORTANT] Incident: Incident $incident of type BEE_HAPPY happened and affected tiles 1,9,10,11,12."
            )
        }
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 1 changed to 729000 g of POTATO.")
        skipUntilString("[INFO] Simulation Info: Tick 6 started at tick 13 within the year.")
        assertNextLine("[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 4 PLANTATION tiles.")
        skipUntilString("[INFO] Harvest Estimate: Harvest estimate on tile 11 changed to 590490 g of POTATO.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 12 changed to 590490 g of POTATO.")
        assertNextLine("[DEBUG] Harvest Estimate: Required actions on tile 17 were not performed: MOWING,IRRIGATING.")
        skipUntilString("[DEBUG] Harvest Estimate: Required actions on tile 46 were not performed: IRRIGATING.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 46 changed to 424875 g of ALMOND.")
    }
}
