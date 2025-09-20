package de.unisaarland.cs.se.selab
import de.unisaarland.cs.se.selab.map.TileMap
import de.unisaarland.cs.se.selab.map.Plantable
import de.unisaarland.cs.se.selab.farm.Farm

class HarvestCalculator(private var tilemap : TileMap) {

    fun updateHarvestEstimates(currentTick : Int, yearTick: Int, farms : List<Farm> ) : Unit {
        for (farm in farms) {
            for (plantationId in farm.plantations.sorted()) {
                val plantation = tilemap.getTileById(plantationId) as Plantable
                checkAndApplySunlightEffects(currentTick, yearTick, plantation)
                checkAndApplyMoistureEffects(currentTick, yearTick, plantation)
                // Action penalties: CUTTING -> MOWING -> HARVESTING
                checkAndApplyMissedCuttingEffects(currentTick, yearTick, plantation)
                checkAndApplyMissedMowingEffects(yearTick, plantation)
                checkAndApplyLateHarvestingEffects(currentTick, yearTick, plantation)

                checkAndApplyPollinationEffects(currentTick, yearTick, plantation)
                checkAndApplyAnimalEffects(currentTick, yearTick, plantation)

            }
            for (fieldId in farm.fields.sorted()) {
                val field = tilemap.getTileById(fieldId) as Plantable
                // Late SOWING applied first
                checkAndApplyLateSowingEffects(currentTick, yearTick, field)

                checkAndApplySunlightEffects(currentTick, yearTick, field)
                checkAndApplyMoistureEffects(currentTick, yearTick, field)

                // Missed WEEDING
                checkAndApplyMissedWeedingEffects(currentTick, yearTick, field)

                // Late/missed HARVESTING
                checkAndApplyLateHarvestingEffects(currentTick, yearTick, field)

                checkAndApplyPollinationEffects(currentTick, yearTick, field)
                checkAndApplyAnimalEffects(currentTick, yearTick, field)
            }
        }
    }


    private fun checkAndApplyMissedMowingEffects(yearTick: Int, plantable: Plantable) : Unit {
        TODO("Not yet implemented")
    }
    private fun checkAndApplyMissedCuttingEffects(currentTick : Int, yearTick: Int, plantable: Plantable) : Unit {
        TODO("Not yet implemented")
    }
    private fun checkAndApplyMissedWeedingEffects(currentTick : Int, yearTick: Int, plantable: Plantable) : Unit {
        TODO("Not yet implemented")
    }
    private fun checkAndApplyLateHarvestingEffects(currentTick : Int, yearTick: Int, plantable: Plantable) : Unit {
        TODO("Not yet implemented")
    }
    private fun checkAndApplySunlightEffects(currentTick : Int, yearTick: Int, plantable: Plantable) : Unit {
        TODO("Not yet implemented")
    }
    private fun checkAndApplyMoistureEffects(currentTick : Int, yearTick: Int, plantable: Plantable) : Unit {
        TODO("Not yet implemented")
    }
    private fun checkAndApplyLateSowingEffects(currentTick : Int, yearTick: Int, plantable: Plantable) : Unit {
        TODO("Not yet implemented")
    }
    private fun checkAndApplyPollinationEffects(currentTick : Int, yearTick: Int, plantable: Plantable) : Unit {
        TODO("Not yet implemented")
    }
    private fun checkAndApplyAnimalEffects(currentTick : Int, yearTick: Int, plantable: Plantable) : Unit {
        TODO("Not yet implemented")
    }
    fun calculateStatistics(farms : List<Farm> ) : Unit {
        TODO("Not yet implemented")
    }

}