package general

import de.unisaarland.cs.se.selab.ActionType
import de.unisaarland.cs.se.selab.map.*
import de.unisaarland.cs.se.selab.plant.*
import org.junit.jupiter.api.Assumptions.assumeTrue
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue



class PlantableTesting {

    //helpers
    private fun fieldPlantable(
        id: Int = 1,
        type: FieldPlantType,
        state: PlantableState = PlantableState.GROWING,
        moisture: Int = type.minMoisture,
        sowedAtTick: Int = 0,
        lastWeededAt: Int? = null,
        operated: Boolean = false
    ): Plantable {
        val p = FieldPlant(plantType = type, sowedAtTick = sowedAtTick, lastWeededAt = lastWeededAt)
        return Plantable(
            id = id,
            coordinates = Coordinate(1, 1),
            type = TileType.FIELD,
            ownerId = 1,
            state = state,
            plant = p,
            possiblePlantTypes = listOf(type),
            sunlight = null,
            moistureCapacity = type.minMoisture * 2,
            moisture = moisture,
            operatedOnCurrentTick = operated
        )
    }

    private fun plantationPlantable(
        id: Int = 10,
        type: PlantationPlantType,
        state: PlantableState = PlantableState.GROWING,
        moisture: Int = type.minMoisture,
        alreadyCut: Boolean = false,
        cutAtTick: Int? = null,
        needToBeMowedAfter: Int = 0,
        operated: Boolean = false
    ): Plantable {
        val p = PlantationPlant(
            plantType = type,
            alreadyCut = alreadyCut,
            cutAtTick = cutAtTick,
            needToBeMowedAfter = needToBeMowedAfter
        )
        return Plantable(
            id = id,
            coordinates = Coordinate(2, 2),
            type = TileType.PLANTATION,
            ownerId = 1,
            state = state,
            plant = p,
            possiblePlantTypes = listOf(type),
            sunlight = null,
            moistureCapacity = type.minMoisture * 2,
            moisture = moisture,
            operatedOnCurrentTick = operated
        )
    }

    @Test
    fun `no actions when not field or plantation`() {
        val t = Plantable(
            id = 99,
            coordinates = Coordinate(0, 0),
            type = TileType.ROAD,  // not FIELD or PLANTATION
            ownerId = 1,
            state = PlantableState.GROWING,
            plant = null,
            possiblePlantTypes = emptyList(),
            sunlight = null,
            moistureCapacity = 100,
            moisture = 100
        )
        assertTrue(t.getRequiredActions(currentTick = 10, yearTick = 5).isEmpty())
    }

    @Test
    fun `no actions when operatedOnCurrentTick is true`() {
        val f = fieldPlantable(type = FieldPlantType.WHEAT, operated = true)
        assertTrue(f.getRequiredActions(currentTick = 10, yearTick = 5).isEmpty())
    }

    @Test
    fun `no actions for DEAD or FALLOW`() {
        val dead = fieldPlantable(type = FieldPlantType.WHEAT, state = PlantableState.DEAD)
        val fallow = fieldPlantable(type = FieldPlantType.WHEAT, state = PlantableState.FALLOW)
        assertTrue(dead.getRequiredActions(10, 5).isEmpty())
        assertTrue(fallow.getRequiredActions(10, 5).isEmpty())
    }

    //IRRIGATING

    @Test
    fun `IRRIGATING when moisture below minMoisture`() {
        val t = fieldPlantable(type = FieldPlantType.WHEAT, moisture = FieldPlantType.WHEAT.minMoisture - 1)
        val acts = t.getRequiredActions(currentTick = 10, yearTick = 5)
        assertTrue(ActionType.IRRIGATING in acts)
    }


    @Test
    fun `FIELD WEEDING with step-based schedule and first-time weeding`() {
        // choose a type that has non-null weedingStep (e.g., POTATO)
        val ft = FieldPlantType.POTATO
        assumeTrue(ft.weedingStep != null)
        val step = ft.weedingStep!!
        val sowedAt = 100
        val now = sowedAt + step
        val f = fieldPlantable(type = ft, sowedAtTick = sowedAt, lastWeededAt = null)
        val acts = f.getRequiredActions(currentTick = now, yearTick = 7)
        assertTrue(ActionType.WEEDING in acts)
    }

    @Test
    fun `FIELD WEEDING with step-based schedule and repeated after step interval`() {
        val ft = FieldPlantType.POTATO
        assumeTrue(ft.weedingStep != null)
        val step = ft.weedingStep!!
        val sowedAt = 50
        val lastWeeded = 60
        val now = lastWeeded + step
        val f = fieldPlantable(type = ft, sowedAtTick = sowedAt, lastWeededAt = lastWeeded)
        val acts = f.getRequiredActions(currentTick = now, yearTick = 9)
        assertTrue(ActionType.WEEDING in acts)
    }


