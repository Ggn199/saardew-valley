package general

import de.unisaarland.cs.se.selab.ActionType
import de.unisaarland.cs.se.selab.LogLevel
import de.unisaarland.cs.se.selab.Logger
import de.unisaarland.cs.se.selab.farm.Farm
import de.unisaarland.cs.se.selab.farm.FarmHandler
import de.unisaarland.cs.se.selab.farm.Machine
import de.unisaarland.cs.se.selab.map.TileMap
import de.unisaarland.cs.se.selab.plant.FieldPlantType
import org.junit.jupiter.api.Assertions.assertDoesNotThrow
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.Mockito.mock
// import org.junit.jupiter.api.Assertions.assertNull
// import org.mockito.kotlin.atLeastOnce
// import org.mockito.kotlin.verify
// import org.mockito.kotlin.whenever
// import de.unisaarland.cs.se.selab.farm.SowingPlan
// import de.unisaarland.cs.se.selab.map.Coordinate
// import de.unisaarland.cs.se.selab.map.Plantable
// import de.unisaarland.cs.se.selab.map.PlantableState
// import de.unisaarland.cs.se.selab.map.TileType

class FarmHandlerTesting {

    private lateinit var tileMap: TileMap
    private lateinit var farmHandler: FarmHandler
    private lateinit var testFarm: Farm

    @BeforeEach
    fun setUp() {
        tileMap = mock(TileMap::class.java)

        testFarm = Farm(
            id = 1,
            name = "Mock Farm",
            farmsteads = emptyList(),
            fields = emptyList(),
            plantations = emptyList(),
            machines = mutableListOf(),
            sowingPlans = emptyList()
        )

        farmHandler = FarmHandler(tileMap, mutableListOf(testFarm))

        Logger.configure(LogLevel.DEBUG, "stdout")
    }

    @Test
    fun testFarmHandlerInitialization() {
        assertEquals(1, farmHandler.farms.size)
        assertEquals("Mock Farm", farmHandler.farms[0].name)
    }

    @Test
    fun testStartFarmPhaseCompletesWithoutErrors() {
        assertDoesNotThrow {
            farmHandler.startFarmPhase(currentTick = 0, yearTick = 5)
        }
    }

    @Test
    fun testFarmHandlerWithMultipleFarms() {
        val secondFarm = Farm(
            id = 2,
            name = "Second Farm",
            farmsteads = emptyList(),
            fields = emptyList(),
            plantations = emptyList(),
            machines = mutableListOf(),
            sowingPlans = emptyList()
        )
        farmHandler.farms.add(secondFarm)

        assertEquals(2, farmHandler.farms.size)
        assertEquals("Second Farm", farmHandler.farms[1].name)
    }

 /*   @Test
    fun testEmptyFarmLogsStartAndFinish() {
        mockStatic(Logger::class.java).use { mocked ->
            farmHandler.startFarmPhase(currentTick = 0, yearTick = 1)

            mocked.verify { Logger.logFarmStart(1) }
            mocked.verify { Logger.logFarmFinished(1) }
        }
    }
*/

    @Test
    fun testMachineAvailability() {
        val machine = Machine(
            id = 1,
            name = "Harvester",
            actions = listOf(ActionType.HARVESTING),
            duration = 5,
            plants = listOf(FieldPlantType.WHEAT),
            homeFarmsteadTileId = 1
        )

        assertTrue(machine.isAvailable())

        machine.used = true
        assertFalse(machine.isAvailable())

        machine.used = false
        machine.brokenTicksLeft = 2
        assertFalse(machine.isAvailable())

        machine.brokenTicksLeft = 0
        assertTrue(machine.isAvailable())
    }

