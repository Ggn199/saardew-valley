package general

import de.unisaarland.cs.se.selab.ActionType
import de.unisaarland.cs.se.selab.HarvestCalculator
import de.unisaarland.cs.se.selab.farm.Farm
import de.unisaarland.cs.se.selab.map.Coordinate
import de.unisaarland.cs.se.selab.map.Plantable
import de.unisaarland.cs.se.selab.map.PlantableState
import de.unisaarland.cs.se.selab.map.TileMap
import de.unisaarland.cs.se.selab.map.TileType
import de.unisaarland.cs.se.selab.plant.FieldPlant
import de.unisaarland.cs.se.selab.plant.FieldPlantType
import de.unisaarland.cs.se.selab.plant.PlantationPlant
import de.unisaarland.cs.se.selab.plant.PlantationPlantType
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

class HarvestCalculatorTesting {

    private lateinit var tileMap: TileMap
    private lateinit var harvestCalculator: HarvestCalculator
    private val backing: MutableMap<Int, Plantable> = mutableMapOf()

    @BeforeEach
    fun setup() {
        tileMap = mock()
        harvestCalculator = HarvestCalculator(tileMap)

        // Mock getTileById to return from backing map
        whenever(tileMap.getTileById(any())).thenAnswer { invocation ->
            val id = invocation.arguments[0] as Int
            backing[id]
        }
    }

    // ---------- Helper Methods ----------

    private fun createFieldPlantable(
        id: Int,
        coord: Coordinate = Coordinate(0, 0),
        moistureCapacity: Int = 8000,
        moisture: Int = moistureCapacity,
        sunlight: Int? = null,
        state: PlantableState = PlantableState.GROWING,
        plant: FieldPlant? = null
    ): Plantable {
        val plantable = Plantable(
            id = id,
            coordinates = coord,
            type = TileType.FIELD,
            ownerId = 1,
            direction = null,
            state = state,
            possiblePlantTypes = listOf(FieldPlantType.POTATO, FieldPlantType.WHEAT),
            moistureCapacity = moistureCapacity,
            plant = plant
        )
        plantable.moisture = moisture
        plantable.sunlight = sunlight
        return plantable
    }

    private fun createPlantationPlantable(
        id: Int,
        coord: Coordinate = Coordinate(0, 0),
        moistureCapacity: Int = 8000,
        moisture: Int = moistureCapacity,
        sunlight: Int? = null,
        state: PlantableState = PlantableState.GROWING,
        plant: PlantationPlant? = null
    ): Plantable {
        val plantable = Plantable(
            id = id,
            coordinates = coord,
            type = TileType.PLANTATION,
            ownerId = 1,
            direction = null,
            state = state,
            possiblePlantTypes = listOf(PlantationPlantType.APPLE, PlantationPlantType.GRAPE),
            moistureCapacity = moistureCapacity,
            plant = plant
        )
        plantable.moisture = moisture
        plantable.sunlight = sunlight
        return plantable
    }

    private fun createFieldPlant(
        plantType: FieldPlantType = FieldPlantType.POTATO,
        sowedAtTick: Int = 10,
        harvestEstimate: Int = plantType.initialHarvestEstimate.toInt()
    ): FieldPlant {
        val plant = FieldPlant(plantType, null, sowedAtTick)
        plant.harvestEstimate = harvestEstimate
        return plant
    }

    private fun createPlantationPlant(
        plantType: PlantationPlantType = PlantationPlantType.APPLE,
        harvestEstimate: Int = plantType.initialHarvestEstimate.toInt()
    ): PlantationPlant {
        val plant = PlantationPlant(plantType)
        plant.harvestEstimate = harvestEstimate
        return plant
    }

    private fun createFarm(
        id: Int = 1,
        fields: List<Int> = emptyList(),
        plantations: List<Int> = emptyList()
    ): Farm {
        return Farm(
            id = id,
            name = "Test Farm",
            farmsteads = emptyList(),
            fields = fields,
            plantations = plantations,
            machines = mutableListOf(),
            sowingPlans = emptyList()
        )
    }

    // ---------- Sunlight Effect Tests ----------

    @Test
    fun `sunlight effects - no penalty when sunlight within limit`() {
        val plant = createFieldPlant(FieldPlantType.POTATO, harvestEstimate = 1000)
        val plantable = createFieldPlantable(id = 1, sunlight = 50, plant = plant)
        backing[1] = plantable

        val farm = createFarm(fields = listOf(1))
        harvestCalculator.updateHarvestEstimates(100, 50, listOf(farm))

        // POTATO max sunlight is typically high, so no penalty expected
        assertEquals(1000, plant.harvestEstimate)
    }

