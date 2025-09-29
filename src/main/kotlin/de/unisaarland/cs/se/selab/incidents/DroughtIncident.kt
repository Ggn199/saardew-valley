package de.unisaarland.cs.se.selab.incidents
import de.unisaarland.cs.se.selab.Constants
import de.unisaarland.cs.se.selab.Logger
import de.unisaarland.cs.se.selab.map.Plantable
import de.unisaarland.cs.se.selab.map.PlantableState
import de.unisaarland.cs.se.selab.map.TileMap
import de.unisaarland.cs.se.selab.plant.FieldPlantType
import de.unisaarland.cs.se.selab.plant.PlantationPlantType

/** An incident representing the drought */
class DroughtIncident(
    override val id: Int,
    override val tick: Int,
    val tileIdsInRadius: List<Int>,
) : Incident {
    /** Execute the incident on the given TileMap */
    override fun execute(map: TileMap, yearTick: Int) {
        val affectedIds = mutableListOf<Int>()

        tileIdsInRadius.forEach { id ->
            val plantable = map.getTileById(id) as? Plantable ?: return@forEach
            val plant = plantable.plant ?: return@forEach

            when (plant.plantType) {
                is FieldPlantType -> {
                    plantable.moisture = 0
                    plantable.plant = null // kill the plant
                    if (plantable.state == PlantableState.FALLOW) {
                        plantable.state = PlantableState.FALLOW
                        plantable.fallowForTicks = Constants.FALLOW_DURATION
                    }
                    affectedIds.add(plantable.id)
                }
                is PlantationPlantType -> {
                    plantable.moisture = 0
                    plantable.plant = null // added this since it will not grow again
                    plantable.state = PlantableState.DEAD
                    affectedIds.add(plantable.id)
                }
                else -> {
                    // Non-field/non-plantation plant types (if any) are ignored
                }
            }
            if (affectedIds.isNotEmpty()) {
                Logger.logIncident(
                    id,
                    "DROUGHT",
                    affectedIds
                )
            }
        }
    }
}
