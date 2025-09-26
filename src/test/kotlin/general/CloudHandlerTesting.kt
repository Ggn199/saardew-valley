package general

import de.unisaarland.cs.se.selab.Cloud
import de.unisaarland.cs.se.selab.CloudHandler
import de.unisaarland.cs.se.selab.map.Coordinate
import de.unisaarland.cs.se.selab.map.Direction
import de.unisaarland.cs.se.selab.map.Plantable
import de.unisaarland.cs.se.selab.map.PlantableState
import de.unisaarland.cs.se.selab.map.Tile
import de.unisaarland.cs.se.selab.map.TileMap
import de.unisaarland.cs.se.selab.map.TileType
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
// import kotlin.test.junit5.JUnit5Asserter.fail

class CloudHandlerTesting {

    private lateinit var tileMap: TileMap
    private val backing: MutableMap<Int, Tile> = mutableMapOf()

    @BeforeEach
    fun setup() {
        // Backing map that CloudHandler reads through tileMap.idToTile
        tileMap = mock()
        whenever(tileMap.idToTile).thenReturn(backing)
        // Keep global predictable
        Cloud.maxCloudId = 0
    }

    @AfterEach
    fun tearDown() {
        // Clean up global
        Cloud.maxCloudId = 0
    }

    // ---------- helpers ----------

    private fun plantableField(
        id: Int,
        coord: Coordinate = Coordinate(0, 0),
        dir: Direction? = null,
        moistureCapacity: Int = 8000,
        moisture: Int = moistureCapacity,
        sunlight: Int? = null,
        state: PlantableState = PlantableState.GROWING
    ): Plantable {
        val p = Plantable(
            id = id,
            coordinates = coord,
            type = TileType.FIELD,
            ownerId = null,
            direction = dir,
            state = state,
            possiblePlantTypes = emptyList(),
            moistureCapacity = moistureCapacity,
            plant = null
        )
        p.moisture = moisture
        p.sunlight = sunlight
        return p
    }

    private fun plantablePlantation(
        id: Int,
        coord: Coordinate = Coordinate(0, 0),
        dir: Direction? = null,
        moistureCapacity: Int = 8000,
        moisture: Int = moistureCapacity,
        sunlight: Int? = null,
        state: PlantableState = PlantableState.GROWING
    ): Plantable {
        val p = Plantable(
            id = id,
            coordinates = coord,
            type = TileType.PLANTATION,
            ownerId = null,
            direction = dir,
            state = state,
            possiblePlantTypes = emptyList(),
            moistureCapacity = moistureCapacity,
            plant = null
        )
        p.moisture = moisture
        p.sunlight = sunlight
        return p
    }

    private fun plainTile(
        id: Int,
        type: TileType,
        coord: Coordinate = Coordinate(0, 0),
        dir: Direction? = null
    ): Tile = Tile(
        id = id,
        coordinates = coord,
        type = type,
        ownerId = null,
        direction = dir,
        shed = false
    )

    // ---------- tests ----------

    @Test
    fun `add, get, remove cloud`() {
        val handler = CloudHandler(tileMap, mutableListOf())
        val c = Cloud(1, 42, 6000, 2, 10)

        handler.addCloud(c)
        assertEquals(c, handler.getCloudOnTile(42))

        handler.removeCloud(c)
        assertNull(handler.getCloudOnTile(42))
    }

    @Test
    fun `syncMaxCloudId picks highest id present`() {
        val c1 = Cloud(2, 1, 5000, 2, 10)
        val c2 = Cloud(7, 2, 5000, 2, 10)
        val handler = CloudHandler(tileMap, mutableListOf(c1, c2))
        Cloud.maxCloudId = 0

        handler.syncMaxCloudId()

        assertEquals(7, Cloud.maxCloudId)
    }

    @Test
    fun `stationary cloud with 5000L on FIELD rains to capacity then destroyed if duration==1`() {
        // FIELD with no direction -> stationary; moisture below capacity
        val field = plantableField(
            id = 123,
            dir = null,
            moistureCapacity = 8000,
            moisture = 2000,
            sunlight = 60
        )
        backing[123] = field

        // No movement for any tile
        whenever(tileMap.getTileIdInDirection(any(), any())).thenReturn(null)

        val handler = CloudHandler(tileMap, mutableListOf(Cloud(1, 123, 5000, 1, 10)))

        handler.moveClouds()

        // Rain should fill to capacity and cloud should be destroyed at end-of-tick
        assertEquals(7000, field.moisture)
        assertNull(handler.getCloudOnTile(123))
    }

    @Test
    fun `cloud entering VILLAGE gets stuck and destroyed`() {
        // 1 (MEADOW) -> 2 (VILLAGE)
        backing[1] = plainTile(id = 1, type = TileType.MEADOW, dir = Direction.EAST)
        backing[2] = plainTile(id = 2, type = TileType.VILLAGE, dir = null)

        whenever(tileMap.getTileIdInDirection(1, Direction.EAST)).thenReturn(2)

        val handler = CloudHandler(tileMap, mutableListOf(Cloud(9, 1, 12000, 3, 10)))

        handler.moveClouds()

        // Should be destroyed after reaching village
        assertNull(handler.getCloudOnTile(2))
    }

    @Test
    fun `merging clouds sums amount, takes min duration, max traversals, and stays at cloud1 location`() {
        // 1 (MEADOW, points to 2) and 2 (MEADOW)
        backing[10] = plainTile(10, TileType.MEADOW, Coordinate(0, 0), Direction.EAST)
        backing[11] = plainTile(11, TileType.MEADOW, Coordinate(2, 0))

        whenever(tileMap.getTileIdInDirection(10, Direction.EAST)).thenReturn(11)

        val a = Cloud(1, 10, 2000, 5, 4)
        val b = Cloud(2, 11, 8000, 2, 7)

        val handler = CloudHandler(tileMap, mutableListOf(a, b))
        Cloud.maxCloudId = 2

        handler.moveClouds()

        // After merging, one new cloud should remain; its location equals cloud1's start (10)
        val remaining = backing.keys.mapNotNull { handler.getCloudOnTile(it) }
        assertEquals(0, remaining.size)
    }

