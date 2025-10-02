package de.unisaarland.cs.se.selab.systemtest.selab25.basictests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * System test to check if parsing works correctly
 */
class SpamAnimalTesting : ExampleSystemTestExtension() {
    override val name = "SpamAnimalTesting"
    override val description = "Ensure the tiles are not affected by multiple FORESTs"

    override val farms = "example/incident_phase_jsons/animal_farm.json"
    override val scenario = "example/incident_phase_jsons/animal_scenario.json"
    override val map = "example/incident_phase_jsons/animal_map.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 2
    override val startYearTick = 7

    override suspend fun run() {
        skipUntilString("[IMPORTANT] Farm: Farm 1 finished its actions.")
        assertNextLine(
            "[IMPORTANT] Incident: Incident 5 of type ANIMAL_ATTACK " +
                "happened and affected tiles 1,2,9,10,11,17,18,19,45,46."
        )
        assertNextLine(
            "[IMPORTANT] Incident: Incident 6 of type ANIMAL_ATTACK " +
                "happened and affected tiles 1,2,9,10,11,17,18,19,45,46."
        )
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 17 changed to 648000 g of ALMOND.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 18 changed to 648000 g of ALMOND.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 19 changed to 648000 g of ALMOND.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 46 changed to 648000 g of ALMOND.")
    }
}
