package de.unisaarland.cs.se.selab.incidents
import de.unisaarland.cs.se.selab.Logger
import de.unisaarland.cs.se.selab.map.Plantable
import de.unisaarland.cs.se.selab.map.TileMap
import de.unisaarland.cs.se.selab.map.TileType
import de.unisaarland.cs.se.selab.plant.PlantationPlant
import de.unisaarland.cs.se.selab.plant.PlantationPlantType
// import de.unisaarland.cs.se.selab.Constants

/** An incident representing the animal attack */
class AnimalAttackIncident(
    override val id: Int,
    override val tick: Int,
    val tileIdsInRadius: List<Int>
) : Incident {
    /** Execute the incident on the given TileMap */
    override fun execute(map: TileMap, yearTick: Int) {
        val affected = mutableListOf<Int>()
        val processedTiles = mutableSetOf<Int>()

        for (tileId in tileIdsInRadius) {
            val tile = map.getTileById(tileId) ?: continue
            val affectedTiles = map.getAdjacentTiles(tile)
            val plantableTiles = affectedTiles.filterIsInstance<Plantable>()
            for (plantable in plantableTiles) {
                if (plantable.id !in processedTiles) {
                    handlePlantable(plantable, affected)
                    processedTiles.add(plantable.id)
                }
            }
        }
        Logger.logIncident(id, "ANIMAL_ATTACK", affected.distinct().sorted())
    }

    private fun handlePlantable(plantable: Plantable, affected: MutableList<Int>) {
        plantable.plant?.let { plant ->
            val penalty = plant.plantType.animalAttackPenalty
            plant.animalEffects.add(penalty)

            if (plantable.type == TileType.PLANTATION && plant.plantType != PlantationPlantType.GRAPE) {
                (plant as? PlantationPlant)?.needToBeMowedAfter = 2
            }
        }
        affected.add(plantable.id)
    }
}
