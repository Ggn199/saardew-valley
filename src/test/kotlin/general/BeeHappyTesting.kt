package general

import de.unisaarland.cs.se.selab.incidents.BeeHappyIncident
import de.unisaarland.cs.se.selab.map.Coordinate
import de.unisaarland.cs.se.selab.map.Plantable
import de.unisaarland.cs.se.selab.map.PlantableState
import de.unisaarland.cs.se.selab.map.Tile
import de.unisaarland.cs.se.selab.map.TileMap
import de.unisaarland.cs.se.selab.map.TileType
import de.unisaarland.cs.se.selab.plant.FieldPlant
import de.unisaarland.cs.se.selab.plant.FieldPlantType
import de.unisaarland.cs.se.selab.plant.PlantType
import de.unisaarland.cs.se.selab.plant.PlantationPlant
import de.unisaarland.cs.se.selab.plant.PlantationPlantType
import org.junit.jupiter.api.Test

class BeeHappyTesting {
    // small helpers

    // private fun road(id: Int, x: Int, y: Int, owner: Int? = null) =
    //    Tile(id = id, coordinates = Coordinate(x, y), type = TileType.ROAD, ownerId = owner)

    private fun fieldPlantableWheat(id: Int, x: Int, y: Int, owner: Int? = 1): Plantable =
        Plantable(
            id = id,
            coordinates = Coordinate(x, y),
            type = TileType.FIELD,
            ownerId = owner,
            state = PlantableState.GROWING, // start empty for sowing
            plant = FieldPlant(FieldPlantType.WHEAT, sowedAtTick = 0, lastWeededAt = null),
            possiblePlantTypes = listOf(FieldPlantType.WHEAT as PlantType),
            moistureCapacity = FieldPlantType.WHEAT.minMoisture * 2,
        )
    private fun fieldPlantablePotato(id: Int, x: Int, y: Int, owner: Int? = 1): Plantable =
        Plantable(
            id = id,
            coordinates = Coordinate(x, y),
            type = TileType.FIELD,
            ownerId = owner,
            state = PlantableState.GROWING, // start empty for sowing
            plant = FieldPlant(FieldPlantType.POTATO, sowedAtTick = 0, lastWeededAt = null),
            possiblePlantTypes = listOf(FieldPlantType.POTATO as PlantType),
            moistureCapacity = FieldPlantType.POTATO.minMoisture * 2,
        )
    private fun fieldPlantableOat(id: Int, x: Int, y: Int, owner: Int? = 1): Plantable =
        Plantable(
            id = id,
            coordinates = Coordinate(x, y),
            type = TileType.FIELD,
            ownerId = owner,
            state = PlantableState.GROWING, // start empty for sowing
            plant = FieldPlant(FieldPlantType.OAT, sowedAtTick = 0, lastWeededAt = null),
            possiblePlantTypes = listOf(FieldPlantType.OAT as PlantType),
            moistureCapacity = FieldPlantType.OAT.minMoisture * 2,
        )
    private fun fieldPlantablePumpkin(id: Int, x: Int, y: Int, owner: Int? = 1): Plantable =
        Plantable(
            id = id,
            coordinates = Coordinate(x, y),
            type = TileType.FIELD,
            ownerId = owner,
            state = PlantableState.GROWING, // start empty for sowing
            plant = FieldPlant(FieldPlantType.PUMPKIN, sowedAtTick = 0, lastWeededAt = null),
            possiblePlantTypes = listOf(FieldPlantType.PUMPKIN as PlantType),
            moistureCapacity = FieldPlantType.PUMPKIN.minMoisture * 2,
        )

