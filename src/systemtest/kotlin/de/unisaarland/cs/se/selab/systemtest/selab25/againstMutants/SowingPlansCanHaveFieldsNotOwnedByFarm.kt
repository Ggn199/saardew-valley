package de.unisaarland.cs.se.selab.systemtest.selab25.againstMutants

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension
import de.unisaarland.cs.se.selab.systemtest.selab25.utils.LogLevel
import de.unisaarland.cs.se.selab.systemtest.selab25.utils.LogType

/**
 * System test to check if parsing works correctly
 */
class SowingPlansCanHaveFieldsNotOwnedByFarm : ExampleSystemTestExtension() {
    override val name = "SowingPlansCanHaveFieldsNotOwnedByFarm"
    override val description = "If passed it means that sowing plans can also " +
        "contain fields that are not owned by its owner farm."

    override val farms = "src/systemtest/resources/example/systemtest_sowing_plan_configs/farm_sowingplan_invalid.json"
    override val scenario = "example/systemtest_sowing_plan_configs/scenario_empty.json"
    override val map = "example/systemtest_sowing_plan_configs/BigMap22.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 1
    override val startYearTick = 19

    override suspend fun run() {
        val expectedLine = "[INFO] Initialization Info: BigMap22.json successfully parsed and validated."
        assert(skipUntilLogType(LogLevel.INFO, LogType.INITIALIZATION_INFO) == expectedLine)
        assertNextLine("[INFO] Initialization Info: farms_sowingplan.json successfully parsed and validated.")
        assertNextLine("[INFO] Initialization Info: scenario_empty.json successfully parsed and validated.")
    }
}
