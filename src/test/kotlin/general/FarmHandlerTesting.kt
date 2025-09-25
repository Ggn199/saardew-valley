package general

import de.unisaarland.cs.se.selab.ActionType
import de.unisaarland.cs.se.selab.LogLevel
import de.unisaarland.cs.se.selab.Logger
import de.unisaarland.cs.se.selab.farm.Farm
import de.unisaarland.cs.se.selab.farm.FarmHandler
import de.unisaarland.cs.se.selab.farm.Machine
import de.unisaarland.cs.se.selab.farm.SowingPlan
import de.unisaarland.cs.se.selab.map.Coordinate
import de.unisaarland.cs.se.selab.map.Plantable
import de.unisaarland.cs.se.selab.map.PlantableState
import de.unisaarland.cs.se.selab.map.Tile
import de.unisaarland.cs.se.selab.map.TileMap
import de.unisaarland.cs.se.selab.map.TileType
import de.unisaarland.cs.se.selab.plant.FieldPlant
import de.unisaarland.cs.se.selab.plant.FieldPlantType
import org.junit.jupiter.api.Assertions.assertDoesNotThrow
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.Mockito.mock
import org.mockito.kotlin.whenever
import kotlin.test.assertNotNull

// import org.mockito.kotlin.atLeastOnce
// import org.mockito.kotlin.verify

class FarmHandlerTesting {

    private lateinit var tileMap: TileMap
    private lateinit var farmHandler: FarmHandler
    private lateinit var testFarm: Farm

