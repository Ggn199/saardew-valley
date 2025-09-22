import de.unisaarland.cs.se.selab.map.Coordinate
import de.unisaarland.cs.se.selab.map.Tile
import de.unisaarland.cs.se.selab.map.TileMap
import de.unisaarland.cs.se.selab.map.TileType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.assertFalse
import kotlin.test.assertSame
import kotlin.test.assertNull
import kotlin.test.assertNotNull
import de.unisaarland.cs.se.selab.map.Direction

class TileMapTesting {

    //small helpers

    private fun road(id: Int, x: Int, y: Int, owner: Int? = null) =
        Tile(id = id, coordinates = Coordinate(x, y), type = TileType.ROAD, ownerId = owner)

    private fun field(id: Int, x: Int, y: Int, owner: Int? = null) =
        Tile(id = id, coordinates = Coordinate(x, y), type = TileType.FIELD, ownerId = owner)

    private fun plantation(id: Int, x: Int, y: Int, owner: Int? = null) =
        Tile(id = id, coordinates = Coordinate(x, y), type = TileType.PLANTATION, ownerId = owner)

    private fun meadow(id: Int, x: Int, y: Int, owner: Int? = null) =
        Tile(id = id, coordinates = Coordinate(x, y), type = TileType.MEADOW, ownerId = owner)

    private fun village(id: Int, x: Int, y: Int, owner: Int? = null) =
        Tile(id = id, coordinates = Coordinate(x, y), type = TileType.VILLAGE, ownerId = owner)

    private fun forest(id: Int, x: Int, y: Int, owner: Int? = null) =
        Tile(id = id, coordinates = Coordinate(x, y), type = TileType.FOREST, ownerId = owner)

    private fun tileMapOf(vararg tiles: Tile): TileMap {
        val idTo = tiles.associateBy { it.id }
        val coordTo = tiles.associateBy { it.coordinates }
        return TileMap(idTo, coordTo)
    }


    @Test
    fun testGetTileById() {
        val coord = Coordinate(0, 0)
        val tile = Tile(1, coord, TileType.ROAD, ownerId = 42)
        val tileMap = TileMap(
            idToTile = mapOf(1 to tile),
            coordinateToTile = mapOf(coord to tile)
        )
        assertEquals(tile, tileMap.getTileById(1))
    }

    @Test
    fun testIsValidStep() {
        val tile = Tile(2, Coordinate(1, 1), TileType.ROAD, ownerId = 1)
        val tileMap = TileMap(
            idToTile = mapOf(2 to tile),
            coordinateToTile = mapOf(tile.coordinates to tile)
        )
        assertTrue(tileMap.isValidStep(tile, machineFarmId = 1, withHarvest = false))
    }


    @Test
    fun `getTileById and getTileByCoordinate work`() {
        val t = road(1, 0, 0)
        val m = tileMapOf(t)
        assertSame(t, m.getTileById(1))
        assertSame(t, m.getTileByCoordinate(Coordinate(0, 0)))
        assertEquals(1, m.getTileIdByCoordinate(Coordinate(0, 0)))
        assertNull(m.getTileById(999))
        assertNull(m.getTileByCoordinate(Coordinate(5, 5)))
    }


    @Test
    fun `isValidStep forbids FOREST, allows ROAD and MEADOW`() {
        val r = road(1, 0, 0)
        val me = meadow(2, 2, 0)
        val f = forest(3, 4, 0)
        val m = tileMapOf(r, me, f)

        assertTrue(m.isValidStep(r, machineFarmId = 7, withHarvest = false))
        assertTrue(m.isValidStep(me, machineFarmId = 7, withHarvest = false))
        assertFalse(m.isValidStep(f, machineFarmId = 7, withHarvest = false))
    }

