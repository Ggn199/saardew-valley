package de.unisaarland.cs.se.selab.systemtest.selab25.basictests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * tests drought.
 *
 */
class DroughtBeeHappyTest : ExampleSystemTestExtension() {
    override val name = "DroughtBeeHappyTest"
    override val description = "Tests if bee happy should affect the tiles affected by drought."

    override val farms = "example/droughtBeeHappyTest/farms_simple.json"
    override val scenario = "example/droughtBeeHappyTest/scenario_drought.json"
    override val map = "example/droughtBeeHappyTest/Atlantis.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 5
    override val startYearTick = 10

    override suspend fun run() {
        skipUntilString("[IMPORTANT] Farm: Farm 2 finished its actions.")
        assertNextLine("[IMPORTANT] Incident: Incident 1 of type DROUGHT happened and affected tiles 9,24,35,36.")
        assertNextLine("[IMPORTANT] Incident: Incident 2 of type DROUGHT happened and affected tiles 0,38.")
        assertNextLine("[IMPORTANT] Incident: Incident 3 of type DROUGHT happened and affected tiles 9,21,35.")
        assertNextLine("[IMPORTANT] Incident: Incident 4 of type BEE_HAPPY happened and affected tiles 9,37.")
        // assertNextLine("[IMPORTANT] Incident: Incident 4 of type BEE_HAPPY happened and affected tiles .")
    }
}
