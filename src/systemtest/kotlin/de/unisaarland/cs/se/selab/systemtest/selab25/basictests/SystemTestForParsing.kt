package de.unisaarland.cs.se.selab.systemtest.selab25.basictests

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
    override val farms = "example/farms.json"
    override val scenario = "example/scenario.json"
    override val map = "example/map.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 1
    override val startYearTick = 1

    override suspend fun run() {
        val filename = "map.json"
        val expectedLine = "[INFO] Initialization Info: $filename successfully parsed and validated."
        assert(skipUntilLogType(LogLevel.INFO, LogType.INITIALIZATION_INFO) == expectedLine)
        assertNextLine("[INFO] Initialization Info: farms.json successfully parsed and validated.")
        assertNextLine("[INFO] Initialization Info: scenario.json successfully parsed and validated.")
        assertNextLine("[INFO] Simulation Info: Simulation started at tick $startYearTick within the year.")
    }
}