    @Test
    fun `isValidStep requires same owner for FIELD, PLANTATION, FARMSTEAD`() {
        val fldMine = field(1, 0, 0, owner = 10)
        val fldOther = field(2, 2, 0, owner = 11)
        val plMine = plantation(3, 4, 0, owner = 10)
        val plOther = plantation(4, 6, 0, owner = 11)
        val m = tileMapOf(fldMine, fldOther, plMine, plOther)

        assertTrue(m.isValidStep(fldMine, machineFarmId = 10, withHarvest = false))
        assertFalse(m.isValidStep(fldOther, machineFarmId = 10, withHarvest = false))
        assertTrue(m.isValidStep(plMine, machineFarmId = 10, withHarvest = false))
        assertFalse(m.isValidStep(plOther, machineFarmId = 10, withHarvest = false))
    }

    @Test
    fun `isValidStep blocks VILLAGE when carrying harvest`() {
        val v = village(1, 0, 0)
        val m = tileMapOf(v)
        assertTrue(m.isValidStep(v, machineFarmId = 5, withHarvest = false))
        assertFalse(m.isValidStep(v, machineFarmId = 5, withHarvest = true))
    }


    @Test
    fun `square tiles (odd,odd) only use diagonals NW NE SW SE`() {
        val c = road(1, 1, 1)
        val nw = road(2, 0, 0)
        val ne = road(3, 2, 0)
        val sw = road(4, 0, 2)
        val se = road(5, 2, 2)
        val m = tileMapOf(c, nw, ne, sw, se)

        assertEquals(nw.id, m.getTileIdInDirection(c.id, Direction.NORTHWEST))
        assertEquals(ne.id, m.getTileIdInDirection(c.id, Direction.NORTHEAST))
        assertEquals(sw.id, m.getTileIdInDirection(c.id, Direction.SOUTHWEST))
        assertEquals(se.id, m.getTileIdInDirection(c.id, Direction.SOUTHEAST))

        assertNull(m.getTileIdInDirection(c.id, Direction.NORTH))
        assertNull(m.getTileIdInDirection(c.id, Direction.SOUTH))
        assertNull(m.getTileIdInDirection(c.id, Direction.EAST))
        assertNull(m.getTileIdInDirection(c.id, Direction.WEST))
    }

    @Test
    fun `octagonal tiles (not odd,odd) use N E S W and diagonals`() {
        val c = road(1, 2, 2)
        val n = road(2, 2, 0)
        val e = road(3, 4, 2)
        val s = road(4, 2, 4)
        val w = road(5, 0, 2)
        val ne = road(6, 3, 1)
        val se = road(7, 3, 3)
        val sw = road(8, 1, 3)
        val nw = road(9, 1, 1)
        val m = tileMapOf(c, n, e, s, w, ne, se, sw, nw)

        assertEquals(n.id, m.getTileIdInDirection(c.id, Direction.NORTH))
        assertEquals(e.id, m.getTileIdInDirection(c.id, Direction.EAST))
        assertEquals(s.id, m.getTileIdInDirection(c.id, Direction.SOUTH))
        assertEquals(w.id, m.getTileIdInDirection(c.id, Direction.WEST))
        assertEquals(ne.id, m.getTileIdInDirection(c.id, Direction.NORTHEAST))
        assertEquals(se.id, m.getTileIdInDirection(c.id, Direction.SOUTHEAST))
        assertEquals(sw.id, m.getTileIdInDirection(c.id, Direction.SOUTHWEST))
        assertEquals(nw.id, m.getTileIdInDirection(c.id, Direction.NORTHWEST))
    }

    // --- getAdjacentTiles ----------------------------------------------------

