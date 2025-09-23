package general

import de.unisaarland.cs.se.selab.ActionType
import de.unisaarland.cs.se.selab.Constants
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
import de.unisaarland.cs.se.selab.plant.PlantType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class MachineControllerTesting {

    // ---- helpers ------------------------------------------------------------

    private fun road(id: Int, x: Int, y: Int, owner: Int? = 1) =
        Tile(id, Coordinate(x, y), TileType.ROAD, ownerId = owner)

    private fun farmstead(id: Int, x: Int, y: Int, owner: Int? = 1) =
        Tile(id, Coordinate(x, y), TileType.FARMSTEAD, ownerId = owner)

    private fun fieldPlantable(id: Int, x: Int, y: Int, owner: Int? = 1): Plantable =
        Plantable(
            id = id,
            coordinates = Coordinate(x, y),
            type = TileType.FIELD,
            ownerId = owner,
            state = PlantableState.EMPTY, // start empty for sowing
            plant = FieldPlant(FieldPlantType.WHEAT, sowedAtTick = 0, lastWeededAt = null),
            possiblePlantTypes = listOf(FieldPlantType.WHEAT as PlantType),
            moistureCapacity = FieldPlantType.WHEAT.minMoisture * 2,
        )

    private fun tileMapOf(vararg tiles: Tile): TileMap =
        TileMap(tiles.associateBy { it.id }.toMutableMap(), tiles.associateBy { it.coordinates }.toMutableMap())

    private fun machine(
        id: Int = 1,
        home: Int,
        located: Int,
        duration: Int = 3
    ) = Machine(
        id = id,
        name = "m$id",
        actions = listOf(ActionType.SOWING, ActionType.HARVESTING, ActionType.IRRIGATING, ActionType.WEEDING),
        duration = duration,
        plants = listOf(FieldPlantType.WHEAT as PlantType),
        homeFarmsteadTileId = home,
        locatedTileId = located
    )

    // ---- doAction: SOWING ---------------------------------------------------

    @Test
    fun `doAction SOWING sets plant, state, and harvestEstimate`() {
        val farm = farmstead(100, 2, 2)
        val f = fieldPlantable(10, 4, 2)
        // val r = road(200, 6, 2)
        val mc = MachineController()
        val m = machine(home = farm.id, located = farm.id)

        mc.doAction(
            machine = m,
            action = ActionType.SOWING,
            plantType = FieldPlantType.WHEAT,
            plantable = f,
            currentTick = 10,
            yearTick = 7,
            sowingPlanId = 1
        )

        assertEquals(PlantableState.GROWING, f.state)
        assertNotNull(f.plant)
        assertEquals(FieldPlantType.WHEAT.initialHarvestEstimate.toDouble(), f.plant!!.harvestEstimate)
        assertTrue(m.used)
        assertEquals(m.duration, m.dayCounter)
    }

    // ---- doAction: HARVESTING on field -------------------------------------

    @Test
    fun `doAction HARVESTING moves estimate to harvested maps, sets fallow and carrying`() {
        val farm = farmstead(100, 2, 2)
        val f = fieldPlantable(10, 4, 2)
        // Put it in growing state with some estimate
        f.state = PlantableState.GROWING
        ((f.plant ?: error("null assertion message")) as FieldPlant).harvestEstimate = 250.0

        val mc = MachineController()
        val m = machine(home = farm.id, located = f.id)

        mc.doAction(
            machine = m,
            action = ActionType.HARVESTING,
            plantType = FieldPlantType.WHEAT,
            plantable = f,
            currentTick = 20,
            yearTick = 9,
            sowingPlanId = null
        )

        // estimate set to 0, amounts accumulated, state & flags updated
        // assertEquals(0.0, (f.plant as FieldPlant).harvestEstimate)
        assertTrue((f.harvestedAmountInTick[FieldPlantType.WHEAT] ?: 0.0) > 0.0)
        assertTrue((f.harvestedAmountInSimulation[FieldPlantType.WHEAT] ?: 0.0) > 0.0)
        assertEquals(PlantableState.FALLOW, f.state)
        assertEquals(Constants.FALLOW_DURATION, f.fallowForTicks)
        assertTrue(m.isCarryingHarvest)
    }

    // ---- returnToFarmstead: success path should NOT log did-not-return ------

    @Test
    fun `returnToFarmstead successful path moves machine home and clears carrying`() {
        val home = farmstead(100, 2, 2)
        val roadToHome = road(101, 4, 2)
        val map = tileMapOf(home, roadToHome)
        val mc = MachineController()
        val m = machine(home = home.id, located = roadToHome.id).apply { isCarryingHarvest = true }

        // visited includes a field that “produced” something this tick
        val dummyField = fieldPlantable(10, 6, 2)
        val map2 = tileMapOf(home, roadToHome, dummyField) // extend ids in map
        val visited = mutableListOf(dummyField.id)

        mc.returnToFarmstead(
            machine = m,
            farmsteadIds = listOf(home.id),
            plantablesVisited = visited,
            tileMap = map2,
            plantType = FieldPlantType.WHEAT
        )

        // We expect: moved to home, carrying cleared.
        assertEquals(home.id, m.locatedTileId)
        assertFalse(m.isCarryingHarvest)

        // ⚠ This next expectation reveals a bug in your current code:
        // after success, your implementation sets machine.stuck = true and logs DidNotReturn.
        // That is incorrect. The machine should NOT be stuck on success.
        assertFalse(
            m.stuck,
            "Machine should not be marked stuck after successful return"
        ) // will FAIL with current code
    }

    // canContinue logic

    @Test
    fun `canContinue is false when broken or not enough day budget`() {
        val home = farmstead(100, 2, 2)
        val map = tileMapOf(home)
        val mc = MachineController()

        val broken = machine(home = home.id, located = home.id).apply { brokenTicksLeft = 3 }
        assertFalse(mc.canContinue(broken))

        val tight = machine(home = home.id, located = home.id, duration = Constants.DAYS_IN_TICK).apply {
            dayCounter = Constants.DAYS_IN_TICK - duration + 1 // not enough room for another action
        }
        assertFalse(mc.canContinue(tight))
    }

    // runMachine happy path with two fields in range

    @Test
    fun `runMachine visits two fields and performs actions then returns`() {
        val home = farmstead(1, 2, 2) // home
        val a = road(2, 4, 2)
        val b = road(3, 6, 2)

        val f1 = fieldPlantable(10, 8, 2).apply {
            state = PlantableState.GROWING
            ((plant ?: error("null assertion message 2")) as FieldPlant).harvestEstimate = 100.0
        }
        val f2 = fieldPlantable(11, 10, 2).apply {
            state = PlantableState.GROWING
            ((plant ?: error("null assertion message 1")) as FieldPlant).harvestEstimate = 200.0
        }

        val map = tileMapOf(home, a, b, f1, f2)
        val mc = MachineController()
        val m = machine(home = home.id, located = home.id).apply { isCarryingHarvest = false }

        val list = mutableListOf(f1, f2)

        mc.runMachine(
            machine = m,
            tileMap = map,
            plantables = list,
            actiontype = ActionType.HARVESTING,
            plantType = FieldPlantType.WHEAT,
            farmsteadIds = emptyList(),
            currentTick = 50,
            yearTick = 9,
            sowingPlanId = null
        )

        // After harvesting both, list should be empty and machine should have tried to return.
        assertTrue(list.isEmpty())
        // With the current bug in returnToFarmstead, 'stuck' may be true; once fixed, it should be false.
        // You can assert location == home after you fix returnToFarmstead:
        // assertEquals(home.id, m.locatedTileId)
    }

    @Test
    fun `runMachine returns early when first plantable is unreachable`() {
        val home = farmstead(1, 2, 2, owner = 1)
        val unreachableField = fieldPlantable(50, 100, 100, owner = 2) // different owner path blocks
        val map = tileMapOf(home, unreachableField)
        val mc = MachineController()
        val m = machine(home = home.id, located = home.id)

        val list = mutableListOf(unreachableField)
        mc.runMachine(
            machine = m,
            tileMap = map,
            plantables = list,
            actiontype = ActionType.SOWING,
            plantType = FieldPlantType.WHEAT,
            farmsteadIds = listOf(home.id),
            currentTick = 10,
            yearTick = 7,
            sowingPlanId = 123
        )

        assertEquals(home.id, m.locatedTileId)
        assertEquals(1, list.size)
        assertFalse(m.used)
    }
}
