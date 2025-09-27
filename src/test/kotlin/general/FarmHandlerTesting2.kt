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
            .startFarmPhase(currentTick = 10, yearTick = 19)

        // Assert
        assertEquals(PlantableState.FALLOW, wheat1.state)
        assertEquals(PlantableState.FALLOW, wheat2.state)
        assertNotNull(wheat1.fallowForTicks)
        assertNotNull(wheat2.fallowForTicks)
    }

    @Test
    fun testFilterPlantablesThatRequireReturnsOnlyRequiringOnes() {
        // Arrange: three mock plantables
        val p1 = mock(Plantable::class.java)
        val p2 = mock(Plantable::class.java)
        val p3 = mock(Plantable::class.java)

        // p1 and p3 require IRRIGATING, p2 requires nothing
        whenever(p1.getRequiredActions(10, 19)).thenReturn(mutableListOf(ActionType.IRRIGATING))
        whenever(p2.getRequiredActions(10, 19)).thenReturn(mutableListOf())
        whenever(p3.getRequiredActions(10, 19)).thenReturn(mutableListOf(ActionType.IRRIGATING))

        val plantables = mutableListOf(p1, p2, p3)

        // Access private method via reflection
        val method = FarmHandler::class.java.getDeclaredMethod(
            "filterPlantablesThatRequire",
            ActionType::class.java,
            MutableList::class.java,
            Int::class.javaPrimitiveType,
            Int::class.javaPrimitiveType
        )
        method.isAccessible = true

        // Act
        @Suppress("UNCHECKED_CAST")
        val result = method.invoke(farmHandler, ActionType.IRRIGATING, plantables, 10, 19) as MutableList<Plantable>

        // Assert: should only contain p1 and p3, no duplicates, p2 excluded
        assertEquals(2, result.size)
        assertEquals(listOf(p1, p3), result)
    }
}
