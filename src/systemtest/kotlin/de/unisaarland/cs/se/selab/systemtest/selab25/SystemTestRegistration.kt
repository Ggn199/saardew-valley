package de.unisaarland.cs.se.selab.systemtest.selab25

import de.unisaarland.cs.se.selab.systemtest.selab25.againstMutants.SowingPlansCantHaveFieldsNotOwnedByFarm
import de.unisaarland.cs.se.selab.systemtest.selab25.basictests.CloudMergeTest
import de.unisaarland.cs.se.selab.systemtest.selab25.basictests.CloudMergeTest2
import de.unisaarland.cs.se.selab.systemtest.selab25.basictests.CloudMergeTest3
import de.unisaarland.cs.se.selab.systemtest.selab25.basictests.CloudMergeTest4
import de.unisaarland.cs.se.selab.systemtest.selab25.basictests.ExampleSystemTest
import de.unisaarland.cs.se.selab.systemtest.selab25.basictests.HarvesteEstimatePenalized
import de.unisaarland.cs.se.selab.systemtest.selab25.basictests.InitAndTick0StartTest
import de.unisaarland.cs.se.selab.systemtest.selab25.basictests.OneFarmOneSowingOnly
import de.unisaarland.cs.se.selab.systemtest.selab25.basictests.ReducingMoistureShouldNotLogZero
import de.unisaarland.cs.se.selab.systemtest.selab25.basictests.ReducingMoistureTest
import de.unisaarland.cs.se.selab.systemtest.selab25.basictests.SimulationTest
import de.unisaarland.cs.se.selab.systemtest.selab25.basictests.SystemTestFarmHandlerSowing
import de.unisaarland.cs.se.selab.systemtest.selab25.basictests.SystemTestForParsingMaxTickZero
import de.unisaarland.cs.se.selab.systemtest.selab25.basictests.Tick0Cloud1UnionOrderTest
import de.unisaarland.cs.se.selab.systemtest.selab25.basictests.Tick0Cloud2PathTest
import de.unisaarland.cs.se.selab.systemtest.selab25.basictests.Tick0Cloud3StuckTest
import de.unisaarland.cs.se.selab.systemtest.selab25.basictests.Tick0Cloud5LifecycleTest
import de.unisaarland.cs.se.selab.systemtest.selab25.basictests.Tick0FarmAndIncidentsTest
import de.unisaarland.cs.se.selab.systemtest.selab25.basictests.Tick1Cloud0UnionTest
import de.unisaarland.cs.se.selab.systemtest.selab25.basictests.Tick1Cloud1ThenCloud4LifecycleTest
import de.unisaarland.cs.se.selab.systemtest.selab25.passingtests.CloudPhaseTest
import de.unisaarland.cs.se.selab.systemtest.selab25.passingtests.OneCloudMovement
import de.unisaarland.cs.se.selab.systemtest.selab25.passingtests.OneCloudMovementOther
import de.unisaarland.cs.se.selab.systemtest.selab25.passingtests.OneCloudMovementRainBefore5K
import de.unisaarland.cs.se.selab.systemtest.selab25.passingtests.OneFarmOneHarvestingOnly
import de.unisaarland.cs.se.selab.systemtest.selab25.passingtests.ReducingMoistureFiftySevenTicksPassed
import de.unisaarland.cs.se.selab.systemtest.selab25.passingtests.ReducingMoistureShouldLogZero
import de.unisaarland.cs.se.selab.systemtest.selab25.passingtests.SowingPlansCanHaveFieldsNotOwnedByFarm
import de.unisaarland.cs.se.selab.systemtest.selab25.passingtests.SpamCloudIncident
import de.unisaarland.cs.se.selab.systemtest.selab25.passingtests.SpamHarvesting
import de.unisaarland.cs.se.selab.systemtest.selab25.passingtests.SystemTestForParsing
import de.unisaarland.cs.se.selab.systemtest.selab25.passingtests.ValidateForestVillage
/**
 * Used for test registration
 */

