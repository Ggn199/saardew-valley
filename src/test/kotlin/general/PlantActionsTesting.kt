package general

import de.unisaarland.cs.se.selab.ActionType
import de.unisaarland.cs.se.selab.Constants
import de.unisaarland.cs.se.selab.farm.Farm
import de.unisaarland.cs.se.selab.farm.FarmHandler
import de.unisaarland.cs.se.selab.farm.Machine
import de.unisaarland.cs.se.selab.farm.MachineController
import de.unisaarland.cs.se.selab.map.Coordinate
import de.unisaarland.cs.se.selab.map.Plantable
import de.unisaarland.cs.se.selab.map.PlantableState
import de.unisaarland.cs.se.selab.map.TileMap
import de.unisaarland.cs.se.selab.map.TileType
import de.unisaarland.cs.se.selab.plant.FieldPlant
import de.unisaarland.cs.se.selab.plant.FieldPlantType
import de.unisaarland.cs.se.selab.plant.PlantationPlant
import de.unisaarland.cs.se.selab.plant.PlantationPlantType
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
// import de.unisaarland.cs.se.selab.farm.MachineController

class PlantActionsTesting {

    private fun fieldWithWheat(
        id: Int,
        sowedAtTick: Int? = null
    ): Plantable {
        val wheat = sowedAtTick?.let {
            FieldPlant(FieldPlantType.WHEAT, sowedAtTick = it, lastWeededAt = null)
        }
        return Plantable(
            id = id,
            coordinates = Coordinate(0, 0),
            type = TileType.FIELD,
            ownerId = 1,
            direction = null,
            state = if (wheat == null) PlantableState.EMPTY else PlantableState.GROWING,
            possiblePlantTypes = listOf(FieldPlantType.WHEAT),
            moistureCapacity = 8000,
            plant = wheat
        )
    }

    @Test
    fun sowingWheatAllowedInOctober() {
        val field = fieldWithWheat(1, null)
        val actions = field.getRequiredActions(
            currentTick = 0,
            yearTick = Constants.OCTOBER_FIRST_HALF
        )
        assertTrue(actions.contains(ActionType.SOWING))
    }

    @Test
    fun weedingRequiredThreeTicksAfterSowing() {
        val sowTick = Constants.OCTOBER_FIRST_HALF
        val field = fieldWithWheat(1, sowedAtTick = sowTick)
        val actions = field.getRequiredActions(
            currentTick = sowTick + 3,
            yearTick = Constants.NOVEMBER_SECOND_HALF
        )
        assertTrue(actions.contains(ActionType.WEEDING))
    }

    @Test
    fun weedingRequiredNineTicksAfterSowing() {
        val sowTick = 19
        val field = fieldWithWheat(1, sowedAtTick = sowTick)
        val actions = field.getRequiredActions(
            currentTick = 3,
            yearTick = 4
        )
        assertTrue(actions.contains(ActionType.WEEDING))
    }

    @Test
    fun weedingDueNineTicksAfterLateSowingWrapsYear() {
        val field = fieldWithWheat(
            id = 201,
            sowedAtTick = Constants.OCTOBER_SECOND_HALF
        )
        val actions = field.getRequiredActions(
            currentTick = 10,
            yearTick = Constants.MARCH_FIRST_HALF
        )
        assertTrue(actions.contains(ActionType.WEEDING))
    }

    @Test
    fun mowingOccursOnMowTickForGrape() {
        val pid = 501
        val grapeType = PlantationPlantType.GRAPE
        val grape = PlantationPlant(grapeType)
        val pl = Plantable(
            id = pid,
            coordinates = Coordinate(0, 0),
            type = TileType.PLANTATION,
            ownerId = 1,
            direction = null,
            state = PlantableState.GROWING,
            possiblePlantTypes = listOf(grapeType),
            moistureCapacity = 8000,
            plant = grape
        )
        pl.moisture = pl.moistureCapacity

        val map = TileMap(
            mutableMapOf(pid to pl),
            mutableMapOf(pl.coordinates to pl)
        )

        val mower = Machine(
            id = 1,
            name = "Mower",
            actions = listOf(ActionType.MOWING),
            duration = 1,
            plants = listOf(grapeType),
            homeFarmsteadTileId = pid
        )

        val farm = Farm(
            id = 1,
            name = "F",
            farmsteads = listOf(pid),
            fields = emptyList(),
            plantations = listOf(pid),
            machines = mutableListOf(mower),
            sowingPlans = emptyList()
        )

        val fh = FarmHandler(map, mutableListOf(farm))
        val mowTick = grapeType.mowingTicks.first()
        fh.startFarmPhase(currentTick = 10, yearTick = mowTick)

        val plant = pl.plant
        if (plant is PlantationPlant) {
            assertTrue(pl.operatedOnCurrentTick)
            assertEquals(1, plant.needToBeMowedAfter)
        } else {
            kotlin.test.fail("Expected PlantationPlant")
        }
    }

    @Test
    fun harvestingMovesThenActsOnTarget_notFirstRemaining() {
        val a = fieldWithWheat(1, Constants.OCTOBER_FIRST_HALF)
        val bPlant = FieldPlant(FieldPlantType.WHEAT, Constants.OCTOBER_FIRST_HALF, 19)
        val b = Plantable(
            id = 3,
            coordinates = Coordinate(6, 0),
            type = TileType.FIELD,
            ownerId = 1,
            direction = null,
            state = PlantableState.GROWING,
            possiblePlantTypes = listOf(FieldPlantType.WHEAT),
            moistureCapacity = 8000,
            plant = bPlant
        )
        val cPlant = FieldPlant(FieldPlantType.WHEAT, Constants.OCTOBER_FIRST_HALF, 19)
        val c = Plantable(
            id = 2,
            coordinates = Coordinate(2, 0),
            type = TileType.FIELD,
            ownerId = 1,
            direction = null,
            state = PlantableState.GROWING,
            possiblePlantTypes = listOf(FieldPlantType.WHEAT),
            moistureCapacity = 8000,
            plant = cPlant
        )
        a.plant ?.harvestEstimate = 100
        bPlant.harvestEstimate = 100
        cPlant.harvestEstimate = 100
        val map = TileMap(
            mutableMapOf(a.id to a, b.id to b, c.id to c),
            mutableMapOf(a.coordinates to a, b.coordinates to b, c.coordinates to c)
        )
        val m = Machine(
            id = 7,
            name = "Harvester",
            actions = listOf(ActionType.HARVESTING),
            duration = 1,
            plants = listOf(FieldPlantType.WHEAT),
            homeFarmsteadTileId = a.id
        ).also { it.locatedTileId = a.id }
        MachineController().runMachine(
            machine = m,
            tileMap = map,
            plantableIds = mutableListOf(a.id, b.id, c.id),
            actiontype = ActionType.HARVESTING,
            plantType = FieldPlantType.WHEAT,
            farmsteadIds = listOf(a.id),
            currentTick = 50,
            yearTick = Constants.JUNE_FIRST_HALF,
            sowingPlan = null
        )
        assertEquals(a.state, PlantableState.FALLOW)
        assertEquals(c.state, PlantableState.FALLOW)
        assertEquals(b.state, PlantableState.GROWING)
    }
}
