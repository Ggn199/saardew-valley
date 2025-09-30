package general

import de.unisaarland.cs.se.selab.ActionType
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
import org.junit.jupiter.api.BeforeEach
import org.mockito.Mockito.mock
import org.mockito.kotlin.whenever
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class FarmHandlerTesting2 {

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
    }
    private fun createFieldPlantable(
        id: Int,
        coord: Coordinate,
        state: PlantableState,
        plant: FieldPlant? = null
    ): Plantable {
        return Plantable(
            id = id,
            coordinates = coord,
            type = TileType.FIELD,
            ownerId = 1,
            direction = null,
            state = state,
            possiblePlantTypes = listOf(FieldPlantType.WHEAT),
            moistureCapacity = 100,
            plant = plant
        )
    }

    @Test
    fun testTwoWheatFieldsHarvestedWithBridge() {
        // Arrange
        val wheat1 = createFieldPlantable(
            2,
            Coordinate(6, 0),
            PlantableState.GROWING,
            FieldPlant(FieldPlantType.WHEAT, 0, 19).apply { harvestEstimate = 40 }
        )
        val village = Tile(3, Coordinate(4, 0), type = TileType.VILLAGE, shed = false, ownerId = null, direction = null)
        val wheat2 = createFieldPlantable(
            1,
            Coordinate(2, 0),
            PlantableState.GROWING,
            FieldPlant(FieldPlantType.WHEAT, 0, 19).apply { harvestEstimate = 30 }
        )
        val shed = Tile(id = 4, coordinates = Coordinate(2, 2), ownerId = 1, type = TileType.FARMSTEAD, shed = true)

        val tileMap = TileMap(
            idToTile = mutableMapOf(2 to wheat1, 3 to village, 1 to wheat2, 4 to shed),
            coordinateToTile = mutableMapOf(
                wheat1.coordinates to wheat1,
                village.coordinates to village,
                wheat2.coordinates to wheat2,
                shed.coordinates to shed
            )
        )

        val harvester = Machine(
            id = 1,
            name = "Harvester",
            actions = listOf(ActionType.HARVESTING),
            duration = 1,
            plants = listOf(FieldPlantType.WHEAT),
            homeFarmsteadTileId = 4,
            locatedTileId = 4,
            isCarryingHarvest = false
        )

        val farm = Farm(
            id = 1,
            name = "HarvestFarm",
            farmsteads = listOf(4),
            fields = listOf(2, 1),
            plantations = emptyList(),
            machines = mutableListOf(harvester),
            sowingPlans = emptyList()
        )

        // Act
        FarmHandler(tileMap, mutableListOf(farm))
            .startFarmPhase(currentTick = 10, yearTick = 11)

        // Assert
        assertEquals(PlantableState.GROWING, wheat1.state)
        assertEquals(PlantableState.FALLOW, wheat2.state)
        assertNull(wheat1.fallowForTicks)
        assertNotNull(wheat2.fallowForTicks)
        // assertEquals(4, harvester.locatedTileId)
    }

    @Test
    fun testWheatNotHarvestedAtTick21() {
        // Arrange: wheat field that is growing
        val wheatField = createFieldPlantable(
            id = 1,
            coord = Coordinate(2, 2),
            state = PlantableState.GROWING,
            plant = FieldPlant(FieldPlantType.WHEAT, 0, 19).apply { harvestEstimate = 50 }
        )

        val tileMap = TileMap(
            idToTile = mutableMapOf(1 to wheatField),
            coordinateToTile = mutableMapOf(wheatField.coordinates to wheatField)
        )

        // Machine that can harvest wheat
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
            name = "TestFarm",
            farmsteads = listOf(1),
            fields = listOf(1),
            plantations = emptyList(),
            machines = mutableListOf(harvester),
            sowingPlans = emptyList()
        )

        // Act: run farm phase at yearTick = 21 (not in wheat harvest window)
        FarmHandler(tileMap, mutableListOf(farm))
            .startFarmPhase(currentTick = 100, yearTick = 21)

        // Assert: wheat should not be harvested
        assertEquals(PlantableState.GROWING, wheatField.state, "Field should remain growing")
        assertNotNull(wheatField.plant, "Plant should still be present")
        assertEquals(50, wheatField.plant?.harvestEstimate, "Harvest estimate should remain unchanged")
    }

 /*   @Test
    fun testTwoMachinesHarvestThreeFields() {
        // Arrange: three wheat fields, all ready to harvest
        val f1 = createFieldPlantable(
            1,
            Coordinate(0, 0),
            PlantableState.GROWING,
            FieldPlant(FieldPlantType.WHEAT, 0, 19).apply { harvestEstimate = 10 }
        )
        val f2 = createFieldPlantable(
            2,
            Coordinate(2, 0),
            PlantableState.GROWING,
            FieldPlant(FieldPlantType.WHEAT, 0, 19).apply { harvestEstimate = 20 }
        )
        val f3 = createFieldPlantable(
            3,
            Coordinate(4, 0),
            PlantableState.GROWING,
            FieldPlant(FieldPlantType.WHEAT, 0, 19).apply { harvestEstimate = 30 }
        )
        val shed = Tile(
            id = 10,
            coordinates = Coordinate(6, 0),
            type = TileType.FARMSTEAD,
            ownerId = 1,
            shed = true
        )

        val map = TileMap(
            idToTile = mutableMapOf(f1.id to f1, f2.id to f2, f3.id to f3, shed.id to shed),
            coordinateToTile = mutableMapOf(
                f1.coordinates to f1,
                f2.coordinates to f2,
                f3.coordinates to f3,
                shed.coordinates to shed
            )
        )

        // Two harvesters, duration = 7 (so they can cover max 2 fields in one tick)
        val m1 = Machine(
            id = 1,
            name = "H1",
            actions = listOf(ActionType.HARVESTING),
            duration = 7,
            plants = listOf(FieldPlantType.WHEAT),
            homeFarmsteadTileId = shed.id,
            locatedTileId = shed.id
        )
        val m2 = Machine(
            id = 2,
            name = "H2",
            actions = listOf(ActionType.HARVESTING),
            duration = 7,
            plants = listOf(FieldPlantType.WHEAT),
            homeFarmsteadTileId = shed.id,
            locatedTileId = shed.id
        )

        val farm = Farm(
            id = 1,
            name = "Farm",
            farmsteads = listOf(shed.id),
            fields = listOf(f1.id, f2.id, f3.id),
            plantations = emptyList(),
            machines = mutableListOf(m1, m2),
            sowingPlans = emptyList()
        )

        // Act
        FarmHandler(map, mutableListOf(farm))
            .startFarmPhase(currentTick = 5, yearTick = FieldPlantType.WHEAT.harvestingWindow.first())

        // Assert: exactly 3 fields harvested, no duplicates
        assertEquals(PlantableState.FALLOW, f1.state)
        assertEquals(PlantableState.FALLOW, f2.state)
        assertEquals(PlantableState.FALLOW, f3.state)
    }*/
    @Test
    fun testMachineSowsWhenIdealConditions() {
        // Arrange: create a field ready for sowing
        val field = Plantable(
            id = 1,
            coordinates = Coordinate(0, 0),
            type = TileType.FIELD,
            ownerId = 1,
            state = PlantableState.EMPTY,
            possiblePlantTypes = listOf(FieldPlantType.WHEAT),
            moistureCapacity = 100
        )

        // Add a farmstead tile (machine's home)
        val farmstead = Tile(
            id = 2,
            coordinates = Coordinate(2, 0),
            type = TileType.FARMSTEAD,
            ownerId = 1,
            shed = true
        )

        val tileMap = TileMap(
            idToTile = mutableMapOf(1 to field, 2 to farmstead),
            coordinateToTile = mutableMapOf(
                field.coordinates to field,
                farmstead.coordinates to farmstead
            )
        )

        // Machine that can sow wheat
        val sowingMachine = Machine(
            id = 1,
            name = "Sower",
            actions = listOf(ActionType.SOWING),
            duration = 1,
            plants = listOf(FieldPlantType.WHEAT),
            homeFarmsteadTileId = 2
        )

        // Sowing plan for wheat on field 1
        val sowingPlan = SowingPlan(
            id = 1,
            tick = 0,
            fieldPlantType = FieldPlantType.WHEAT,
            fields = listOf(1)
        )

        // Farm with the machine and sowing plan
        val farm = Farm(
            id = 1,
            name = "Test Farm",
            farmsteads = listOf(2),
            fields = listOf(1),
            plantations = emptyList(),
            machines = mutableListOf(sowingMachine),
            sowingPlans = listOf(sowingPlan)
        )

        val handler = FarmHandler(tileMap, mutableListOf(farm))

        // Act
        handler.startFarmPhase(currentTick = 0, yearTick = 19) // 19 = October, valid for wheat sowing

        // Assert: field should be growing wheat now
        assertEquals(PlantableState.GROWING, field.state)
        assertEquals(FieldPlantType.WHEAT, (field.plant as? FieldPlant)?.plantType)
    }
}