object SystemTestRegistration {
    /**
     * Register your tests to run against the reference implementation!
     * This can also be used to debug our system test, or to see if we
     * understood something correctly or not (everything should work
     * the same as their reference implementation)
     */
    fun registerSystemTestsForReferenceImplementation(testSuite: SELab25TestSuite) {
        testSuite.registerTest(SystemTestFarmHandlerSowing())
        testSuite.registerTest(SystemTestForParsing())
        testSuite.registerTest(ExampleSystemTest())
        testSuite.registerTest(SystemTestForParsingMaxTickZero())
        testSuite.registerTest(OneFarmOneSowingOnly())
        testSuite.registerTest(SowingPlansCanHaveFieldsNotOwnedByFarm())
        testSuite.registerTest(SowingPlansCantHaveFieldsNotOwnedByFarm())
        testSuite.registerTest(ReducingMoistureFiftySevenTicksPassed())
        testSuite.registerTest(ReducingMoistureShouldLogZero())
        testSuite.registerTest(ReducingMoistureShouldNotLogZero())
        testSuite.registerTest(OneFarmOneHarvestingOnly())
        testSuite.registerTest(CloudPhaseTest())
        testSuite.registerTest(CloudMergeTest())
        testSuite.registerTest(OneCloudMovement())
        testSuite.registerTest(OneCloudMovementOther())
        testSuite.registerTest(SpamCloudIncident())
        testSuite.registerTest(ReducingMoistureTest())
        testSuite.registerTest(HarvesteEstimatePenalized())
        testSuite.registerTest(OneCloudMovementRainBefore5K())
        testSuite.registerTest(ValidateForestVillage())
        testSuite.registerTest(CloudMergeTest2())
        testSuite.registerTest(CloudMergeTest3())
        testSuite.registerTest(CloudMergeTest4())
        testSuite.registerTest(InitAndTick0StartTest())
        testSuite.registerTest(Tick0Cloud2PathTest())
        testSuite.registerTest(Tick0Cloud1UnionOrderTest())
        testSuite.registerTest(Tick0Cloud3StuckTest())
        testSuite.registerTest(Tick0Cloud5LifecycleTest())
        testSuite.registerTest(Tick0FarmAndIncidentsTest())
        testSuite.registerTest(Tick1Cloud0UnionTest())
        testSuite.registerTest(Tick1Cloud1ThenCloud4LifecycleTest())
        testSuite.registerTest(SpamHarvesting())
        testSuite.registerTest(SimulationTest())
    }

    /**
     * Register the tests you want to run against the validation mutants here!
     * The test only check validation, so they log messages will only possibly
     * be incorrect during the parsing/validation.
     * Everything after 'Simulation start' works correctly
     */
    fun registerSystemTestsMutantValidation(testSuite: SELab25TestSuite) {
        testSuite.registerTest(SowingPlansCanHaveFieldsNotOwnedByFarm())
        testSuite.registerTest(SpamCloudIncident())
        testSuite.registerTest(CloudPhaseTest())
        testSuite.registerTest(ReducingMoistureFiftySevenTicksPassed())
        testSuite.registerTest(ReducingMoistureShouldLogZero())
        testSuite.registerTest(OneCloudMovementRainBefore5K())
        testSuite.registerTest(ValidateForestVillage())
        testSuite.registerTest(SpamHarvesting())
        testSuite.registerTest(SystemTestForParsing())
        testSuite.registerTest(OneCloudMovement())
        testSuite.registerTest(OneCloudMovementOther())
        testSuite.registerTest(OneFarmOneHarvestingOnly())
    }

    /**
     * The same as above, but the log message only (possibly) become incorrect
     * from the 'Simulation start' log onwards
     */
    fun registerSystemTestsMutantSimulation(testSuite: SELab25TestSuite) {
        testSuite.registerTest(SowingPlansCanHaveFieldsNotOwnedByFarm())
        testSuite.registerTest(SpamCloudIncident())
        testSuite.registerTest(CloudPhaseTest())
        testSuite.registerTest(ReducingMoistureFiftySevenTicksPassed())
        testSuite.registerTest(ReducingMoistureShouldLogZero())
        testSuite.registerTest(OneCloudMovementRainBefore5K())
        testSuite.registerTest(ValidateForestVillage())
        testSuite.registerTest(SpamHarvesting())
        testSuite.registerTest(SystemTestForParsing())
        testSuite.registerTest(OneCloudMovement())
        testSuite.registerTest(OneCloudMovementOther())
        testSuite.registerTest(OneFarmOneHarvestingOnly())
    }
}