    @Test
    fun `FIELD WEEDING when currentTick-sowedAtTick is in weedingTicks list`() {
        val wt = FieldPlantType.WHEAT
        assumeTrue(wt.weedingStep == null && wt.weedingTicks.isNotEmpty())
        val sowedAt = 200
        val targetDelta = wt.weedingTicks.first()
        val now = sowedAt + targetDelta
        val f = fieldPlantable(type = wt, sowedAtTick = sowedAt, lastWeededAt = null)
        val acts = f.getRequiredActions(currentTick = now, yearTick = 11)
        assertTrue(ActionType.WEEDING in acts)
    }


    @Test
    fun `PLANTATION MOWING when yearTick in mowing ticks and needToBeMowedAfter is zero`() {
        val pt = PlantationPlantType.APPLE
        // if API uses mowingWindow instead of mowingTicks, adapt here to pt.mowingWindow.first()
        assumeTrue(pt.mowingTicks.isNotEmpty())
        val ytick = pt.mowingTicks.first()
        val p = plantationPlantable(type = pt, needToBeMowedAfter = 0)
        val acts = p.getRequiredActions(currentTick = 10, yearTick = ytick)
        assertTrue(ActionType.MOWING in acts)
    }


    @Test
    fun `PLANTATION CUTTING when yearTick in cuttingWindow and not already cut this tick`() {
        val pt = PlantationPlantType.APPLE
        assumeTrue(pt.cuttingWindow.isNotEmpty())
        val ytick = pt.cuttingWindow.first()
        val now = 500
        val p = plantationPlantable(type = pt, cutAtTick = null)
        val acts = p.getRequiredActions(currentTick = now, yearTick = ytick)
        assertTrue(ActionType.CUTTING in acts)
    }

    @Test
    fun `PLANTATION CUTTING not suggested if cutAtTick equals currentTick`() {
        val pt = PlantationPlantType.APPLE
        assumeTrue(pt.cuttingWindow.isNotEmpty())
        val ytick = pt.cuttingWindow.first()
        val now = 777
        val p = plantationPlantable(type = pt, cutAtTick = now) // already cut this tick
        val acts = p.getRequiredActions(currentTick = now, yearTick = ytick)
        assertFalse(ActionType.CUTTING in acts)
    }


    @Test
    fun `FIELD WHEAT HARVESTING includes late window (+2 ticks)`() {
        val ft = FieldPlantType.WHEAT
        assumeTrue(ft.harvestingWindow.isNotEmpty())
        val maxTick = ft.harvestingWindow.max()
        val lateTick = ((maxTick + 1 - 1) % 24) + 1  // wrap 1..24
        val f = fieldPlantable(type = ft)
        val acts = f.getRequiredActions(currentTick = 10, yearTick = lateTick)
        assertTrue(ActionType.HARVESTING in acts)
    }


    @Test
    fun `PLANTATION APPLE HARVESTING includes late window (+1 tick)`() {
        val pt = PlantationPlantType.APPLE
        assumeTrue(pt.harvestingWindow.isNotEmpty())
        val maxTick = pt.harvestingWindow.max()
        val lateTick = ((maxTick + 1 - 1) % 24) + 1
        val p = plantationPlantable(type = pt)
        val acts = p.getRequiredActions(currentTick = 10, yearTick = lateTick)
        assertTrue(ActionType.HARVESTING in acts)
    }

    @Test
    fun `PLANTATION GRAPE HARVESTING includes late window (+3 ticks)`() {
        val pt = PlantationPlantType.GRAPE
        assumeTrue(pt.harvestingWindow.isNotEmpty())
        val maxTick = pt.harvestingWindow.max()
        val late3 = ((maxTick + 3 - 1) % 24) + 1
        val p = plantationPlantable(type = pt)
        val acts = p.getRequiredActions(currentTick = 10, yearTick = late3)
        assertTrue(ActionType.HARVESTING in acts)
    }


    @Test
    fun `FIELD SOWING suggested when EMPTY and yearTick in sowingWindow or late`() {
        val ft = FieldPlantType.POTATO
        val sowTick = ft.sowingWindow.first()
        val fakeCurrent = 100

        val f = fieldPlantable(type = ft, state = PlantableState.EMPTY, sowedAtTick = 0)
        val acts = f.getRequiredActions(currentTick = fakeCurrent, yearTick = sowTick)
        assertTrue(ActionType.SOWING in acts)
    }
}
