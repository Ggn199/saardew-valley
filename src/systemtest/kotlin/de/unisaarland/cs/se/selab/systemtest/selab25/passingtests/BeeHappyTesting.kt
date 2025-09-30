package de.unisaarland.cs.se.selab.systemtest.selab25.passingtests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * tests drought.
 *
 */
class BeeHappyTesting : ExampleSystemTestExtension() {
    override val name = "BeeHappyTesting"
    override val description = "BeeHappyTesting"

    override val farms = "example/beeHappyTest/farms_simple.json"
    override val scenario = "example/beeHappyTest/scenario_beehappy.json"
    override val map = "example/beeHappyTest/Atlantis.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 10
    override val startYearTick = 8

    override suspend fun run() {
        skipUntilString("[IMPORTANT] Farm Action: Machine 0 performs WEEDING on tile 36 for 4 days.")
        assertNextLine("[IMPORTANT] Farm Machine: Machine 0 is finished and returns to the shed at 18.")
        assertNextLine("[IMPORTANT] Farm: Farm 2 finished its actions.")
        assertNextLine("[IMPORTANT] Incident: Incident 1 of type BEE_HAPPY happened and affected tiles 24.")
        assertNextLine("[IMPORTANT] Incident: Incident 2 of type BEE_HAPPY happened and affected tiles 9.")
        assertNextLine("[IMPORTANT] Incident: Incident 3 of type BEE_HAPPY happened and affected tiles 9,24.")
    }
}
