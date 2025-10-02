package de.unisaarland.cs.se.selab.incidents
import de.unisaarland.cs.se.selab.Logger
import de.unisaarland.cs.se.selab.map.Plantable
import de.unisaarland.cs.se.selab.map.PlantableState
import de.unisaarland.cs.se.selab.map.TileMap
import de.unisaarland.cs.se.selab.map.TileType
import de.unisaarland.cs.se.selab.plant.FieldPlantType

// import de.unisaarland.cs.se.selab.plant.Plant

/** An incident representing the bee happy */
class BeeHappyIncident(
    override val id: Int,
    override val tick: Int,
    val tileIdsInRadius: List<Int>,
    val effect: Int
) : Incident {

    /** Execute the incident on the given TileMap */
    override fun execute(map: TileMap, yearTick: Int) {
        val meadowTiles = tileIdsInRadius.mapNotNull { map.getTileById(it) }

        val plantableTilesInRadius2 = meadowTiles
            .flatMap { meadow ->
                map.getAllTileIdsInRadius(meadow.id, 2)
                    .mapNotNull { map.getTileById(it) }
            }
            .filter { it.type == TileType.FIELD || it.type == TileType.PLANTATION }
            .filter { (it as Plantable).state == PlantableState.GROWING }
            .filter { (it as Plantable).plant != null }
            .distinctBy { it.id }

        val bloomingPlantables = plantableTilesInRadius2
            .mapNotNull { it as? Plantable }
            .filter { it.plant?.isBlooming(yearTick) == true }

        for (tile in bloomingPlantables) {
            val plantType = tile.plant?.plantType
            if (plantType == FieldPlantType.POTATO) {
                continue
            }
            tile.plant?.pollinatedEffects?.add(effect.toDouble())
        }

        Logger.logIncident(
            id,
            "BEE_HAPPY",
            bloomingPlantables.map { it.id }
        )
    }
}