    private fun plantationPlantableGrape(id: Int, x: Int, y: Int, owner: Int? = null): Plantable =
        Plantable(
            id = id,
            coordinates = Coordinate(x, y),
            type = TileType.PLANTATION,
            ownerId = owner,
            state = PlantableState.GROWING, // start empty for sowing
            plant = PlantationPlant(
                PlantationPlantType.GRAPE,
                alreadyCut = true,
                needToBeMowedAfter = 1
            ),
            possiblePlantTypes = listOf(PlantationPlantType.GRAPE as PlantType),
            moistureCapacity = PlantationPlantType.GRAPE.minMoisture * 3,
        )
    private fun plantationPlantableApple(id: Int, x: Int, y: Int, owner: Int? = null): Plantable =
        Plantable(
            id = id,
            coordinates = Coordinate(x, y),
            type = TileType.PLANTATION,
            ownerId = owner,
            state = PlantableState.GROWING, // start empty for sowing
            plant = PlantationPlant(
                plantType = PlantationPlantType.APPLE,
                alreadyCut = true,
                needToBeMowedAfter = 1
            ),
            possiblePlantTypes = listOf(PlantationPlantType.APPLE as PlantType),
            moistureCapacity = PlantationPlantType.APPLE.minMoisture * 3,
        )

    private fun plantationPlantableAlmond(id: Int, x: Int, y: Int, owner: Int? = null): Plantable =
        Plantable(
            id = id,
            coordinates = Coordinate(x, y),
            type = TileType.PLANTATION,
            ownerId = owner,
            state = PlantableState.GROWING, // start empty for sowing
            plant = PlantationPlant(
                plantType = PlantationPlantType.ALMOND,
                alreadyCut = true,
                needToBeMowedAfter = 1
            ),
            possiblePlantTypes = listOf(PlantationPlantType.ALMOND as PlantType),
            moistureCapacity = PlantationPlantType.ALMOND.minMoisture * 3,
        )

    private fun plantationPlantableCherry(id: Int, x: Int, y: Int, owner: Int? = null): Plantable =
        Plantable(
            id = id,
            coordinates = Coordinate(x, y),
            type = TileType.PLANTATION,
            ownerId = owner,
            state = PlantableState.GROWING, // start empty for sowing
            plant = PlantationPlant(
                plantType = PlantationPlantType.CHERRY,
                alreadyCut = true,
                needToBeMowedAfter = 1
            ),
            possiblePlantTypes = listOf(PlantationPlantType.CHERRY as PlantType),
            moistureCapacity = PlantationPlantType.CHERRY.minMoisture * 3,
        )

    private fun meadow(id: Int, x: Int, y: Int, owner: Int? = null) =
        Tile(id = id, coordinates = Coordinate(x, y), type = TileType.MEADOW, ownerId = owner)

    /*private fun village(id: Int, x: Int, y: Int, owner: Int? = null) =
        Tile(id = id, coordinates = Coordinate(x, y), type = TileType.VILLAGE, ownerId = owner)

    private fun forest(id: Int, x: Int, y: Int, owner: Int? = null) =
        Tile(id = id, coordinates = Coordinate(x, y), type = TileType.FOREST, ownerId = owner)*/

    private fun tileMapOf(vararg tiles: Tile): TileMap {
        val idTo = tiles.associateBy { it.id }
        val coordTo = tiles.associateBy { it.coordinates }
        return TileMap(idTo.toMutableMap(), coordTo.toMutableMap())
    }

    @Test
    fun animalAttackAppleAndGrape() {
        val grape1 = plantationPlantableGrape(1, 8, 2, 1)
        val apple1 = plantationPlantableApple(2, 8, 4, 1)
        val cherry1 = plantationPlantableCherry(3, 10, 4, 1)
        val almond1 = plantationPlantableAlmond(4, 10, 2, 1)
        val potato1 = fieldPlantablePotato(5, 6, 2, 1)
        val oat1 = fieldPlantableOat(6, 6, 4, 1)
        val pumpkin1 = fieldPlantablePumpkin(7, 12, 2, 1)
        val wheat1 = fieldPlantableWheat(8, 12, 4, 1)
        val meadow1 = meadow(9, 7, 3, null)
        val meadow2 = meadow(10, 9, 3, null)
        val meadow3 = meadow(11, 11, 3, null)

        val map = tileMapOf(
            grape1, apple1, cherry1, almond1, potato1, oat1, pumpkin1, wheat1, meadow1, meadow2, meadow3
        )
        val incident1 = BeeHappyIncident(1, 1, listOf(meadow1.id, meadow2.id, meadow3.id), 10)

        for (tick in 1..24) {
            incident1.execute(map, tick)
        }
        assert(true)
    }
}
