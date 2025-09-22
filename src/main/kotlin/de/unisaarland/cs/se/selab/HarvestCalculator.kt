package de.unisaarland.cs.se.selab
import de.unisaarland.cs.se.selab.map.TileMap
import de.unisaarland.cs.se.selab.map.Plantable
import de.unisaarland.cs.se.selab.farm.Farm
import de.unisaarland.cs.se.selab.map.TileType
import de.unisaarland.cs.se.selab.plant.FieldPlant
import de.unisaarland.cs.se.selab.plant.FieldPlantType
import de.unisaarland.cs.se.selab.plant.PlantType
import de.unisaarland.cs.se.selab.plant.PlantationPlant
import de.unisaarland.cs.se.selab.plant.PlantationPlantType
import kotlin.math.pow

class HarvestCalculator(private var tilemap : TileMap) {

    fun updateHarvestEstimates(currentTick : Int, yearTick: Int, farms : List<Farm> ) : Unit {
        for (farm in farms) {
            for (plantationId in farm.plantations.sorted()) {
                val plantation = tilemap.getTileById(plantationId) as Plantable
                checkAndApplySunlightEffects(currentTick, yearTick, plantation)
                checkAndApplyMoistureEffects(currentTick, yearTick, plantation)
                // Action penalties: CUTTING -> MOWING -> HARVESTING
                checkAndApplyMissedCuttingEffects(currentTick, yearTick, plantation)
                checkAndApplyMissedMowingEffects(currentTick, yearTick, plantation)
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


    private fun checkAndApplyMissedMowingEffects(currentTick: Int, yearTick: Int, plantable: Plantable) : Unit {
        if (ActionType.MOWING in plantable.getRequiredActions(currentTick, yearTick)) {
            val plant = plantable.plant as PlantationPlant
            plant.harvestEstimate *= plant.plantType.mowingPenalty
        }
    }
    private fun checkAndApplyMissedCuttingEffects(currentTick : Int, yearTick: Int, plantable: Plantable) : Unit {
        if (ActionType.CUTTING in plantable.getRequiredActions(currentTick, yearTick)) {
            val plant = plantable.plant as PlantationPlant
            plant.harvestEstimate *= plant.plantType.cuttingPenalty
        }
    }
    private fun checkAndApplyMissedWeedingEffects(currentTick : Int, yearTick: Int, plantable: Plantable) : Unit {
        if (ActionType.WEEDING in plantable.getRequiredActions(currentTick, yearTick)) {
            val plant = plantable.plant as FieldPlant
            val fieldPlantType = plant.plantType
            plant.harvestEstimate *= fieldPlantType.weedingPenalty
        }
    }
    private fun checkAndApplyLateHarvestingEffects(currentTick : Int, yearTick: Int, plantable: Plantable) : Unit { // we are penalizing this after the simulation but what if
                                                                                                                    // there are two late harvesting of POTATO in one simulation
                                                                                                                    // we might have to have a function to update it end of every tick
                                                                                                                    // same for the sowing I guess, there might be 2 late sowing in one plantable
        if (plantable.harvestedAmountInSimulation.isEmpty()) return
        val plantTypes = plantable.harvestedAmountInSimulation.keys
        val harvestedAt = plantable.harvestedAtYearTick
        for (plantType in plantTypes) {
            val penalties = plantType.harvestPenalties
            if (harvestedAt !in plantType.harvestingWindow) {
                val deficit = harvestedAt?.minus(plantType.harvestingWindow.maxOrNull()!!)
                when (deficit) {
                    1 -> plantable.harvestedAmountInSimulation[plantType] =
                        (plantable.harvestedAmountInSimulation[plantType] ?: 0.0) * penalties[0]
                    2 -> plantable.harvestedAmountInSimulation[plantType] =
                        (plantable.harvestedAmountInSimulation[plantType] ?: 0.0) * penalties[1]
                    3 -> plantable.harvestedAmountInSimulation[plantType] =
                        (plantable.harvestedAmountInSimulation[plantType] ?: 0.0) * penalties[2]
                    else -> plantable.harvestedAmountInSimulation[plantType] = 0.0
                }
            }
        }

    }
    private fun checkAndApplySunlightEffects(currentTick : Int, yearTick: Int, plantable: Plantable) : Unit {
        val plant = plantable.plant ?: return
        val sunlight = plantable.sunlight ?: return
        val maxSun = plant.plantType.maxSunlight

        if (sunlight > maxSun) {
            val excess = sunlight - maxSun
            val stepSize = Constants.SUNLIGHT_PENALTY_HELPER
            val steps = excess / stepSize

            if (steps > 0) {
                val factor = plant.plantType.sunlightPenalty
                val newEstimate = (plant.harvestEstimate * factor.pow(steps))
                plant.harvestEstimate = newEstimate.coerceAtLeast(0.0)
            }
        }
    }
    private fun checkAndApplyMoistureEffects(currentTick : Int, yearTick: Int, plantable: Plantable) : Unit {
        val plant = plantable.plant ?: return
        val minMoist = plant.plantType.minMoisture
        val moisture = plantable.moisture
        if (moisture <= 0) {
            plant.harvestEstimate = 0.0
            return
        }
        if (moisture < minMoist) {
            val deficit = minMoist - moisture
            val steps = deficit / Constants.MOISTURE_PENALTY_HELPER
            if (steps > 0) {
                val perStepPenalty = plantable.plant!!.plantType.moisturePenaltyInGrams.toDouble()
                val reduction = steps * perStepPenalty
                plant.harvestEstimate = (plant.harvestEstimate - reduction).coerceAtLeast(0.0)
            }
        }
    }
    private fun checkAndApplyLateSowingEffects(currentTick : Int, yearTick: Int, plantable: Plantable) : Unit {
        if (plantable.type == TileType.FIELD) {
            val plant = plantable.plant ?: return
            val fieldPlantType = plant.plantType as FieldPlantType
            val penalty = fieldPlantType.lateSowingPenalty
            val sowedAt = (plant as FieldPlant).sowedAtTick
            if (sowedAt !in fieldPlantType.sowingWindow) {
                val deficit = sowedAt - fieldPlantType.sowingWindow.maxOrNull()!!
                val newEstimate = plant.harvestEstimate * (penalty.pow(deficit))
                plant.harvestEstimate = newEstimate.coerceAtLeast(0.0)
            }
        }
    }
    private fun checkAndApplyPollinationEffects(currentTick : Int, yearTick: Int, plantable: Plantable) : Unit {
        val plant = plantable.plant ?: return
        for (effect in plant.pollinatedEffects) {
            plant.harvestEstimate *= effect
        }
    }
    private fun checkAndApplyAnimalEffects(currentTick : Int, yearTick: Int, plantable: Plantable) : Unit {
        val plant = plantable.plant ?: return
        for (effect in plant.animalEffects) {
            plant.harvestEstimate *= effect
        }
    }
    fun calculateStatistics(farms : List<Farm> ) : Unit {
        // total harvested for each farm (just total)
        for (farm in farms){
            var sumFarmTotal = 0.0
            var sumPotato = 0.0
            var sumWheat = 0.0
            var sumPumpkin = 0.0
            var sumOat = 0.0
            var sumApple = 0.0
            var sumAlmond = 0.0
            var sumCherry = 0.0
            var sumGrape = 0.0
            var sumHarvestEstimate = 0.0


            for (field in farm.fields){
                val p = tilemap.getTileById(field) as Plantable
                val harvestedMap = p.harvestedAmountInSimulation

                sumFarmTotal += harvestedMap.values.sum().toInt()
                sumPotato += harvestedMap[FieldPlantType.POTATO] ?: 0.0
                sumWheat  += harvestedMap[FieldPlantType.WHEAT]  ?: 0.0
                sumPumpkin+= harvestedMap[FieldPlantType.PUMPKIN]?: 0.0
                sumOat    += harvestedMap[FieldPlantType.OAT]    ?: 0.0

                sumHarvestEstimate += p.plant?.harvestEstimate ?: 0.0

            }

            for (plantation in farm.plantations) {
                val p = tilemap.getTileById(plantation) as Plantable
                val harvestedMap = p.harvestedAmountInSimulation

                sumFarmTotal += harvestedMap.values.sum().toInt()
                sumApple += harvestedMap[PlantationPlantType.APPLE] ?: 0.0
                sumGrape += harvestedMap[PlantationPlantType.GRAPE] ?: 0.0
                sumAlmond += harvestedMap[PlantationPlantType.ALMOND] ?: 0.0
                sumCherry += harvestedMap[PlantationPlantType.CHERRY] ?: 0.0

                sumHarvestEstimate += p.plant?.harvestEstimate ?: 0.0
            }

            Logger.logStatisticsForEachFarm(farm.id, sumFarmTotal.toInt())
            Logger.logStatisticsTotalHarvestedAmountForEachPlantType(FieldPlantType.POTATO,sumPotato.toInt())
            Logger.logStatisticsTotalHarvestedAmountForEachPlantType(FieldPlantType.WHEAT,sumWheat.toInt())
            Logger.logStatisticsTotalHarvestedAmountForEachPlantType(FieldPlantType.OAT,sumOat.toInt())
            Logger.logStatisticsTotalHarvestedAmountForEachPlantType(FieldPlantType.PUMPKIN,sumPumpkin.toInt())
            Logger.logStatisticsTotalHarvestedAmountForEachPlantType(PlantationPlantType.APPLE,sumApple.toInt())
            Logger.logStatisticsTotalHarvestedAmountForEachPlantType(PlantationPlantType.GRAPE,sumGrape.toInt())
            Logger.logStatisticsTotalHarvestedAmountForEachPlantType(PlantationPlantType.ALMOND,sumAlmond.toInt())
            Logger.logStatisticsTotalHarvestedAmountForEachPlantType(PlantationPlantType.CHERRY,sumCherry.toInt())

            Logger.logStatisticsTotalHarvestEstimateInMap(sumHarvestEstimate.toInt())
        }
    }

}