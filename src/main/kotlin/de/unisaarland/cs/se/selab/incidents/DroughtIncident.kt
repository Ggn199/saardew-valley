package de.unisaarland.cs.se.selab.incidents
import de.unisaarland.cs.se.selab.Constants
import de.unisaarland.cs.se.selab.Logger
import de.unisaarland.cs.se.selab.map.Plantable
import de.unisaarland.cs.se.selab.map.PlantableState
import de.unisaarland.cs.se.selab.map.TileMap
import de.unisaarland.cs.se.selab.map.TileType

/** An incident representing the drought */
class DroughtIncident(
    override val id: Int,
    override val tick: Int,
    val tileIdsInRadius: List<Int>,
) : Incident {
    /** Execute the incident on the given TileMap */
    override fun execute(map: TileMap, yearTick: Int) {
        val affectedIds = mutableListOf<Int>()

        tileIdsInRadius.forEach { tileId ->
            val plantable = map.getTileById(tileId) as? Plantable ?: return@forEach

            when (plantable.type) {
                TileType.FIELD -> {
                    plantable.moisture = 0
                    if (plantable.plant != null) {
                        plantable.plant = null
                        plantable.state = PlantableState.FALLOW
                        plantable.fallowForTicks = Constants.FALLOW_DURATION
                    }
                    affectedIds += plantable.id
                }
                TileType.PLANTATION -> {
                    plantable.moisture = 0
                    plantable.plant = null
                    plantable.state = PlantableState.DEAD
                    affectedIds += plantable.id
                }

                else -> { Unit }
            }
        }

        val toLog = affectedIds.distinct().sorted()
        if (toLog.isNotEmpty()) {
            Logger.logIncident(id, "DROUGHT", toLog)
        }
       /*
        for (tileId in toLog) {
            val plantable = map.getTileById(tileId) as Plantable
            if (plantable.plant != null) {
                Logger.logHarvestEstimateChanged(
                    tileId,
                    0,
                    plant.,
                )
            }
        }
        */
    }
}
