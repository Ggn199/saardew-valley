package de.unisaarland.cs.se.selab.incidents
import de.unisaarland.cs.se.selab.map.TileMap
import de.unisaarland.cs.se.selab.Logger
import de.unisaarland.cs.se.selab.map.Plantable
import de.unisaarland.cs.se.selab.map.TileType
import de.unisaarland.cs.se.selab.plant.PlantationPlant
//import de.unisaarland.cs.se.selab.Constants


/** An incident representing the animal attack */
class AnimalAttackIncident(
    override val id: Int,
    override val tick: Int,
    val tileIdsInRadius: List<Int>
) : Incident() {
    /** Execute the incident on the given TileMap */
    override fun execute(map: TileMap) {
        val affected = mutableListOf<Int>()

        tileIdsInRadius.forEach { tileId ->
            val plantable = map.getTileById(tileId) as? Plantable ?: return@forEach
            val plant = plantable.plant ?: return@forEach

            //  Append the animal-attack penalty for this plant type
            val penalty = plant.plantType.animalAttackPenalty
            plant.animalEffects.add(penalty)

            // changing needsToBeMowedAfter for PlantationPlants to 2
            if (plantable.type == TileType.PLANTATION) {
                (plant as? PlantationPlant)?.let { it.needToBeMowedAfter = 2 }
            }
            affected.add(plantable.id)
        }

        if (affected.isNotEmpty()) {
            Logger.logIncident(id, "ANIMAL_ATTACK", affected.distinct())
        }

    }
}
