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
import de.unisaarland.cs.se.selab.map.Tile
import de.unisaarland.cs.se.selab.map.TileMap
import de.unisaarland.cs.se.selab.map.TileType
import de.unisaarland.cs.se.selab.plant.FieldPlant
import de.unisaarland.cs.se.selab.plant.FieldPlantType
import de.unisaarland.cs.se.selab.plant.PlantationPlant
import de.unisaarland.cs.se.selab.plant.PlantationPlantType
import org.junit.jupiter.api.Test
import kotlin.collections.get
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
            actionType = ActionType.HARVESTING,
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

 /*   @Test
    fun cuttingAppliesToAllSupportedPlantations() {
        val apple = PlantationPlant(PlantationPlantType.APPLE)
        val grape = PlantationPlant(PlantationPlantType.GRAPE)
        val ap = Plantable(
            1, Coordinate(0, 0), TileType.PLANTATION, 1,
            null, PlantableState.GROWING, listOf(PlantationPlantType.APPLE), 8000, apple
        )
        val gp = Plantable(
            2, Coordinate(6, 0), TileType.PLANTATION, 1,
            null, PlantableState.GROWING, listOf(PlantationPlantType.GRAPE), 8000, grape
        )
        val ap2 = Plantable(
            3, Coordinate(2, 0), TileType.PLANTATION, 1,
            null, PlantableState.GROWING, listOf(PlantationPlantType.APPLE), 8000, apple
        )
        val village = Tile(4, Coordinate(4, 0), type = TileType.VILLAGE, shed = false, ownerId = null, direction = null)
        val map = TileMap(
            mutableMapOf(ap.id to ap, gp.id to gp, ap2.id to ap2, village.id to village),
            mutableMapOf(
                ap.coordinates to ap,
                gp.coordinates to gp,
                ap2.coordinates to ap2,
                village.coordinates to village
            )
        )
        val cutter = Machine(
            id = 5,
            name = "Cutter",
            actions = listOf(ActionType.CUTTING),
            duration = 1,
            plants = listOf(PlantationPlantType.APPLE, PlantationPlantType.GRAPE),
            homeFarmsteadTileId = ap.id
        ).also { it.locatedTileId = ap.id }
        FarmHandler(
            map,
            mutableListOf(
                Farm(
                    1,
                    "F",
                    listOf(ap.id),
                    emptyList(),
                    listOf(ap.id, gp.id, ap2.id),
                    mutableListOf(cutter),
                    emptyList()
                )
            )
        ).startFarmPhase(0, PlantationPlantType.APPLE.cuttingWindow.first())
        assertTrue(((ap.plant ?: error("null assertion message")) as PlantationPlant.alreadyCut)
        assertTrue((gp.plant as PlantationPlant).alreadyCut)
        assertTrue((ap2.plant as PlantationPlant).alreadyCut)
    }
*/
    @Test
    fun irrigationPrefersFieldsThenPlantationsInSecondPass() {
        val wheat = FieldPlant(FieldPlantType.WHEAT, 0, 0)
        val field = Plantable(
            id = 1,
            coordinates = Coordinate(0, 0),
            type = TileType.FIELD,
            ownerId = 1,
            direction = null,
            state = PlantableState.GROWING,
            possiblePlantTypes = listOf(FieldPlantType.WHEAT),
            moistureCapacity = 8000,
            plant = wheat
        ).apply { moisture = 0 }

        val grape = PlantationPlant(PlantationPlantType.GRAPE)
        val plantation = Plantable(
            id = 2,
            coordinates = Coordinate(2, 0),
            type = TileType.PLANTATION,
            ownerId = 1,
            direction = null,
            state = PlantableState.GROWING,
            possiblePlantTypes = listOf(PlantationPlantType.GRAPE),
            moistureCapacity = 8000,
            plant = grape
        ).apply { moisture = 0 }

        val shed = Tile(
            id = 10,
            coordinates = Coordinate(4, 0),
            type = TileType.FARMSTEAD,
            ownerId = 1,
            shed = true
        )
        val map = TileMap(
            mutableMapOf(field.id to field, plantation.id to plantation, shed.id to shed),
            mutableMapOf(field.coordinates to field, plantation.coordinates to plantation, shed.coordinates to shed)
        )
        val irrigator = Machine(
            id = 3,
            name = "Irrigator",
            actions = listOf(ActionType.IRRIGATING),
            duration = 1,
            plants = listOf(FieldPlantType.WHEAT, PlantationPlantType.GRAPE),
            homeFarmsteadTileId = shed.id
        ).also { it.locatedTileId = shed.id }

        val farm = Farm(
            id = 1,
            name = "Farm",
            farmsteads = listOf(shed.id),
            fields = listOf(field.id),
            plantations = listOf(plantation.id),
            machines = mutableListOf(irrigator),
            sowingPlans = emptyList()
        )

        val fh = FarmHandler(map, mutableListOf(farm))
        fh.startFarmPhase(currentTick = 1, yearTick = 1)

        assertEquals(field.moisture, field.moistureCapacity)
        assertEquals(plantation.moisture, plantation.moistureCapacity)
    }

 /*   @Test
    fun multipleMachinesIrrigateFieldsFirstThenPlantations() {
        val wheat1 = FieldPlant(FieldPlantType.WHEAT, 0, 19)
        val wheat2 = FieldPlant(FieldPlantType.WHEAT, 0, 19)
        val field1 = Plantable(
            1, Coordinate(0, 0), TileType.FIELD, 1, null,
            PlantableState.GROWING, listOf(FieldPlantType.WHEAT), 8000, wheat1
        ).apply { moisture = 0 }
        val field2 = Plantable(
            2, Coordinate(6, 0), TileType.FIELD, 1, null,
            PlantableState.GROWING, listOf(FieldPlantType.WHEAT), 8000, wheat2
        ).apply { moisture = 0 }

        val grape = PlantationPlant(PlantationPlantType.GRAPE)
        val apple = PlantationPlant(PlantationPlantType.APPLE)
        val pl1 = Plantable(
            3, Coordinate(4, 0), TileType.PLANTATION, 1, null,
            PlantableState.GROWING, listOf(PlantationPlantType.GRAPE), 8000, grape
        ).apply { moisture = 0 }
        val pl2 = Plantable(
            4, Coordinate(2, 0), TileType.PLANTATION, 1, null,
            PlantableState.GROWING, listOf(PlantationPlantType.APPLE), 8000, apple
        ).apply { moisture = 0 }

        val shed = Tile(10, Coordinate(8, 0), TileType.FARMSTEAD, 1, null, true)
        val map = TileMap(
            mutableMapOf(
                field1.id to field1,
                field2.id to field2,
                pl1.id to pl1,
                pl2.id to pl2,
                shed.id to shed
            ),
            mutableMapOf(
                field1.coordinates to field1,
                field2.coordinates to field2,
                pl1.coordinates to pl1,
                pl2.coordinates to pl2,
                shed.coordinates to shed
            )
        )

        val fieldOnly = Machine(
            1,
            "FieldIrrigator",
            listOf(ActionType.IRRIGATING),
            3,
            plants = listOf(FieldPlantType.WHEAT),
            homeFarmsteadTileId = shed.id
        ).also { it.locatedTileId = shed.id }

        val both = Machine(
            4,
            "BothIrrigator",
            listOf(ActionType.IRRIGATING),
            4,
            plants = listOf(FieldPlantType.WHEAT, PlantationPlantType.GRAPE, PlantationPlantType.APPLE),
            homeFarmsteadTileId = shed.id
        ).also { it.locatedTileId = shed.id }

        val farm = Farm(
            1,
            "ComplexFarm",
            listOf(shed.id),
            fields = listOf(field1.id, field2.id),
            plantations = listOf(pl1.id, pl2.id),
            machines = mutableListOf(fieldOnly, both),
            sowingPlans = emptyList()
        )

        val fh = FarmHandler(map, mutableListOf(farm))
        fh.startFarmPhase(currentTick = 2, yearTick = 2)

        // After first and second passes, all should be irrigated
        assertEquals(field1.moisture, field1.moistureCapacity)
        assertEquals(field2.moisture, field2.moistureCapacity)
        assertEquals(pl1.moisture, pl1.moistureCapacity)
        assertEquals(pl2.moisture, pl2.moistureCapacity)

        // Ensure no double-operation
        assertTrue(field1.operatedOnCurrentTick)
        assertTrue(field2.operatedOnCurrentTick)
        assertTrue(pl1.operatedOnCurrentTick)
        assertTrue(pl2.operatedOnCurrentTick)
    }

    @Test
    fun fieldGetsWeededWhenDue() {
        val sowTick = 19
        val wheat = FieldPlant(FieldPlantType.WHEAT, null, 19)
        val field = Plantable(
            id = 1,
            coordinates = Coordinate(0, 0),
            type = TileType.FIELD,
            ownerId = 1,
            direction = null,
            state = PlantableState.GROWING,
            possiblePlantTypes = listOf(FieldPlantType.WHEAT),
            moistureCapacity = 8000,
            plant = wheat
        )
        val wheat1 = FieldPlant(FieldPlantType.WHEAT, 19, 19)
        val wheat2 = FieldPlant(FieldPlantType.WHEAT, 19, 19)
        val field1 = Plantable(
            2, Coordinate(2, 0), TileType.FIELD, 1, null,
            PlantableState.GROWING, listOf(FieldPlantType.WHEAT), 8000, wheat1
        ).apply { moisture = 0 }
        val field2 = Plantable(
            3, Coordinate(4, 0), TileType.FIELD, 1, null,
            PlantableState.GROWING, listOf(FieldPlantType.WHEAT), 8000, wheat2
        ).apply { moisture = 0 }

        val shed = Tile(
            id = 10,
            coordinates = Coordinate(2, 2),
            type = TileType.FARMSTEAD,
            ownerId = 1,
            shed = true
        )

        val map = TileMap(
            mutableMapOf(field.id to field, shed.id to shed, field1.id to field1, field2.id to field2),
            mutableMapOf(
                field.coordinates to field,
                shed.coordinates to shed,
                field1.coordinates to field1,
                field2.coordinates to field2
            )
        )

        val weeder = Machine(
            id = 5,
            name = "Weeder",
            actions = listOf(ActionType.WEEDING),
            duration = 6,
            plants = listOf(FieldPlantType.WHEAT),
            homeFarmsteadTileId = shed.id
        ).also { it.locatedTileId = shed.id }

        val weeder2 = Machine(
            id = 6,
            name = "Weeder2",
            actions = listOf(ActionType.WEEDING),
            duration = 5,
            plants = listOf(FieldPlantType.WHEAT),
            homeFarmsteadTileId = shed.id
        ).also { it.locatedTileId = shed.id }

        val farm = Farm(
            id = 1,
            name = "WeedFarm",
            farmsteads = listOf(shed.id),
            fields = listOf(field.id, 2, 3),
            plantations = emptyList(),
            machines = mutableListOf(weeder, weeder2),
            sowingPlans = emptyList()
        )

        val fh = FarmHandler(map, mutableListOf(farm))
        val currentTick = 8
        val yearTick = 22 // November second half
        fh.startFarmPhase(currentTick, yearTick)

        val plant = field.plant as? FieldPlant
        assertTrue(field.operatedOnCurrentTick)
        assertEquals(currentTick, plant?.lastWeededAt)
    }*/
}
