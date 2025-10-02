package de.unisaarland.cs.se.selab.systemtest.selab25

import de.unisaarland.cs.se.selab.systemtest.selab25.basictests.BeeHappyPumpkin
import de.unisaarland.cs.se.selab.systemtest.selab25.basictests.BrokenMachine
import de.unisaarland.cs.se.selab.systemtest.selab25.basictests.CloudMergeTest
import de.unisaarland.cs.se.selab.systemtest.selab25.basictests.CloudStack
import de.unisaarland.cs.se.selab.systemtest.selab25.basictests.DroughtBeeHappyTest
import de.unisaarland.cs.se.selab.systemtest.selab25.basictests.DroughtMutantCatcher
import de.unisaarland.cs.se.selab.systemtest.selab25.basictests.DroughtTestingWithEstimateChanged
import de.unisaarland.cs.se.selab.systemtest.selab25.basictests.FarmActionsAndCloudsTesting
import de.unisaarland.cs.se.selab.systemtest.selab25.basictests.FarmParserTesting
import de.unisaarland.cs.se.selab.systemtest.selab25.basictests.HarvestingAfterDroughtTest
import de.unisaarland.cs.se.selab.systemtest.selab25.basictests.HarvestingBees
import de.unisaarland.cs.se.selab.systemtest.selab25.basictests.HarvestingOrderTest
import de.unisaarland.cs.se.selab.systemtest.selab25.basictests.MachineBack
import de.unisaarland.cs.se.selab.systemtest.selab25.basictests.MadCityExpansionCloudEventsTest
import de.unisaarland.cs.se.selab.systemtest.selab25.basictests.MadCityExpansionIncidentsTest
import de.unisaarland.cs.se.selab.systemtest.selab25.basictests.MadCityExpansionMoistureReduction
import de.unisaarland.cs.se.selab.systemtest.selab25.basictests.MapParserTesting
import de.unisaarland.cs.se.selab.systemtest.selab25.basictests.ParserTesting
import de.unisaarland.cs.se.selab.systemtest.selab25.basictests.ReducingMoistureFiftySevenTicksPassed
import de.unisaarland.cs.se.selab.systemtest.selab25.basictests.ReducingMoistureTest
import de.unisaarland.cs.se.selab.systemtest.selab25.basictests.ScenarioParserTesting
import de.unisaarland.cs.se.selab.systemtest.selab25.basictests.SpamAnimalTesting
import de.unisaarland.cs.se.selab.systemtest.selab25.basictests.SpamBee
import de.unisaarland.cs.se.selab.systemtest.selab25.basictests.SpamCityExpansion
import de.unisaarland.cs.se.selab.systemtest.selab25.basictests.SpamPotato
import de.unisaarland.cs.se.selab.systemtest.selab25.basictests.SpamWheat
import de.unisaarland.cs.se.selab.systemtest.selab25.basictests.SystemTestForParsingMaxTickZero
import de.unisaarland.cs.se.selab.systemtest.selab25.invalidmaptests.InvalidFarmsteadAdjoinsFieldTest
import de.unisaarland.cs.se.selab.systemtest.selab25.passingtests.BeeHappyHarvestTesting
import de.unisaarland.cs.se.selab.systemtest.selab25.passingtests.BeeHappyTesting
import de.unisaarland.cs.se.selab.systemtest.selab25.passingtests.CloudPhaseTest
import de.unisaarland.cs.se.selab.systemtest.selab25.passingtests.DroughtTestingWithout
import de.unisaarland.cs.se.selab.systemtest.selab25.passingtests.ExampleSystemTest
import de.unisaarland.cs.se.selab.systemtest.selab25.passingtests.HarvesteEstimatePenalized
import de.unisaarland.cs.se.selab.systemtest.selab25.passingtests.LateSowingBrokenMachineTest
import de.unisaarland.cs.se.selab.systemtest.selab25.passingtests.OneCloudMovement
import de.unisaarland.cs.se.selab.systemtest.selab25.passingtests.OneCloudMovementOther
import de.unisaarland.cs.se.selab.systemtest.selab25.passingtests.OneCloudMovementRainBefore5K
import de.unisaarland.cs.se.selab.systemtest.selab25.passingtests.OneFarmOneHarvestingOnly
import de.unisaarland.cs.se.selab.systemtest.selab25.passingtests.OneFarmOneSowingOnly
import de.unisaarland.cs.se.selab.systemtest.selab25.passingtests.ReducingMoistureShouldLogZero
import de.unisaarland.cs.se.selab.systemtest.selab25.passingtests.SimulationTest
import de.unisaarland.cs.se.selab.systemtest.selab25.passingtests.SowingPlansCanHaveFieldsNotOwnedByFarm
import de.unisaarland.cs.se.selab.systemtest.selab25.passingtests.SpamCloudIncident
import de.unisaarland.cs.se.selab.systemtest.selab25.passingtests.SpamHarvesting
import de.unisaarland.cs.se.selab.systemtest.selab25.passingtests.SystemTestFarmHandlerSowing
import de.unisaarland.cs.se.selab.systemtest.selab25.passingtests.SystemTestForParsing
import de.unisaarland.cs.se.selab.systemtest.selab25.passingtests.ValidateForestVillage
import de.unisaarland.cs.se.selab.systemtest.selab25.basictests.SoilMoistureLowww
import de.unisaarland.cs.se.selab.systemtest.selab25.basictests.IncidentMadnessTest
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
        testSuite.registerTest(IncidentMadnessTest())
        testSuite.registerTest(MadCityExpansionIncidentsTest())
        testSuite.registerTest(SoilMoistureLowww())
        testSuite.registerTest(HarvestingOrderTest())
        testSuite.registerTest(HarvestingAfterDroughtTest())
        testSuite.registerTest(LateSowingBrokenMachineTest())
        testSuite.registerTest(InvalidFarmsteadAdjoinsFieldTest())
        testSuite.registerTest(MadCityExpansionMoistureReduction())
        testSuite.registerTest(MadCityExpansionCloudEventsTest())
        testSuite.registerTest(SystemTestFarmHandlerSowing())
        testSuite.registerTest(SystemTestForParsing())
        testSuite.registerTest(ExampleSystemTest())
        testSuite.registerTest(SystemTestForParsingMaxTickZero())
        testSuite.registerTest(OneFarmOneSowingOnly())
        testSuite.registerTest(SowingPlansCanHaveFieldsNotOwnedByFarm())
        testSuite.registerTest(ReducingMoistureFiftySevenTicksPassed())
        testSuite.registerTest(ReducingMoistureShouldLogZero())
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
        testSuite.registerTest(SpamHarvesting())
        testSuite.registerTest(SimulationTest())
        testSuite.registerTest(DroughtTestingWithEstimateChanged())
        testSuite.registerTest(DroughtTestingWithout())
        testSuite.registerTest(BeeHappyTesting())
        testSuite.registerTest(BeeHappyHarvestTesting())
        testSuite.registerTest(BeeHappyPumpkin())
        testSuite.registerTest(DroughtBeeHappyTest())
        testSuite.registerTest(FarmParserTesting())
        testSuite.registerTest(ScenarioParserTesting())
        testSuite.registerTest(MapParserTesting())
        testSuite.registerTest(ParserTesting())
        testSuite.registerTest(SpamCityExpansion())
        testSuite.registerTest(SpamAnimalTesting())
        testSuite.registerTest(SpamBee())
        testSuite.registerTest(SpamWheat())
        testSuite.registerTest(FarmActionsAndCloudsTesting())
        testSuite.registerTest(DroughtMutantCatcher())
        testSuite.registerTest(FarmActionsAndCloudsTesting())
        testSuite.registerTest(BrokenMachine())
        testSuite.registerTest(MachineBack())
        testSuite.registerTest(HarvestingBees())
        testSuite.registerTest(SpamPotato())
        testSuite.registerTest(CloudStack())
    }

    /**
     * Register the tests you want to run against the validation mutants here!
     * The test only check validation, so they log messages will only possibly
     * be incorrect during the parsing/validation.
     * Everything after 'Simulation start' works correctly
     */
    fun registerSystemTestsMutantValidation(testSuite: SELab25TestSuite) {
        testSuite.registerTest(SpamCloudIncident())
        testSuite.registerTest(CloudPhaseTest())
        testSuite.registerTest(SpamHarvesting())
        testSuite.registerTest(SpamCloudIncident())
        testSuite.registerTest(SimulationTest())
        testSuite.registerTest(HarvesteEstimatePenalized())
        testSuite.registerTest(SpamCityExpansion())
        testSuite.registerTest(SpamAnimalTesting())
        testSuite.registerTest(BeeHappyHarvestTesting())
        testSuite.registerTest(MachineBack())
        testSuite.registerTest(DroughtMutantCatcher())
        testSuite.registerTest(FarmActionsAndCloudsTesting())
        testSuite.registerTest(SpamWheat())
        testSuite.registerTest(LateSowingBrokenMachineTest())
        testSuite.registerTest(HarvestingBees())
    }

    /**
     * The same as above, but the log message only (possibly) become incorrect
     * from the 'Simulation start' log onwards
     */
    fun registerSystemTestsMutantSimulation(testSuite: SELab25TestSuite) {
        testSuite.registerTest(SpamCloudIncident())
        testSuite.registerTest(CloudPhaseTest())
        testSuite.registerTest(SpamHarvesting())
        testSuite.registerTest(SpamCloudIncident())
        testSuite.registerTest(SimulationTest())
        testSuite.registerTest(HarvesteEstimatePenalized())
        testSuite.registerTest(SpamCityExpansion())
        testSuite.registerTest(SpamAnimalTesting())
        testSuite.registerTest(BeeHappyHarvestTesting())
        testSuite.registerTest(MachineBack())
        testSuite.registerTest(DroughtMutantCatcher())
        testSuite.registerTest(FarmActionsAndCloudsTesting())
        testSuite.registerTest(SpamWheat())
        testSuite.registerTest(LateSowingBrokenMachineTest())
        testSuite.registerTest(HarvestingBees())
    }
}