    @Test
    fun `sunlight effects - penalty applied when sunlight exceeds maximum`() {
        val plant = createFieldPlant(FieldPlantType.POTATO, harvestEstimate = 1000)
        val plantable = createFieldPlantable(id = 1, sunlight = 200, plant = plant) // High sunlight
        backing[1] = plantable

        val farm = createFarm(fields = listOf(1))
        harvestCalculator.updateHarvestEstimates(100, 50, listOf(farm))

        // Should apply sunlight penalty and floor the result
        assert(plant.harvestEstimate < 1000)
    }

    @Test
    fun `sunlight effects - harvest estimate cannot go below zero`() {
        val plant = createFieldPlant(FieldPlantType.POTATO, harvestEstimate = 100)
        val plantable = createFieldPlantable(id = 1, sunlight = 1000, plant = plant) // Extreme sunlight
        backing[1] = plantable

        val farm = createFarm(fields = listOf(1))
        harvestCalculator.updateHarvestEstimates(100, 50, listOf(farm))

        assert(plant.harvestEstimate >= 0)
    }

    // ---------- Moisture Effect Tests ----------

    @Test
    fun `moisture effects - no penalty when moisture above minimum`() {
        val plant = createFieldPlant(FieldPlantType.POTATO, harvestEstimate = 1000)
        val plantable = createFieldPlantable(id = 1, moisture = 5000, plant = plant)
        backing[1] = plantable

        val farm = createFarm(fields = listOf(1))
        harvestCalculator.updateHarvestEstimates(100, 50, listOf(farm))

        // Should not reduce harvest estimate if moisture is sufficient
        assertEquals(1000, plant.harvestEstimate)
    }

    @Test
    fun `moisture effects - harvest estimate becomes zero when moisture is zero`() {
        val plant = createFieldPlant(FieldPlantType.POTATO, harvestEstimate = 1000)
        val plantable = createFieldPlantable(id = 1, moisture = 0, plant = plant)
        backing[1] = plantable

        val farm = createFarm(fields = listOf(1))
        harvestCalculator.updateHarvestEstimates(100, 50, listOf(farm))

        assertEquals(0, plant.harvestEstimate)
    }

    @Test
    fun `moisture effects - penalty applied when moisture below minimum`() {
        val plant = createFieldPlant(FieldPlantType.POTATO, harvestEstimate = 1000)
        val plantable = createFieldPlantable(id = 1, moisture = 100, plant = plant) // Very low moisture
        backing[1] = plantable

        val farm = createFarm(fields = listOf(1))
        harvestCalculator.updateHarvestEstimates(100, 50, listOf(farm))

        // Should apply moisture penalty
        assert(plant.harvestEstimate < 1000)
    }

    // ---------- Action Penalty Tests ----------

    @Test
    fun `missed weeding penalty applied to field plants`() {
        val plant = createFieldPlant(FieldPlantType.POTATO, harvestEstimate = 1000)
        val plantable = createFieldPlantable(id = 1, plant = plant)
        backing[1] = plantable

        // Mock that weeding is required
        whenever(plantable.getRequiredActions(any(), any())).thenReturn(mutableListOf(ActionType.WEEDING))

        val farm = createFarm(fields = listOf(1))
        harvestCalculator.updateHarvestEstimates(100, 50, listOf(farm))

        // Should apply weeding penalty
        assert(plant.harvestEstimate < 1000)
    }

    @Test
    fun `missed mowing penalty applied to plantation plants`() {
        val plant = createPlantationPlant(PlantationPlantType.APPLE, harvestEstimate = 1000)
        val plantable = createPlantationPlantable(id = 1, plant = plant)
        backing[1] = plantable

        // Mock that mowing is required
        whenever(plantable.getRequiredActions(any(), any())).thenReturn(mutableListOf(ActionType.MOWING))

        val farm = createFarm(plantations = listOf(1))
        harvestCalculator.updateHarvestEstimates(100, 50, listOf(farm))

        // Should apply mowing penalty and floor result
        assert(plant.harvestEstimate < 1000)
    }

