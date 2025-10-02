package general

import de.unisaarland.cs.se.selab.Cloud
import de.unisaarland.cs.se.selab.CloudHandler
import de.unisaarland.cs.se.selab.Logger
import de.unisaarland.cs.se.selab.incidents.CloudCreationIncident
import de.unisaarland.cs.se.selab.map.Tile
import de.unisaarland.cs.se.selab.map.TileMap
import de.unisaarland.cs.se.selab.map.TileType
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.MockedStatic
import org.mockito.Mockito.inOrder
import org.mockito.Mockito.mock
import org.mockito.Mockito.mockStatic
import org.mockito.Mockito.times
import org.mockito.MockitoAnnotations
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class CloudIncidentTesting {

    private val cloudHandler: CloudHandler = mock()
    private val tileMap: TileMap = mock()

    private lateinit var loggerMock: MockedStatic<Logger>
    private lateinit var autoCloseable: AutoCloseable

    @BeforeEach
    fun setUp() {
        autoCloseable = MockitoAnnotations.openMocks(this)
        loggerMock = mockStatic(Logger::class.java)
        CloudHandler.MAX_CLOUD_ID = 0
    }

    @AfterEach
    fun tearDown() {
        loggerMock.close()
        autoCloseable.close()
    }

    @Test
    fun `test execute creates multiple clouds on empty tiles`() {
        val incident = CloudCreationIncident(
            id = 2,
            tick = 10,
            cloudHandler = cloudHandler,
            tileIdsInRadius = listOf(15, 20, 25),
            amount = 50,
            duration = 2
        )

        for (tileId in listOf(15, 20, 25)) {
            val tile = mock(Tile::class.java)
            whenever(tile.type).thenReturn(TileType.MEADOW)
            whenever(tileMap.getTileById(tileId)).thenReturn(tile)
            whenever(cloudHandler.getCloudOnTile(tileId)).thenReturn(null)
        }

        incident.execute(tileMap, 10)

        val cloudCaptor = argumentCaptor<Cloud>()
        verify(cloudHandler, times(3)).addCloud(cloudCaptor.capture())

        val capturedClouds = cloudCaptor.allValues
        assertEquals(3, capturedClouds.size)

        // Verify properties of each created cloud
        for (i in 0..2) {
            val cloud = capturedClouds[i]
            assertEquals(i + 1, cloud.id)
            assertEquals(listOf(15, 20, 25)[i], cloud.location)
            assertEquals(50, cloud.amount)
            assertEquals(2, cloud.duration)
        }

        assertEquals(3, CloudHandler.MAX_CLOUD_ID)
    }

    @Test
    fun `test execute merges with existing cloud`() {
        CloudHandler.MAX_CLOUD_ID = 5

        val existingCloud = Cloud(
            id = 3,
            location = 40,
            amount = 60,
            duration = 5
        )

        val incident = CloudCreationIncident(
            id = 4,
            tick = 12,
            cloudHandler = cloudHandler,
            tileIdsInRadius = listOf(40),
            amount = 40,
            duration = 3
        )

        val tile = mock(Tile::class.java)
        whenever(tile.type).thenReturn(TileType.FOREST)
        whenever(tileMap.getTileById(40)).thenReturn(tile)
        whenever(cloudHandler.getCloudOnTile(40)).thenReturn(existingCloud)

        incident.execute(tileMap, 12)

        val cloudCaptor = argumentCaptor<Cloud>()
        verify(cloudHandler).addCloud(cloudCaptor.capture())

        val mergedCloud = cloudCaptor.firstValue
        assertEquals(7, mergedCloud.id)
        assertEquals(40, mergedCloud.location)
        assertEquals(100, mergedCloud.amount)
        assertEquals(3, mergedCloud.duration)
        assertEquals(7, CloudHandler.MAX_CLOUD_ID)
    }

    @Test
    fun `test merge duration with both finite durations`() {
        CloudHandler.MAX_CLOUD_ID = 10

        val existingCloud = Cloud(id = 5, location = 50, amount = 30, duration = 7)

        val incident = CloudCreationIncident(
            id = 5,
            tick = 15,
            cloudHandler = cloudHandler,
            tileIdsInRadius = listOf(50),
            amount = 20,
            duration = 4
        )

        val tile = mock(Tile::class.java)
        whenever(tile.type).thenReturn(TileType.MEADOW)
        whenever(tileMap.getTileById(50)).thenReturn(tile)
        whenever(cloudHandler.getCloudOnTile(50)).thenReturn(existingCloud)

        incident.execute(tileMap, 15)

        val cloudCaptor = argumentCaptor<Cloud>()
        verify(cloudHandler).addCloud(cloudCaptor.capture())

        assertEquals(4, cloudCaptor.firstValue.duration) // min(7, 4)
    }

    @Test
    fun `test merge duration with existing infinite duration`() {
        CloudHandler.MAX_CLOUD_ID = 15

        val existingCloud = Cloud(id = 8, location = 60, amount = 50, duration = -1)

        val incident = CloudCreationIncident(
            id = 6,
            tick = 20,
            cloudHandler = cloudHandler,
            tileIdsInRadius = listOf(60),
            amount = 30,
            duration = 5
        )

        val tile = mock(Tile::class.java)
        whenever(tile.type).thenReturn(TileType.FOREST)
        whenever(tileMap.getTileById(60)).thenReturn(tile)
        whenever(cloudHandler.getCloudOnTile(60)).thenReturn(existingCloud)

        incident.execute(tileMap, 20)

        val cloudCaptor = argumentCaptor<Cloud>()
        verify(cloudHandler).addCloud(cloudCaptor.capture())

        assertEquals(5, cloudCaptor.firstValue.duration) // incoming duration
    }

    @Test
    fun `test merge duration with incoming infinite duration`() {
        CloudHandler.MAX_CLOUD_ID = 20

        val existingCloud = Cloud(id = 12, location = 70, amount = 40, duration = 6)

        val incident = CloudCreationIncident(
            id = 7,
            tick = 25,
            cloudHandler = cloudHandler,
            tileIdsInRadius = listOf(70),
            amount = 35,
            duration = -1
        )

        val tile = mock(Tile::class.java)
        whenever(tile.type).thenReturn(TileType.MEADOW)
        whenever(tileMap.getTileById(70)).thenReturn(tile)
        whenever(cloudHandler.getCloudOnTile(70)).thenReturn(existingCloud)

        incident.execute(tileMap, 25)

        val cloudCaptor = argumentCaptor<Cloud>()
        verify(cloudHandler).addCloud(cloudCaptor.capture())

        assertEquals(6, cloudCaptor.firstValue.duration) // existing duration
    }

    @Test
    fun `test merge duration with both infinite durations`() {
        CloudHandler.MAX_CLOUD_ID = 25

        val existingCloud = Cloud(id = 15, location = 80, amount = 25, duration = -1)

        val incident = CloudCreationIncident(
            id = 8,
            tick = 30,
            cloudHandler = cloudHandler,
            tileIdsInRadius = listOf(80),
            amount = 15,
            duration = -1
        )

        val tile = mock(Tile::class.java)
        whenever(tile.type).thenReturn(TileType.FOREST)
        whenever(tileMap.getTileById(80)).thenReturn(tile)
        whenever(cloudHandler.getCloudOnTile(80)).thenReturn(existingCloud)

        incident.execute(tileMap, 30)

        val cloudCaptor = argumentCaptor<Cloud>()
        verify(cloudHandler).addCloud(cloudCaptor.capture())

        assertEquals(-1, cloudCaptor.firstValue.duration) // stays infinite
    }

    @Test
    fun `test execute sorts tile IDs`() {
        val incident = CloudCreationIncident(
            id = 10,
            tick = 40,
            cloudHandler = cloudHandler,
            tileIdsInRadius = listOf(105, 100, 103),
            amount = 45,
            duration = 3
        )

        for (tileId in listOf(100, 103, 105)) {
            val tile = mock(Tile::class.java)
            whenever(tile.type).thenReturn(TileType.MEADOW)
            whenever(tileMap.getTileById(tileId)).thenReturn(tile)
            whenever(cloudHandler.getCloudOnTile(tileId)).thenReturn(null)
        }

        incident.execute(tileMap, 40)

        val inOrder = inOrder(tileMap)
        inOrder.verify(tileMap).getTileById(100)
        inOrder.verify(tileMap).getTileById(103)
        inOrder.verify(tileMap).getTileById(105)
    }

    @Test
    fun `test no logging when no tiles affected`() {
        val incident = CloudCreationIncident(
            id = 11,
            tick = 45,
            cloudHandler = cloudHandler,
            tileIdsInRadius = listOf(110),
            amount = 55,
            duration = 4
        )

        val villageTile = mock(Tile::class.java)
        whenever(villageTile.type).thenReturn(TileType.VILLAGE)
        whenever(tileMap.getTileById(110)).thenReturn(villageTile)

        incident.execute(tileMap, 45)

        loggerMock.verifyNoInteractions()
    }

    @Test
    fun `test mixed scenario with creation merge and village tiles`() {
        CloudHandler.MAX_CLOUD_ID = 30

        val existingCloud = Cloud(id = 20, location = 120, amount = 80, duration = 6)

        val incident = CloudCreationIncident(
            id = 12,
            tick = 50,
            cloudHandler = cloudHandler,
            tileIdsInRadius = listOf(115, 120, 125),
            amount = 60,
            duration = 4
        )

        // Tile 115: village (skip)
        val villageTile = mock(Tile::class.java)
        whenever(villageTile.type).thenReturn(TileType.VILLAGE)
        whenever(tileMap.getTileById(115)).thenReturn(villageTile)

        // Tile 120: existing cloud (merge)
        val forestTile = mock(Tile::class.java)
        whenever(forestTile.type).thenReturn(TileType.FOREST)
        whenever(tileMap.getTileById(120)).thenReturn(forestTile)
        whenever(cloudHandler.getCloudOnTile(120)).thenReturn(existingCloud)

        // Tile 125: empty (create)
        val grassTile = mock(Tile::class.java)
        whenever(grassTile.type).thenReturn(TileType.MEADOW)
        whenever(tileMap.getTileById(125)).thenReturn(grassTile)
        whenever(cloudHandler.getCloudOnTile(125)).thenReturn(null)

        incident.execute(tileMap, 50)

        verify(cloudHandler).removeCloud(existingCloud)

        val cloudCaptor = argumentCaptor<Cloud>()
        verify(cloudHandler, times(2)).addCloud(cloudCaptor.capture())

        val capturedClouds = cloudCaptor.allValues
        assertEquals(2, capturedClouds.size)

        // Second cloud should be the new one
        val newCloud = capturedClouds[1]
        assertEquals(33, newCloud.id) // MAX_CLOUD_ID + 2
        assertEquals(125, newCloud.location)
        assertEquals(60, newCloud.amount)
        assertEquals(4, newCloud.duration)
    }

    @Test
    fun `test created cloud duration should start next tick not this one`() {
        CloudHandler.MAX_CLOUD_ID = 40

        // Existing cloud with duration 1
        val existingCloud = Cloud(id = 25, location = 200, amount = 100, duration = 1)

        // New creation with duration 1 on same tile → should merge
        val incident = CloudCreationIncident(
            id = 13,
            tick = 60,
            cloudHandler = cloudHandler,
            tileIdsInRadius = listOf(200),
            amount = 50,
            duration = 1
        )

        val tile = mock(Tile::class.java)
        whenever(tile.type).thenReturn(TileType.MEADOW)
        whenever(tileMap.getTileById(200)).thenReturn(tile)
        whenever(cloudHandler.getCloudOnTile(200)).thenReturn(existingCloud)

        incident.execute(tileMap, 60)

        val cloudCaptor = argumentCaptor<Cloud>()
        verify(cloudHandler).addCloud(cloudCaptor.capture())

        val mergedCloud = cloudCaptor.firstValue
        // According to spec: duration counts NEXT tick for new clouds,
        // so union min(1,1) = 1. If bug exists, we'd wrongly see 2.
        assertEquals(
            1,
            mergedCloud.duration,
            "Created cloud duration must start next tick; merge result should be 1 not 2"
        )
    }
}
