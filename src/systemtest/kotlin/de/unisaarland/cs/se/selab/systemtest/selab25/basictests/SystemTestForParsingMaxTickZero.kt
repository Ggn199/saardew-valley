package de.unisaarland.cs.se.selab.systemtest.selab25.basictests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension
import de.unisaarland.cs.se.selab.systemtest.selab25.utils.LogLevel
import de.unisaarland.cs.se.selab.systemtest.selab25.utils.LogType

/**
 * System test to check if parsing works correctly
 */
class SystemTestForParsingMaxTickZero : ExampleSystemTestExtension() {
    override val name = "SystemTestForParsingMaxTickZero"
    override val description = "Tests if the simulation can parse the input files" +
        " and run without errors with maxTicks set to 0."

    // Paths are relative from the `src/systemtest/resources` directory.
    override val farms = "example/farms_simple.json"
    val farmConfig = "farms_simple.json"
    override val scenario = "example/scenario_empty.json"
    val scenarioConfig = "scenario_empty.json"
    override val map = "example/map.json"
    val mapConfig = "map.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 0
    override val startYearTick = 1

    override suspend fun run() {
        val expectedLine = "[INFO] Initialization Info: $mapConfig successfully parsed and validated."
        assert(skipUntilLogType(LogLevel.INFO, LogType.INITIALIZATION_INFO) == expectedLine)
        assertNextLine("[INFO] Initialization Info: $farmConfig successfully parsed and validated.")
        assertNextLine("[INFO] Initialization Info: $scenarioConfig successfully parsed and validated.")
        assertNextLine("[IMPORTANT] Simulation Info: Simulation statistics are calculated.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Farm 0 collected 0 g of harvest.")
        listOf("POTATO", "WHEAT", "OAT", "PUMPKIN", "APPLE", "GRAPE", "ALMOND", "CHERRY").forEach { plant ->
            assertNextLine("[IMPORTANT] Simulation Statistics: Total amount of $plant harvested: 0 g.")
        }
        assertNextLine(
            "[IMPORTANT] Simulation Statistics: Total harvest estimate still in fields and plantations: 1700000 g."
        )
    }
}