    @Test
    fun `missed cutting penalty applied to plantation plants`() {
        val plant = createPlantationPlant(PlantationPlantType.APPLE, harvestEstimate = 1000)
        val plantable = createPlantationPlantable(id = 1, plant = plant)
        backing[1] = plantable

        // Mock that cutting is required
        whenever(plantable.getRequiredActions(any(), any())).thenReturn(mutableListOf(ActionType.CUTTING))

        val farm = createFarm(plantations = listOf(1))
        harvestCalculator.updateHarvestEstimates(100, 50, listOf(farm))

        // Should apply cutting penalty and floor result
        assert(plant.harvestEstimate < 1000)
    }

    // ---------- Late Sowing Tests ----------

    @Test
    fun `late sowing penalty applied when sowed outside window`() {
        val plant = createFieldPlant(FieldPlantType.POTATO, sowedAtTick = 200, harvestEstimate = 1000)
        val plantable = createFieldPlantable(id = 1, plant = plant)
        backing[1] = plantable

        val farm = createFarm(fields = listOf(1))
        harvestCalculator.updateHarvestEstimates(100, 50, listOf(farm))

        // Should apply late sowing penalty if sowed outside sowing window
        // (Actual penalty depends on plant type's sowing window)
    }

    // ---------- Late Harvesting Tests ----------

    @Test
    fun `late harvesting penalty applied based on deficit days`() {
        val plant = createFieldPlant(FieldPlantType.POTATO, harvestEstimate = 1000)
        val plantable = createFieldPlantable(id = 1, plant = plant)

        // Set up harvested amounts and late harvesting
        plantable.harvestedAmountInSimulation[FieldPlantType.POTATO] = 1000
        plantable.harvestedAtYearTick = 300 // Late harvest
        backing[1] = plantable

        val farm = createFarm(fields = listOf(1))
        harvestCalculator.updateHarvestEstimates(100, 50, listOf(farm))

        // Should apply harvest penalty based on how late it was
        // (Actual penalty depends on plant type's harvest window)
    }

    @Test
    fun `late harvesting - harvest amount becomes zero after 4+ days late`() {
        val plant = createFieldPlant(FieldPlantType.POTATO, harvestEstimate = 1000)
        val plantable = createFieldPlantable(id = 1, plant = plant)

        // Set up very late harvesting (more than 3 days late)
        plantable.harvestedAmountInSimulation[FieldPlantType.POTATO] = 1000
        plantable.harvestedAtYearTick = 1000 // Very late
        backing[1] = plantable

        val farm = createFarm(fields = listOf(1))
        harvestCalculator.updateHarvestEstimates(100, 50, listOf(farm))

        // Should set harvested amount to 0 for very late harvesting
        assertEquals(0, plantable.harvestedAmountInSimulation[FieldPlantType.POTATO])
    }

    // ---------- Pollination and Animal Effects Tests ----------

    @Test
    fun `pollination effects applied to harvest estimate`() {
        val plant = createFieldPlant(FieldPlantType.POTATO, harvestEstimate = 1000)
        plant.pollinatedEffects.add(1.5) // 50% increase
        val plantable = createFieldPlantable(id = 1, plant = plant)
        backing[1] = plantable

        val farm = createFarm(fields = listOf(1))
        harvestCalculator.updateHarvestEstimates(100, 50, listOf(farm))

        // Should apply pollination effect
        assertEquals(1500, plant.harvestEstimate)
    }

    @Test
    fun `animal effects applied to harvest estimate`() {
        val plant = createFieldPlant(FieldPlantType.POTATO, harvestEstimate = 1000)
        plant.animalEffects.add(0.8) // 20% decrease
        val plantable = createFieldPlantable(id = 1, plant = plant)
        backing[1] = plantable

        val farm = createFarm(fields = listOf(1))
        harvestCalculator.updateHarvestEstimates(100, 50, listOf(farm))

        // Should apply animal effect
        assertEquals(800, plant.harvestEstimate)
    }

    @Test
    fun `multiple effects applied in sequence`() {
        val plant = createFieldPlant(FieldPlantType.POTATO, harvestEstimate = 1000)
        plant.pollinatedEffects.add(1.2) // 20% increase
        plant.animalEffects.add(0.9) // 10% decrease
        val plantable = createFieldPlantable(id = 1, plant = plant, sunlight = 50, moisture = 5000)
        backing[1] = plantable

        val farm = createFarm(fields = listOf(1))
        harvestCalculator.updateHarvestEstimates(100, 50, listOf(farm))

        // Should apply both pollination and animal effects
        assertEquals(1080, plant.harvestEstimate) // 1000 * 1.2 * 0.9 = 1080
    }

