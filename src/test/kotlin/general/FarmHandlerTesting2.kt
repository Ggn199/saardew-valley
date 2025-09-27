package general

import de.unisaarland.cs.se.selab.ActionType
import de.unisaarland.cs.se.selab.farm.Farm
import de.unisaarland.cs.se.selab.farm.FarmHandler
import de.unisaarland.cs.se.selab.farm.Machine
import de.unisaarland.cs.se.selab.map.Coordinate
import de.unisaarland.cs.se.selab.map.Plantable
import de.unisaarland.cs.se.selab.map.PlantableState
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
            1,
            Coordinate(4, 2),
            PlantableState.GROWING,
            FieldPlant(FieldPlantType.WHEAT, 0, 19).apply { harvestEstimate = 40 }
        )
        val bridge = createFieldPlantable(2, Coordinate(6, 2), PlantableState.EMPTY)
        val wheat2 = createFieldPlantable(
            3,
            Coordinate(2, 2),
            PlantableState.GROWING,
            FieldPlant(FieldPlantType.WHEAT, 0, 19).apply { harvestEstimate = 30 }
        )

        val tileMap = TileMap(
            idToTile = mutableMapOf(1 to wheat1, 2 to bridge, 3 to wheat2),
            coordinateToTile = mutableMapOf(
                wheat1.coordinates to wheat1,
                bridge.coordinates to bridge,
                wheat2.coordinates to wheat2
            )
        )

        val harvester = Machine(
            id = 1,
            name = "Harvester",
            actions = listOf(ActionType.HARVESTING),
            duration = 2,
            plants = listOf(FieldPlantType.WHEAT),
            homeFarmsteadTileId = 1
        )
        val farm = Farm(
            id = 1,
            name = "HarvestFarm",
            farmsteads = listOf(1),
            fields = listOf(1, 2, 3),
            plantations = emptyList(),
            machines = mutableListOf(harvester),
            sowingPlans = emptyList()
        )

        // Act
        FarmHandler(tileMap, mutableListOf(farm))
            .startFarmPhase(currentTick = 10, yearTick = 11)

        // Assert
        assertEquals(PlantableState.FALLOW, wheat1.state)
        assertEquals(PlantableState.FALLOW, wheat2.state)
        assertNotNull(wheat1.fallowForTicks)
        assertNotNull(wheat2.fallowForTicks)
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
}
