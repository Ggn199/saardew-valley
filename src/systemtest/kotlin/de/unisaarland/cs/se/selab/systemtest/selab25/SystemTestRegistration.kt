package de.unisaarland.cs.se.selab.systemtest.selab25

import de.unisaarland.cs.se.selab.systemtest.selab25.basictests.CloudMergeTest
import de.unisaarland.cs.se.selab.systemtest.selab25.basictests.CloudMergeTest2
import de.unisaarland.cs.se.selab.systemtest.selab25.basictests.CloudPhaseTest
import de.unisaarland.cs.se.selab.systemtest.selab25.basictests.ExampleSystemTest
import de.unisaarland.cs.se.selab.systemtest.selab25.basictests.OneCloudMovement
import de.unisaarland.cs.se.selab.systemtest.selab25.basictests.OneCloudMovementOther
import de.unisaarland.cs.se.selab.systemtest.selab25.basictests.OneFarmOneHarvestingOnly
import de.unisaarland.cs.se.selab.systemtest.selab25.basictests.OneFarmOneSowingOnly
import de.unisaarland.cs.se.selab.systemtest.selab25.basictests.ReducingMoistureFiftySevenTicksPassed
import de.unisaarland.cs.se.selab.systemtest.selab25.basictests.ReducingMoistureShouldLogZero
import de.unisaarland.cs.se.selab.systemtest.selab25.basictests.SowingPlansCanHaveFieldsNotOwnedByFarm
import de.unisaarland.cs.se.selab.systemtest.selab25.basictests.SowingPlansCantHaveFieldsNotOwnedByFarm
import de.unisaarland.cs.se.selab.systemtest.selab25.basictests.SystemTestFarmHandlerSowing
import de.unisaarland.cs.se.selab.systemtest.selab25.basictests.SystemTestForParsing
import de.unisaarland.cs.se.selab.systemtest.selab25.basictests.SystemTestForParsingMaxTickZero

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
        testSuite.registerTest(SystemTestForParsing())
        testSuite.registerTest(ExampleSystemTest())
        testSuite.registerTest(SystemTestForParsingMaxTickZero())
        testSuite.registerTest(OneFarmOneSowingOnly())
        testSuite.registerTest(SystemTestFarmHandlerSowing())
        testSuite.registerTest(SowingPlansCanHaveFieldsNotOwnedByFarm())
        testSuite.registerTest(SowingPlansCantHaveFieldsNotOwnedByFarm())
        testSuite.registerTest(ReducingMoistureFiftySevenTicksPassed())
        testSuite.registerTest(ReducingMoistureShouldLogZero())
        testSuite.registerTest(OneFarmOneHarvestingOnly())
        testSuite.registerTest(CloudPhaseTest())
        testSuite.registerTest(CloudMergeTest())
        testSuite.registerTest(CloudMergeTest2())
        testSuite.registerTest(OneCloudMovement())
        testSuite.registerTest(OneCloudMovementOther())
    }

    /**
     * Register the tests you want to run against the validation mutants here!
     * The test only check validation, so they log messages will only possibly
     * be incorrect during the parsing/validation.
     * Everything after 'Simulation start' works correctly
     */
    fun registerSystemTestsMutantValidation(testSuite: SELab25TestSuite) {
        testSuite.registerTest(SystemTestForParsing())
        testSuite.registerTest(ExampleSystemTest())
        testSuite.registerTest(SystemTestForParsingMaxTickZero())
        testSuite.registerTest(OneFarmOneSowingOnly())
        testSuite.registerTest(SystemTestFarmHandlerSowing())
        testSuite.registerTest(SowingPlansCanHaveFieldsNotOwnedByFarm())
        testSuite.registerTest(SowingPlansCantHaveFieldsNotOwnedByFarm())
        testSuite.registerTest(ReducingMoistureFiftySevenTicksPassed())
        testSuite.registerTest(ReducingMoistureShouldLogZero())
        testSuite.registerTest(OneFarmOneHarvestingOnly())
        testSuite.registerTest(CloudPhaseTest())
        testSuite.registerTest(CloudMergeTest())
        testSuite.registerTest(CloudMergeTest2())
        testSuite.registerTest(OneCloudMovement())
        testSuite.registerTest(OneCloudMovementOther())
    }

    /**
     * The same as above, but the log message only (possibly) become incorrect
     * from the 'Simulation start' log onwards
     */
    fun registerSystemTestsMutantSimulation(testSuite: SELab25TestSuite) {
        testSuite.registerTest(SystemTestForParsing())
        testSuite.registerTest(ExampleSystemTest())
        testSuite.registerTest(SystemTestForParsingMaxTickZero())
        testSuite.registerTest(OneFarmOneSowingOnly())
        testSuite.registerTest(SystemTestFarmHandlerSowing())
        testSuite.registerTest(SowingPlansCanHaveFieldsNotOwnedByFarm())
        testSuite.registerTest(SowingPlansCantHaveFieldsNotOwnedByFarm())
        testSuite.registerTest(ReducingMoistureFiftySevenTicksPassed())
        testSuite.registerTest(ReducingMoistureShouldLogZero())
        testSuite.registerTest(OneFarmOneHarvestingOnly())
        testSuite.registerTest(CloudPhaseTest())
        testSuite.registerTest(CloudMergeTest())
        testSuite.registerTest(CloudMergeTest2())
        testSuite.registerTest(OneCloudMovement())
        testSuite.registerTest(OneCloudMovementOther())
    }
}