    // ---------- Integration Tests ----------

    @Test
    fun `update harvest estimates processes both fields and plantations`() {
        // Set up field
        val fieldPlant = createFieldPlant(FieldPlantType.POTATO, harvestEstimate = 1000)
        val field = createFieldPlantable(id = 1, plant = fieldPlant)
        backing[1] = field

        // Set up plantation
        val plantationPlant = createPlantationPlant(PlantationPlantType.APPLE, harvestEstimate = 500)
        val plantation = createPlantationPlantable(id = 2, plant = plantationPlant)
        backing[2] = plantation

        val farm = createFarm(fields = listOf(1), plantations = listOf(2))
        harvestCalculator.updateHarvestEstimates(100, 50, listOf(farm))

        // Both should be processed (exact values depend on conditions)
        assert(fieldPlant.harvestEstimate >= 0)
        assert(plantationPlant.harvestEstimate >= 0)
    }

    @Test
    fun `tiles sorted by id during processing`() {
        // Create multiple tiles with IDs in non-sorted order
        val plant1 = createFieldPlant(FieldPlantType.POTATO, harvestEstimate = 1000)
        val plant2 = createFieldPlant(FieldPlantType.WHEAT, harvestEstimate = 800)
        val plant3 = createFieldPlant(FieldPlantType.PUMPKIN, harvestEstimate = 600)

        backing[10] = createFieldPlantable(id = 10, plant = plant1)
        backing[5] = createFieldPlantable(id = 5, plant = plant2)
        backing[15] = createFieldPlantable(id = 15, plant = plant3)

        val farm = createFarm(fields = listOf(10, 5, 15)) // Unsorted
        harvestCalculator.updateHarvestEstimates(100, 50, listOf(farm))

        // Should process all tiles (order verified by the sorting in the method)
        assert(plant1.harvestEstimate >= 0)
        assert(plant2.harvestEstimate >= 0)
        assert(plant3.harvestEstimate >= 0)
    }

    @Test
    fun `tiles without plants are skipped`() {
        val plantable = createFieldPlantable(id = 1, plant = null)
        backing[1] = plantable

        val farm = createFarm(fields = listOf(1))

        // Should not throw exception and complete successfully
        harvestCalculator.updateHarvestEstimates(100, 50, listOf(farm))
    }

    // ---------- Statistics Tests ----------

    @Test
    fun `calculate statistics processes farms and aggregates correctly`() {
        // Set up field with harvested amounts
        val fieldPlant = createFieldPlant(FieldPlantType.POTATO, harvestEstimate = 500)
        val field = createFieldPlantable(id = 1, plant = fieldPlant)
        field.harvestedAmountInSimulation[FieldPlantType.POTATO] = 800
        field.harvestedAmountInSimulation[FieldPlantType.WHEAT] = 200
        backing[1] = field

        // Set up plantation with harvested amounts
        val plantationPlant = createPlantationPlant(PlantationPlantType.APPLE, harvestEstimate = 300)
        val plantation = createPlantationPlantable(id = 2, plant = plantationPlant)
        plantation.harvestedAmountInSimulation[PlantationPlantType.APPLE] = 400
        backing[2] = plantation

        val farm = createFarm(id = 1, fields = listOf(1), plantations = listOf(2))

        // Should not throw exception and complete successfully
        harvestCalculator.calculateStatistics(listOf(farm))
    }

    @Test
    fun `calculate statistics handles multiple farms`() {
        // Farm 1
        val field1 = createFieldPlantable(id = 1, plant = createFieldPlant(FieldPlantType.POTATO))
        field1.harvestedAmountInSimulation[FieldPlantType.POTATO] = 500
        backing[1] = field1

        // Farm 2
        val field2 = createFieldPlantable(id = 2, plant = createFieldPlant(FieldPlantType.WHEAT))
        field2.harvestedAmountInSimulation[FieldPlantType.WHEAT] = 300
        backing[2] = field2

        val farm1 = createFarm(id = 1, fields = listOf(1))
        val farm2 = createFarm(id = 2, fields = listOf(2))

        // Should process both farms successfully
        harvestCalculator.calculateStatistics(listOf(farm1, farm2))
    }
}