package de.unisaarland.cs.se.selab.systemtest.selab25.basictests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension
import de.unisaarland.cs.se.selab.systemtest.selab25.utils.LogLevel
import de.unisaarland.cs.se.selab.systemtest.selab25.utils.LogType

/**
 * System test to check FarmHandler’s sowing phase execution.
 */
class SystemTestFarmHandlerSowing : ExampleSystemTestExtension() {
    override val name = "SystemTestFarmHandlerSowing"
    override val description = "Tests that a farm with a sowing plan leads to expected simulation flow and statistics."

    // JSONs located under src/systemtest/resources/example/
    override val farms = "example/sowing_test_jsons/sowing_farm.json"
    override val scenario = "example/scenario.json"
    override val map = "example/sowing_test_jsons/sowing_map.json"

    override val logLevel = "IMPORTANT"
    override val maxTicks = 1
    override val startYearTick = 9 // May, valid sowing time for POTATO

    override suspend fun run() {
        // Initialization logs
        assert(
            skipUntilLogType(LogLevel.INFO, LogType.INITIALIZATION_INFO) ==
                "[INFO] Initialization Info: sowing_map.json successfully parsed and validated."
        )
        assertNextLine("[INFO] Initialization Info: sowing_farms.json successfully parsed and validated.")
        assertNextLine("[INFO] Initialization Info: scenario.json successfully parsed and validated.")

        // Simulation start
        assertNextLine("[INFO] Simulation Info: Simulation started at tick $startYearTick within the year.")
        assertNextLine("[INFO] Simulation Info: Tick 0 started at tick $startYearTick within the year.")

        // Simulation end
        assertNextLine("[IMPORTANT] Simulation Info: Simulation ended at tick 0.")
        assertNextLine("[IMPORTANT] Simulation Info: Simulation statistics are calculated.")

        // Statistics
        assertNextLine("[IMPORTANT] Simulation Statistics: Farm 1 collected 0 g of harvest.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Total amount of POTATO harvested: 0 g.")
        assertNextLine(
            "[IMPORTANT] Simulation Statistics: Total harvest estimate still in fields and plantations: 1000000 g."
        )
    }
}
