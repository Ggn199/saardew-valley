package de.unisaarland.cs.se.selab.systemtest.selab25.passingtests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension
import de.unisaarland.cs.se.selab.systemtest.selab25.utils.LogLevel
import de.unisaarland.cs.se.selab.systemtest.selab25.utils.LogType

/**
 * System test to check if parsing works correctly
 */
class SystemTestForParsing : ExampleSystemTestExtension() {
    override val name = "SystemTestForParsing"
    override val description = "Tests if the simulation can parse the input files and run without errors."

    // Paths are relative from the `src/systemtest/resources` directory.
    override val farms = "example/farms_simple.json"
    val farmConfig = "farms_simple.json"
    override val scenario = "example/scenario_empty.json"
    val scenarioConfig = "scenario_empty.json"
    override val map = "example/map.json"
    val mapConfig = "map.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 1
    override val startYearTick = 1

    override suspend fun run() {
        val expectedLine = "[INFO] Initialization Info: $mapConfig successfully parsed and validated."
        assert(skipUntilLogType(LogLevel.INFO, LogType.INITIALIZATION_INFO) == expectedLine)
        assertNextLine("[INFO] Initialization Info: $farmConfig successfully parsed and validated.")
        assertNextLine("[INFO] Initialization Info: $scenarioConfig successfully parsed and validated.")
        assertNextLine("[INFO] Simulation Info: Simulation started at tick $startYearTick within the year.")
        assertNextLine("[INFO] Simulation Info: Tick 0 started at tick $startYearTick within the year.")
    }
}
