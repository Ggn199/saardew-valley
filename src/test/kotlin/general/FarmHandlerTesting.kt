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
import de.unisaarland.cs.se.selab.plant.FieldPlantType
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertDoesNotThrow
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.io.ByteArrayOutputStream
import java.io.PrintStream

class FarmHandlerTesting {

    private lateinit var tileMap: TileMap
    private lateinit var farmHandler: FarmHandler
    private lateinit var testFarm: Farm

    private val outputStream = ByteArrayOutputStream()
    private val printStream = PrintStream(outputStream)

    @BeforeEach
    fun setUp() {
        val idToTile = mutableMapOf<Int, Tile>()
        val coordinateToTile = mutableMapOf<Coordinate, Tile>()

        val fieldTile = Plantable(
            id = 1,
            coordinates = Coordinate(2, 4),
            type = TileType.FIELD,
            ownerId = 1,
            state = PlantableState.EMPTY,
            possiblePlantTypes = listOf(FieldPlantType.WHEAT),
            moistureCapacity = 100
        )

        idToTile[1] = fieldTile
        coordinateToTile[Coordinate(2, 4)] = fieldTile
        tileMap = TileMap(idToTile, coordinateToTile)

        testFarm = Farm(
            id = 1,
            name = "Test Farm",
            farmsteads = listOf(1),
            fields = listOf(1),
            plantations = emptyList(),
            machines = mutableListOf(),
            sowingPlans = emptyList()
        )

        farmHandler = FarmHandler(tileMap, mutableListOf(testFarm))

        // redirect logger to in-memory output
        System.setOut(printStream)
        Logger.configure(LogLevel.DEBUG, "stdout")
    }

    @AfterEach
    fun tearDown() {
        outputStream.reset()
    }

    @Test
    fun testFarmHandlerInitialization() {
        assertEquals(1, farmHandler.farms.size)
        assertEquals("Test Farm", farmHandler.farms[0].name)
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
            fields = listOf(1),
            plantations = emptyList(),
            machines = mutableListOf(),
            sowingPlans = emptyList()
        )

        farmHandler.farms.add(secondFarm)

        assertEquals(2, farmHandler.farms.size)
        assertEquals("Second Farm", farmHandler.farms[1].name)
    }

    @Test
    fun testEmptyFarmLogsStartAndFinish() {
        farmHandler.startFarmPhase(currentTick = 0, yearTick = 1)
        val logOutput = outputStream.toString()
        assertTrue(logOutput.contains("[IMPORTANT] Farm: Farm 1 starts its actions."))
        assertTrue(logOutput.contains("[IMPORTANT] Farm: Farm 1 finished its actions."))
    }

// machine availability tests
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

        // By default, machine is not used and not broken
        assertTrue(machine.isAvailable())

        // Mark it as used
        machine.used = true
        assertFalse(machine.isAvailable())

        // Reset used, but break it
        machine.used = false
        machine.brokenTicksLeft = 2
        assertFalse(machine.isAvailable())

        // Repair it
        machine.brokenTicksLeft = 0
        assertTrue(machine.isAvailable())
    }

    // resetting machines
    @Test
    fun testStartFarmPhaseResetsMachines() {
        // Arrange: add a machine that was previously used and broken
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

        // Act
        farmHandler.startFarmPhase(currentTick = 1, yearTick = 2)

        // Assert: machine should be reset (unless stuck)
        assertEquals(0, machine.dayCounter)
        assertFalse(machine.used)
        assertEquals(0, machine.brokenTicksLeft)
    }

    // resetting fallow fields
    @Test
    fun testStartFarmPhaseResetsFieldFromFallowToEmpty() {
        // Arrange: mark field (id=1 from setUp) as fallow with counter = 0
        val field = tileMap.getTileById(1) as Plantable
        field.state = PlantableState.FALLOW
        field.fallowForTicks = 0

        // Act
        farmHandler.startFarmPhase(currentTick = 1, yearTick = 2)

        // Assert: field should be reset to EMPTY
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
        val field = tileMap.getTileById(1) as Plantable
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

        farmHandler.farms.add(farmWithPlan)

        // Act
        farmHandler.startFarmPhase(currentTick = 0, yearTick = 19)

        // Assert
        val updatedField = tileMap.getTileById(1) as Plantable
        assertEquals(PlantableState.GROWING, updatedField.state)
        assertEquals(FieldPlantType.WHEAT, updatedField.plant?.plantType)
    }
}
