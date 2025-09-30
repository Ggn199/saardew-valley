package general

import de.unisaarland.cs.se.selab.incidents.AnimalAttackIncident
import de.unisaarland.cs.se.selab.map.Plantable
import de.unisaarland.cs.se.selab.map.Tile
import de.unisaarland.cs.se.selab.map.TileMap
import de.unisaarland.cs.se.selab.map.TileType
import de.unisaarland.cs.se.selab.plant.FieldPlant
import de.unisaarland.cs.se.selab.plant.FieldPlantType
import de.unisaarland.cs.se.selab.plant.Plant
import de.unisaarland.cs.se.selab.plant.PlantationPlant
import de.unisaarland.cs.se.selab.plant.PlantationPlantType
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

private fun applyAnimalEffects(plantable: Plantable) {
    val plant = plantable.plant ?: return
    for (effect in plant.animalEffects) {
        plant.harvestEstimate = kotlin.math.floor(plant.harvestEstimate * effect).toInt()
    }
}

class AnimalAttackTesting {

    private lateinit var map: TileMap

    @BeforeEach
    fun setup() {
        map = mock()
    }

    private fun plantable(id: Int, type: TileType, plant: Plant): Plantable {
        val p = mock<Plantable>()
        whenever(p.id).thenReturn(id)
        whenever(p.type).thenReturn(type)
        whenever(p.plant).thenReturn(plant)
        return p
    }

    @Test
    fun `applies correct penalties and mowing reset to adjacent plantables`() {
        val forest = mock<Tile> {
            on { id } doReturn 100
            on { type } doReturn TileType.FOREST
        }
        whenever(map.getTileById(100)).thenReturn(forest)

        val wheat = FieldPlant(FieldPlantType.WHEAT, sowedAtTick = 0).apply { harvestEstimate = 1000 }
        val grape = PlantationPlant(PlantationPlantType.GRAPE).apply { harvestEstimate = 2000 }
        val apple = PlantationPlant(PlantationPlantType.APPLE).apply { harvestEstimate = 30000 }

        val fieldP = plantable(1, TileType.FIELD, wheat)
        val grapeP = plantable(2, TileType.PLANTATION, grape)
        val appleP = plantable(3, TileType.PLANTATION, apple)

        whenever(map.getAdjacentTiles(forest)).thenReturn(listOf(fieldP, grapeP, appleP))

        AnimalAttackIncident(id = 7, tick = 5, tileIdsInRadius = listOf(100))
            .execute(map, yearTick = 12)

        listOf(fieldP, grapeP, appleP).forEach(::applyAnimalEffects)

        assertEquals(500, wheat.harvestEstimate)
        assertEquals(1000, grape.harvestEstimate)
        assertEquals(27000, apple.harvestEstimate)
        assertEquals(0, grape.needToBeMowedAfter)
        assertEquals(2, apple.needToBeMowedAfter)
    }

    @Test
    fun `ignores non-plantable neighbours`() {
        val forest = mock<Tile> {
            on { id } doReturn 200
            on { type } doReturn TileType.FOREST
        }
        whenever(map.getTileById(200)).thenReturn(forest)

        val road = mock<Tile> { on { type } doReturn TileType.ROAD }
        val meadow = mock<Tile> { on { type } doReturn TileType.MEADOW }

        val oat = FieldPlant(FieldPlantType.OAT, sowedAtTick = 0).apply { harvestEstimate = 1200 }
        val fieldP = plantable(9, TileType.FIELD, oat)

        whenever(map.getAdjacentTiles(forest)).thenReturn(listOf(road, meadow, fieldP))

        AnimalAttackIncident(id = 8, tick = 3, tileIdsInRadius = listOf(200))
            .execute(map, yearTick = 6)
        applyAnimalEffects(fieldP)

        assertEquals(600, oat.harvestEstimate)
    }
}