    @Test
    fun `getAdjacentTiles returns 4 neighbors for square, 8 for octagonal when present`() {
        val cSq = road(1, 1, 1)
        val nw = road(2, 0, 0)
        val ne = road(3, 2, 0)
        val sw = road(4, 0, 2)
        val se = road(5, 2, 2)
        val mSq = tileMapOf(cSq, nw, ne, sw, se)
        assertEquals(setOf(nw, ne, sw, se), mSq.getAdjacentTiles(cSq).toSet())

        val cOct = road(10, 2, 2) // octagonal
        val n = road(11, 2, 0)
        val e = road(12, 4, 2)
        val s = road(13, 2, 4)
        val w = road(14, 0, 2)
        val ne2 = road(15, 3, 1)
        val se2 = road(16, 3, 3)
        val sw2 = road(17, 1, 3)
        val nw2 = road(18, 1, 1)
        val mOct = tileMapOf(cOct, n, e, s, w, ne2, se2, sw2, nw2)
        assertEquals(setOf(n, e, s, w, ne2, se2, sw2, nw2), mOct.getAdjacentTiles(cOct).toSet())
    }


    @Test
    fun `getTileIdsInRadius includes center and shells up to radius`() {
        // make + around (2,2) in an oct grid
        val c = road(1, 2, 2)
        val n = road(2, 2, 0)
        val s = road(3, 2, 4)
        val e = road(4, 4, 2)
        val w = road(5, 0, 2)
        val nn = road(6, 2, -2)
        val ss = road(7, 2, 6)
        val m = tileMapOf(c, n, s, e, w, nn, ss)

        assertEquals(setOf(1), m.getTileIdsInRadius(1, 0).toSet())
        assertEquals(setOf(1, 2, 3, 4, 5), m.getTileIdsInRadius(1, 1).toSet())
        assertTrue(m.getTileIdsInRadius(1, 2).containsAll(listOf(6, 7))) // farther ring
    }


    @Test
    fun `canReach true across ROAD and MEADOW`() {
        val a = road(1, 2, 2, owner = 1)
        val b = meadow(2, 4, 2)
        val c = road(3, 6, 2)
        val m = tileMapOf(a, b, c)
        assertTrue(m.canReach(a.id, c.id, withHarvest = false))
    }

    @Test
    fun `canReach false if path requires entering other farm FIELD`() {
        val a = road(1, 2, 2, owner = 100)
        val mid = field(2, 4, 2, owner = 200)
        val goal = road(3, 6, 2, owner = 100)
        val m = tileMapOf(a, mid, goal)
        assertFalse(m.canReach(a.id, goal.id, withHarvest = false))
    }

    @Test
    fun `canReach false through VILLAGE when carrying harvest`() {
        val a = road(1, 2, 2, owner = 1)
        val v = village(2, 4, 2)
        val goal = road(3, 6, 2, owner = 1)
        val m = tileMapOf(a, v, goal)
        assertTrue(m.canReach(a.id, goal.id, withHarvest = false))
        assertFalse(m.canReach(a.id, goal.id, withHarvest = true))
    }

    @Test
    fun `canReach ignores FOREST (impassable)`() {
        val a = road(1, 2, 2, owner = 1)
        val f = forest(2, 4, 2)
        val goal = road(3, 6, 2, owner = 1)
        val m = tileMapOf(a, f, goal)
        assertFalse(m.canReach(a.id, goal.id, withHarvest = false))
    }


    @Test
    fun `getNextTileInRange returns null for empty search list`() {
        val a = road(1, 2, 2)
        val m = tileMapOf(a)
        assertNull(m.getNextTileInRange(a.id, emptyList()))
    }

    @Test
    fun `getNextTileInRange finds candidate within distance 2 and picks lowest id`() {
        val center = road(1, 2, 2)
        val d1 = road(10, 4, 2)
        val d2a = road(5, 6, 2)
        val d2b = road(9, 0, 2)
        val far = road(99, 8, 2)
        val search = listOf(d2b, d2a, far, d1)

        val m = tileMapOf(center, d1, d2a, d2b, far)

        val res = m.getNextTileInRange(center.id, search)
        assertNotNull(res)
        assertEquals(5, res.id)
    }
}