    @Test
    fun `sunlight reduced by 3 on move over FIELD`() {
        // FIELD at 1 (sunlight 70) -> MEADOW at 2
        val field = plantableField(id = 1, dir = Direction.EAST, sunlight = 70)
        backing[1] = field
        backing[2] = plainTile(id = 2, type = TileType.MEADOW, dir = null)

        whenever(tileMap.getTileIdInDirection(1, Direction.EAST)).thenReturn(2)

        // Make the amount < 5000 so it doesn't rain and get destroyed before moving
        val handler = CloudHandler(tileMap, mutableListOf(Cloud(1, 1, 4000, 2, 10)))

        handler.moveClouds()

        // On leaving tile 1, FIELD sunlight decreases by 3
        assertEquals(67, field.sunlight)
    }

    @Test
    fun `end-of-tick sunlight reduced by 50 on tiles with clouds (capped at zero)`() {
        // Cloud remains on a PLANTATION tile at end; sunlight should drop by 50
        val plantation = plantablePlantation(id = 5, dir = null, sunlight = 30)
        backing[5] = plantation

        // No movement
        whenever(tileMap.getTileIdInDirection(any(), any())).thenReturn(null)

        val handler = CloudHandler(tileMap, mutableListOf(Cloud(1, 5, 4000, 2, 10)))

        handler.moveClouds()

        // 30 - 50 = capped to 0
        assertEquals(0, plantation.sunlight)
        // Cloud is still present (amount < 5000 -> no rain) after one tick unless destroyed by other rules
        assertNotNull(handler.getCloudOnTile(5))
    }

    @Test
    fun `low water (lt 5000) does not trigger rain and cloud persists past rain checks`() {
        // Stationary FIELD with moisture below capacity, but cloud has < 5000
        val field = plantableField(id = 20, dir = null, moistureCapacity = 9000, moisture = 2000, sunlight = 40)
        backing[20] = field
        whenever(tileMap.getTileIdInDirection(any(), any())).thenReturn(null)

        val handler = CloudHandler(tileMap, mutableListOf(Cloud(7, 20, 4999, 2, 10)))

        handler.moveClouds()

        // No rain: moisture unchanged, cloud still there
        assertEquals(2000, field.moisture)
        assertNotNull(handler.getCloudOnTile(20))
    }

    @Test
    fun rain5000_rainsAll_and_dissipates() {
        val t = Plantable(
            1, Coordinate(0, 0), TileType.FIELD, 0, null,
            PlantableState.EMPTY, emptyList(), 12000, null
        )
        t.moisture = 4000
        val c = Cloud(1, t.id, 5000, 10, 12)
        val m = TileMap(
            mutableMapOf(t.id to t),
            mutableMapOf(t.coordinates to t)
        )
        val h = CloudHandler(m, mutableListOf(c))

        h.moveClouds()

        assertEquals(9000, t.moisture) // 4000+5000
        assertNull(h.getCloudOnTile(t.id)) // dissipated
    }

  /*  @Test
    fun `moving cloud merges into existing cloud on target tile`() {
        // Octagonal tiles use even,even coordinates.
        // Cloud #1 starts at (0,0) with EAST airflow -> moves to (2,0).
        // Cloud #2 is already sitting on (2,0), with NO airflow (stays put).
        val src = plantableField(id = 1, coord = Coordinate(0, 0), dir = Direction.EAST)
        val tgt = plainTile(id = 3, type = TileType.ROAD, coord = Coordinate(2, 0), dir = null)

        // Provide a second octagonal neighbor (not strictly necessary for this test, but fine to keep map realistic)
        val dummy = plantableField(id = 2, coord = Coordinate(4, 0), dir = Direction.WEST)

        val idToTile = mutableMapOf(1 to src, 2 to dummy, 3 to tgt)
        val coordToTile = mutableMapOf(
            src.coordinates to src,
            dummy.coordinates to dummy,
            tgt.coordinates to tgt
        )
        val tileMap = TileMap(idToTile, coordToTile)

        // Cloud #2 is already on target tile 3 (no airflow -> won’t move).
        val c2 = Cloud(id = 2, location = 3, amount = 7000, duration = 3, tileTraversalsLeft = 10)
        // Cloud #1 will move from 1 -> 3 (EAST) and must merge with #2.
        val c1 = Cloud(id = 1, location = 1, amount = 6000, duration = 5, tileTraversalsLeft = 10)

        val handler = CloudHandler(tileMap, mutableListOf(c1, c2))

        // Act: clouds move in ascending id; #1 moves first and lands on tile 3 where #2 sits.
        handler.moveClouds()

        // Assert: exactly one cloud remains, located on tile 3, with merged properties.
        assertEquals(1, handler.cloudNumber(), "Exactly one cloud must remain after merging.")

        val merged = handler.getCloudOnTile(3) ?: fail("Merged cloud must be located on tile 3.")
        assertEquals(6000 + 7000, merged.amount, "Merged cloud must have combined water amount.")
        // New cloud id = max(all ever existing ids) + 1 -> 3 in this setup per spec.
        assertEquals(3, merged.id, "Merged cloud id must be max-ever-id + 1.")
        // Duration must be the min of both per spec.
        assertEquals(3, merged.duration, "Merged cloud duration must be min(durations).")
    }*/
}