    @BeforeEach
    fun setUp() {
        tileMap = mock(TileMap::class.java)
        whenever(tileMap.getTileById(1)).thenReturn(
            Plantable(
                id = 1,
                coordinates = Coordinate(2, 2),
                type = TileType.FIELD,
                ownerId = 1,
                state = PlantableState.EMPTY,
                possiblePlantTypes = listOf(FieldPlantType.WHEAT),
                moistureCapacity = 100
            )
        )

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
            farmsteads = emptyList(),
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
    fun testSowingPlanExecutesAndSowsWheat() {
        // Arrange: clear previous farms
        farmHandler.farms.clear()

        // Create a farmstead tile with a shed at (2,2)
        val farmsteadTile = Tile(
            id = 10,
            coordinates = Coordinate(1, 3),
            type = TileType.FARMSTEAD,
            ownerId = 1,
            shed = true
        )
        tileMap.idToTile[10] = farmsteadTile
        tileMap.coordinateToTile[Coordinate(1, 3)] = farmsteadTile

        // Field tile (id=1) already exists from setUp()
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
        field.state = PlantableState.EMPTY

        // Create sowing machine
        val sowingMachine = Machine(
            id = 1,
            name = "Sower",
            actions = listOf(ActionType.SOWING),
            duration = 2,
            plants = listOf(FieldPlantType.WHEAT),
            homeFarmsteadTileId = 10
        )

        // Create sowing plan
        val sowingPlan = SowingPlan(
            id = 1,
            tick = 0,
            fieldPlantType = FieldPlantType.WHEAT,
            fields = listOf(1)
        )

        // New farm with a plan
        val farmWithPlan = Farm(
            id = 1,
            name = "Test Farm",
            farmsteads = listOf(10),
            fields = listOf(1),
            plantations = emptyList(),
            machines = mutableListOf(sowingMachine),
            sowingPlans = listOf(sowingPlan)
        )
        whenever(tileMap.canReach(10, 1, false)).thenReturn(true)
        farmHandler.farms.add(farmWithPlan)

        // Act
        farmHandler.startFarmPhase(currentTick = 0, yearTick = 19)

        // Assert
        val updatedField = (tileMap.getTileById(1) ?: error("null assertion message")) as Plantable
        assertEquals(PlantableState.GROWING, updatedField.state)
        assertEquals(FieldPlantType.WHEAT, updatedField.plant?.plantType)
    }

    @Test
    fun testSowingPlanTriggersSowingAction() {
        val field = Plantable(
            id = 1,
            coordinates = Coordinate(2, 2),
            type = TileType.FIELD,
            ownerId = 1,
            state = PlantableState.EMPTY,
            possiblePlantTypes = listOf(FieldPlantType.WHEAT),
            moistureCapacity = 100
        )

        val tileMap = TileMap(
            idToTile = mutableMapOf(1 to field),
            coordinateToTile = mutableMapOf(field.coordinates to field)
        )

        val sowingMachine = Machine(
            id = 1,
            name = "Sower",
            actions = listOf(ActionType.SOWING),
            duration = 2,
            plants = listOf(FieldPlantType.WHEAT),
            homeFarmsteadTileId = 1
        )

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

        assertEquals(PlantableState.GROWING, field.state)
    }

    @Test
    fun testOnlyMatchingSowingPlanIsExecuted() {
        val wheatField = Plantable(
            id = 1,
            coordinates = Coordinate(2, 2),
            type = TileType.FIELD,
            ownerId = 1,
            state = PlantableState.EMPTY,
            possiblePlantTypes = listOf(FieldPlantType.WHEAT),
            moistureCapacity = 100
        )
        val oatField = Plantable(
            id = 2,
            coordinates = Coordinate(4, 2),
            type = TileType.FIELD,
            ownerId = 1,
            state = PlantableState.EMPTY,
            possiblePlantTypes = listOf(FieldPlantType.OAT),
            moistureCapacity = 100
        )

        val tileMap = TileMap(
            idToTile = mutableMapOf(1 to wheatField, 2 to oatField),
            coordinateToTile = mutableMapOf(
                wheatField.coordinates to wheatField,
                oatField.coordinates to oatField
            )
        )

        val machine = Machine(
            id = 1,
            name = "Sower",
            actions = listOf(ActionType.SOWING),
            duration = 1,
            plants = listOf(FieldPlantType.WHEAT, FieldPlantType.OAT),
            homeFarmsteadTileId = 1
        )

        val wheatPlan = SowingPlan(1, tick = 5, fieldPlantType = FieldPlantType.WHEAT, fields = listOf(1))
        val oatPlan = SowingPlan(2, tick = 6, fieldPlantType = FieldPlantType.OAT, fields = listOf(2))

        val farm = Farm(
            1,
            "Farm",
            listOf(1),
            listOf(1, 2),
            emptyList(),
            mutableListOf(machine),
            listOf(wheatPlan, oatPlan)
        )

        FarmHandler(tileMap, mutableListOf(farm)).startFarmPhase(currentTick = 5, yearTick = 19)

        assertEquals(PlantableState.GROWING, wheatField.state)
        assertEquals(PlantableState.EMPTY, oatField.state)
    }

    @Test
    fun testHarvestResetsFieldToFallow() {
        val field = Plantable(
            id = 1,
            coordinates = Coordinate(2, 2),
            type = TileType.FIELD,
            ownerId = 1,
            state = PlantableState.GROWING,
            possiblePlantTypes = listOf(FieldPlantType.WHEAT),
            moistureCapacity = 100
        )
        field.plant = FieldPlant(FieldPlantType.WHEAT, 0, 10).apply {
            harvestEstimate = 50
        }

        val tileMap = TileMap(
            idToTile = mutableMapOf(1 to field),
            coordinateToTile = mutableMapOf(field.coordinates to field)
        )

        val harvester = Machine(
            id = 1,
            name = "Harvester",
            actions = listOf(ActionType.HARVESTING),
            duration = 1,
            plants = listOf(FieldPlantType.WHEAT),
            homeFarmsteadTileId = 1
        )

        val farm = Farm(
            id = 1,
            name = "FarmWithHarvest",
            farmsteads = listOf(1),
            fields = listOf(1),
            plantations = emptyList(),
            machines = mutableListOf(harvester),
            sowingPlans = emptyList()
        )

        FarmHandler(tileMap, mutableListOf(farm))
            .startFarmPhase(currentTick = 10, yearTick = 19)

        assertEquals(PlantableState.FALLOW, field.state)
        assertNotNull(field.fallowForTicks)
    }

    @Test
    fun testMultipleWheatFieldsHarvestedInOneTick() {
        val wheatField1 = Plantable(
            id = 1,
            coordinates = Coordinate(2, 2),
            type = TileType.FIELD,
            ownerId = 1,
            state = PlantableState.GROWING,
            possiblePlantTypes = listOf(FieldPlantType.WHEAT),
            moistureCapacity = 100
        )
        wheatField1.plant = FieldPlant(FieldPlantType.WHEAT, 0, 10).apply { harvestEstimate = 40 }

        val wheatField2 = Plantable(
            id = 2,
            coordinates = Coordinate(4, 2),
            type = TileType.FIELD,
            ownerId = 1,
            state = PlantableState.GROWING,
            possiblePlantTypes = listOf(FieldPlantType.WHEAT),
            moistureCapacity = 100
        )
        wheatField2.plant = FieldPlant(FieldPlantType.WHEAT, 0, 10).apply { harvestEstimate = 30 }

        val tileMap = TileMap(
            idToTile = mutableMapOf(1 to wheatField1, 2 to wheatField2),
            coordinateToTile = mutableMapOf(
                wheatField1.coordinates to wheatField1,
                wheatField2.coordinates to wheatField2
            )
        )

        val harvester = Machine(
            id = 1,
            name = "Harvester",
            actions = listOf(ActionType.HARVESTING),
            duration = 1,
            plants = listOf(FieldPlantType.WHEAT),
            homeFarmsteadTileId = 1
        )

        val farm = Farm(
            id = 1,
            name = "HarvestFarm",
            farmsteads = listOf(1),
            fields = listOf(1, 2),
            plantations = emptyList(),
            machines = mutableListOf(harvester),
            sowingPlans = emptyList()
        )

        FarmHandler(tileMap, mutableListOf(farm)).startFarmPhase(currentTick = 10, yearTick = 19)

        assertEquals(PlantableState.FALLOW, wheatField1.state)
        assertEquals(PlantableState.FALLOW, wheatField2.state)
        assertNotNull(wheatField1.fallowForTicks)
        assertNotNull(wheatField2.fallowForTicks)
    }
}
