package de.unisaarland.cs.se.selab.systemtest.selab25.basictests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * tests spam bee happy incident.
 *
 */
class SpamBee : ExampleSystemTestExtension() {
    override val name = "SpamBee"
    override val description = "BeeHappy happen and affects tiles only once"

    override val farms = "example/incident_phase_jsons/bee_farm2.json"
    override val scenario = "example/incident_phase_jsons/bee_happy2.json"
    override val map = "example/incident_phase_jsons/bee_map2.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 4
    override val startYearTick = 7

    override suspend fun run() {
        val farmFinish = "[IMPORTANT] Farm: Farm 1 finished its actions."

        skipUntilString("[INFO] Simulation Info: Tick 2 started at tick 9 within the year.")
        skipUntilString(farmFinish)
        assertNextLine("[IMPORTANT] Incident: Incident 3 of type BEE_HAPPY happened and affected tiles 17,18,19,46.")
        assertNextLine("[IMPORTANT] Incident: Incident 4 of type BEE_HAPPY happened and affected tiles 17,18,19,46.")
        assertNextLine("[IMPORTANT] Incident: Incident 5 of type BEE_HAPPY happened and affected tiles 17,18,19,46.")
        skipUntilString("[INFO] Harvest Estimate: Harvest estimate on tile 12 changed to 900000 g of POTATO.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 17 changed to 1437480 g of CHERRY.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 18 changed to 1437480 g of CHERRY.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 19 changed to 1437480 g of CHERRY.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 46 changed to 1437480 g of CHERRY.")

        skipUntilString("[INFO] Simulation Info: Tick 3 started at tick 10 within the year.")
        assertNextLine("[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles.")
        assertNextLine("[IMPORTANT] Farm: Farm 1 starts its actions.")
        assertNextLine(
            "[DEBUG] Farm: Farm 1 has the following active sowing plans it intends to pursue in this tick: ."
        )
        assertNextLine(farmFinish)
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 1 changed to 810000 g of POTATO.")
        skipUntilString("[INFO] Harvest Estimate: Harvest estimate on tile 12 changed to 810000 g of POTATO.")

        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 17 changed to 1293732 g of CHERRY.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 18 changed to 1293732 g of CHERRY.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 19 changed to 1293732 g of CHERRY.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 46 changed to 1293732 g of CHERRY.")
    }
}
