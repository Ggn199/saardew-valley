package de.unisaarland.cs.se.selab.systemtest.selab25.againstMutants

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * System test to check if parsing works correctly
 */
class SowingPlansCantHaveFieldsNotOwnedByFarm : ExampleSystemTestExtension() {
    override val name = "SowingPlansCantHaveFieldsNotOwnedByFarm"
    override val description = "If passed it means that sowing plans can only " +
        "contain fields that are owned by its owner farm."

    override val farms = "example/systemtest_sowing_plan_configs/farm_sowingplan_valid.json"
    override val scenario = "example/systemtest_sowing_plan_configs/scenario_empty.json"
    override val map = "example/systemtest_sowing_plan_configs/BigMap22.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 1
    override val startYearTick = 19

    override suspend fun run() {
        assertNextLine("[INFO] Initialization Info: BigMap22.json successfully parsed and validated.")
        assertNextLine("[IMPORTANT] Initialization Info: farm_sowingplan_valid.json is invalid.")
    }
}