    @Test
    fun testStartFarmPhaseResetsMachines() {
        val machine = Machine(
            id = 1,
            name = "TestMachine",
            actions = listOf(ActionType.WEEDING),
            duration = 1,
            plants = listOf(FieldPlantType.WHEAT),
            homeFarmsteadTileId = 1,
            used = true,
            dayCounter = 5,
            brokenTicksLeft = 1
        )
        testFarm.machines.add(machine)

        farmHandler.startFarmPhase(currentTick = 1, yearTick = 2)

        assertEquals(0, machine.dayCounter)
        assertFalse(machine.used)
        assertEquals(0, machine.brokenTicksLeft)
    }
/*
    @Test
    fun testStartFarmPhaseResetsFieldFromFallowToEmpty() {
        // Use a real Plantable, not a mock
        val field = Plantable(
            id = 1,
            coordinates = Coordinate(2, 4),
            type = TileType.FIELD,
            ownerId = 1,
            state = PlantableState.FALLOW,
            possiblePlantTypes = listOf(FieldPlantType.WHEAT),
            moistureCapacity = 100
        )
        field.fallowForTicks = 0

        whenever(tileMap.getTileById(1)).thenReturn(field)

        val farmWithField = Farm(
            id = 1,
            name = "FarmWithField",
            farmsteads = listOf(),
            fields = listOf(1),
            plantations = emptyList(),
            machines = mutableListOf(),
            sowingPlans = emptyList()
        )
        val handler = FarmHandler(tileMap, mutableListOf(farmWithField))

        handler.startFarmPhase(currentTick = 1, yearTick = 2)

        assertEquals(PlantableState.EMPTY, field.state)
        assertNull(field.fallowForTicks)
    }

    @Test
    fun testSowingPlanTriggersSowingAction() {
        val field = mock(Plantable::class.java)
        whenever(field.id).thenReturn(1)
        whenever(field.state).thenReturn(PlantableState.EMPTY)
        whenever(field.possiblePlantTypes).thenReturn(listOf(FieldPlantType.WHEAT))

        whenever(tileMap.getTileById(1)).thenReturn(field)

        // A machine that can sow WHEAT
        val sowingMachine = Machine(
            id = 1,
            name = "Sower",
            actions = listOf(ActionType.SOWING),
            duration = 2,
            plants = listOf(FieldPlantType.WHEAT),
            homeFarmsteadTileId = 1)

        // A sowing plan for that field
        val sowingPlan = SowingPlan(
            id = 1,
            tick = 0,
            fieldPlantType = FieldPlantType.WHEAT,
            fields = listOf(1)
        )

        val farmWithPlan = Farm(
            id = 1,
            name = "FarmWithPlan",
            farmsteads = listOf(1),
            fields = listOf(1),
            plantations = emptyList(),
            machines = mutableListOf(sowingMachine),
            sowingPlans = listOf(sowingPlan)
        )

        val handler = FarmHandler(tileMap, mutableListOf(farmWithPlan))

        handler.startFarmPhase(currentTick = 0, yearTick = 19)

        // Assert: verify FarmHandler tried to update the field
        verify (field, atLeastOnce()).state = PlantableState.GROWING
    }

    @Test // shit test ignore for now
    fun testFilterAndOrderActivePlans() {
        // Prepare two sowing plans, only one is valid in October (yearTick=19)
        val wheatPlan = SowingPlan(
            id = 2,
            tick = 5,
            fieldPlantType = FieldPlantType.WHEAT,
            fields = listOf(1)
        )
        val oatPlan = SowingPlan(
            id = 1,
            tick = 5,
            fieldPlantType = FieldPlantType.OAT,
            fields = listOf(2)
        )

        // Mock farm
        val farm = mock(Farm::class.java)
        whenever(farm.id).thenReturn(1)
        whenever(farm.name).thenReturn("MockFarm")
        whenever(farm.farmsteads).thenReturn(listOf(1))
        whenever(farm.fields).thenReturn(listOf(1, 2))
        whenever(farm.plantations).thenReturn(emptyList())
        whenever(farm.machines).thenReturn(mutableListOf()) // no machines, just filtering
        whenever(farm.sowingPlans).thenReturn(listOf(wheatPlan, oatPlan))

        val handler = FarmHandler(tileMap, mutableListOf(farm))

        // Run farm phase at tick=5, yearTick=19 (October → WHEAT valid, OAT invalid)
        handler.startFarmPhase(currentTick = 5, yearTick = 19)

        // Verify: TileMap was only asked for the field of the wheat plan
        verify(tileMap, atLeastOnce()).getTileById(1) // WHEAT plan field
        verify(tileMap, atLeastOnce()).getTileById(2) // OAT plan field ignored
    } */
}
