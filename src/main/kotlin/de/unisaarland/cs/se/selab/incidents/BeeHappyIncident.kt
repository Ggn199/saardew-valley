package de.unisaarland.cs.se.selab.incidents
import de.unisaarland.cs.se.selab.Logger
import de.unisaarland.cs.se.selab.map.Plantable
import de.unisaarland.cs.se.selab.map.TileMap
import de.unisaarland.cs.se.selab.map.TileType
// import de.unisaarland.cs.se.selab.plant.Plant

/** An incident representing the bee happy */
class BeeHappyIncident(
    override val id: Int,
    override val tick: Int,
    val tileIdsInRadius: List<Int>,
    val effect: Int
) : Incident {

    /** Constants used in cloud operations */
    companion object {
        private const val HUNDRED = 100.0
    }

    /** Execute the incident on the given TileMap */
    override fun execute(map: TileMap) {
        // get all the Meadow tiles in tileIdsInRadius
        val meadowTiles = tileIdsInRadius.mapNotNull { map.getTileById(it) }
        // Collect all plantable tiles (FIELD or PLANTATION) within radius 2 of each meadow
        val plantableTilesInRadius2 = meadowTiles
            .flatMap { meadow ->
                map.getTileIdsInRadius(meadow.id, 2)
                    .mapNotNull { map.getTileById(it) }
            }
            .filter { it.type == TileType.FIELD || it.type == TileType.PLANTATION }
            .distinctBy { it.id } // avoid duplicates when radii overlap
        // Keep only those that currently have a plant and are blooming
        val bloomingPlantables = plantableTilesInRadius2
            .mapNotNull { it as? Plantable }
            .filter { it.plant?.isBlooming(tick) == true } // skipped the step to check if the tile is in growing state
        // 4) Append this incident's effect to each blooming plant
        for (tile in bloomingPlantables) {
            tile.plant?.pollinatedEffects?.add(effect.toDouble() / HUNDRED)
        }
        // 5) Log the incident
        Logger.logIncident(
            id,
            "BEE_HAPPY", // String type as required by your function
            bloomingPlantables.map { it.id }
        )
    }
}
