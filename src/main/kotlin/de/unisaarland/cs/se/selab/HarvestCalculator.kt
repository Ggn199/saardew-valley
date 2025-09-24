package de.unisaarland.cs.se.selab

import de.unisaarland.cs.se.selab.farm.Farm
import de.unisaarland.cs.se.selab.map.Plantable
import de.unisaarland.cs.se.selab.map.TileMap
import de.unisaarland.cs.se.selab.map.TileType
import de.unisaarland.cs.se.selab.plant.FieldPlant
import de.unisaarland.cs.se.selab.plant.FieldPlantType
import de.unisaarland.cs.se.selab.plant.PlantationPlant
import de.unisaarland.cs.se.selab.plant.PlantationPlantType
import kotlin.math.pow

/**
 * This class is responsible for calculating the harvest estimates for plants in fields and plantations.
 * It takes into account various factors such as sunlight, moisture, missed actions (weeding, mowing, cutting),
 * late sowing, late harvesting, pollination effects, and animal effects.
 *
 * The main method `updateHarvestEstimates` iterates through all farms and their respective fields and plantations,
 * applying the relevant checks and adjustments to the harvest estimates based on the current game state.
 *
 * Additionally, the `calculateStatistics` method aggregates and logs statistics about the total harvested amounts
 * for each farm and plant type.
 */
class HarvestCalculator(private var tilemap: TileMap) {

    /** Updates the harvest estimates for all plants in the given farms based on various factors.
     *
     * @param currentTick The current tick in the game.
     * @param yearTick The current tick within the year (0-359).
     * @param farms The list of farms to update harvest estimates for.
     */
    fun updateHarvestEstimates(currentTick: Int, yearTick: Int, farms: List<Farm>) {
        for (farm in farms) {
            // Merge the list of fields and plantations into a single list of plantable tile ids.
            // Sort the tiles in order of increasing tile id.
            val plantableTileIds = (farm.fields + farm.plantations).sorted()
            for (tileId in plantableTileIds) {
                val plantAble = (tilemap.getTileById(tileId) ?: error("Tile does not exist")) as Plantable
                val plant = plantAble.plant
                if (plantAble.plant == null) continue
                if (plant?.plantType is FieldPlantType) {
                    checkAndApplySunlightEffects(plantAble)
                    checkAndApplyMoistureEffects(plantAble)
                    // Action penalties: CUTTING -> MOWING -> HARVESTING
                    checkAndApplyMissedCuttingEffects(currentTick, yearTick, plantAble)
                    checkAndApplyMissedMowingEffects(currentTick, yearTick, plantAble)
                    checkAndApplyLateHarvestingEffects(plantAble)

                    checkAndApplyPollinationEffects(plantAble)
                    checkAndApplyAnimalEffects(plantAble)
                } else {
                    // Late SOWING applied first
                    checkAndApplyLateSowingEffects(plantAble)

                    checkAndApplySunlightEffects(plantAble)
                    checkAndApplyMoistureEffects(plantAble)

                    // Missed WEEDING
                    checkAndApplyMissedWeedingEffects(currentTick, yearTick, plantAble)

                    // Late/missed HARVESTING
                    checkAndApplyLateHarvestingEffects(plantAble)

                    checkAndApplyPollinationEffects(plantAble)
                    checkAndApplyAnimalEffects(plantAble)
                }

            }
        }
    }
    /** Checks if mowing was missed and applies the corresponding penalty to the harvest estimate.
     *
     * @param currentTick The current tick in the game.
     * @param yearTick The current tick within the year (0-359).
     * @param plantable The plantable tile (field or plantation) to check.
     */
    private fun checkAndApplyMissedMowingEffects(currentTick: Int, yearTick: Int, plantable: Plantable) {
        if (ActionType.MOWING in plantable.getRequiredActions(currentTick, yearTick)) {
            val plant = (plantable.plant ?: error("null assertion message")) as PlantationPlant
            plant.harvestEstimate =
                (plant.harvestEstimate * plant.plantType.mowingPenalty).let{ kotlin.math.floor(it).toInt() }
            Logger.logHarvestEstimateChanged(plantable.id, plant.harvestEstimate,plant.plantType)
        }
    }

    /** Checks if cutting was missed and applies the corresponding penalty to the harvest estimate.
     *
     * @param currentTick The current tick in the game.
     * @param yearTick The current tick within the year (0-359).
     * @param plantable The plantable tile (field or plantation) to check.
     */
    private fun checkAndApplyMissedCuttingEffects(currentTick: Int, yearTick: Int, plantable: Plantable) {
        if (ActionType.CUTTING in plantable.getRequiredActions(currentTick, yearTick)) {
            val plant = (plantable.plant ?: error("nul assertion message")) as PlantationPlant
            // Apply cutting penalty and round down to the nearest integer
            plant.harvestEstimate =
                (plant.harvestEstimate * plant.plantType.cuttingPenalty).let{ kotlin.math.floor(it).toInt() }
            Logger.logHarvestEstimateChanged(plantable.id, plant.harvestEstimate,plant.plantType)

        }
    }

    /** Checks if weeding was missed and applies the corresponding penalty to the harvest estimate.
     *
     * @param currentTick The current tick in the game.
     * @param yearTick The current tick within the year (0-359).
     * @param plantable The plantable tile (field or plantation) to check.
     */
    private fun checkAndApplyMissedWeedingEffects(currentTick: Int, yearTick: Int, plantable: Plantable) {
        if (ActionType.WEEDING in plantable.getRequiredActions(currentTick, yearTick)) {
            val plant = (plantable.plant ?: error("null assertion")) as FieldPlant
            val fieldPlantType = plant.plantType
            plant.harvestEstimate =
                (plant.harvestEstimate * fieldPlantType.weedingPenalty).let{ kotlin.math.floor(it).toInt() }
            Logger.logHarvestEstimateChanged(plantable.id, plant.harvestEstimate,plant.plantType)
        }
    }

    /** Checks if harvesting was late and applies the corresponding penalty to the harvested amount.
     *
     * @param plantable The plantable tile (field or plantation) to check.
     */
    private fun checkAndApplyLateHarvestingEffects(
        plantable: Plantable
    ) { // we are penalizing this after the simulation but what if
        // there are two late harvesting of POTATO in one simulation
        // we might have to have a function to update it end of every tick
        // same for the sowing I guess, there might be 2 late sowing in one plantable
        if (plantable.harvestedAmountInSimulation.isEmpty()) return
        val plantTypes = plantable.harvestedAmountInSimulation.keys
        val harvestedAt = plantable.harvestedAtYearTick
        for (plantType in plantTypes) {
            val penalties = plantType.harvestPenalties
            if (harvestedAt !in plantType.harvestingWindow) {
                val deficit = harvestedAt?.minus(plantType.harvestingWindow.max())
                when (deficit) {
                    1 -> plantable.harvestedAmountInSimulation[plantType] =
                        (plantable.harvestedAmountInSimulation[plantType] ?: 0) *
                                penalties[0].let{ kotlin.math.floor(it).toInt() }

                    2 -> plantable.harvestedAmountInSimulation[plantType] =
                        (plantable.harvestedAmountInSimulation[plantType] ?: 0) *
                                penalties[1].let{ kotlin.math.floor(it).toInt() }

                    3 -> plantable.harvestedAmountInSimulation[plantType] =
                        (plantable.harvestedAmountInSimulation[plantType] ?: 0) *
                                penalties[2].let{ kotlin.math.floor(it).toInt() }

                    else -> plantable.harvestedAmountInSimulation[plantType] = 0
                }
            }
        }
    }

    /** Checks and applies sunlight effects on the harvest estimate.
     *
     * @param plantable The plantable tile (field or plantation) to check.
     */
    private fun checkAndApplySunlightEffects(plantable: Plantable) {
        val plant = plantable.plant ?: return
        val sunlight = plantable.sunlight ?: return
        val maxSun = plant.plantType.maxSunlight

        if (sunlight > maxSun) {
            val excess = sunlight - maxSun
            val stepSize = Constants.SUNLIGHT_PENALTY_HELPER
            val steps = excess / stepSize

            if (steps > 0) {
                val factor = plant.plantType.sunlightPenalty
                val newEstimate = plant.harvestEstimate * factor.pow(steps)
                plant.harvestEstimate =
                    newEstimate.coerceAtLeast(0.0).let { kotlin.math.floor(it).toInt()}
            }
        }
    }

    private fun checkAndApplyMoistureEffects(plantable: Plantable) {
        val plant = plantable.plant ?: return
        val minMoist = plant.plantType.minMoisture
        val moisture = plantable.moisture
        if (moisture <= 0) {
            plant.harvestEstimate = 0
            return
        }
        if (moisture < minMoist) {
            val deficit = minMoist - moisture
            val steps = deficit / Constants.MOISTURE_PENALTY_HELPER
            if (steps > 0) {
                val perStepPenalty = plant.plantType.moisturePenaltyInGrams.toDouble()
                val reduction = steps * perStepPenalty
                plant.harvestEstimate =
                    (plant.harvestEstimate -
                            reduction).coerceAtLeast(0.0).let { kotlin.math.floor(it).toInt()}
            }
        }
    }

    /** Checks and applies late sowing effects on the harvest estimate for field plants.
     *
     * @param plantable The plantable tile (field) to check.
     */
    private fun checkAndApplyLateSowingEffects(plantable: Plantable) {
        if (plantable.type == TileType.FIELD) {
            val plant = plantable.plant ?: return
            val fieldPlantType = plant.plantType as FieldPlantType
            val penalty = fieldPlantType.lateSowingPenalty
            val sowedAt = (plant as FieldPlant).sowedAtTick
            if (sowedAt !in fieldPlantType.sowingWindow) {
                val deficit = sowedAt - fieldPlantType.sowingWindow.max()
                val newEstimate = plant.harvestEstimate * penalty.pow(deficit)
                plant.harvestEstimate =
                    newEstimate.coerceAtLeast(0.0).let { kotlin.math.floor(it).toInt()}
            }
        }
    }

    /** Checks and applies pollination effects on the harvest estimate.
     *
     * @param plantable The plantable tile (field or plantation) to check.
     */
    private fun checkAndApplyPollinationEffects(plantable: Plantable) {
        val plant = plantable.plant ?: return
        for (effect in plant.pollinatedEffects) {
            plant.harvestEstimate *= effect.let{ kotlin.math.floor(it).toInt()}
        }
    }

    /** Checks and applies animal effects on the harvest estimate.
     *
     * @param plantable The plantable tile (field or plantation) to check.
     */
    private fun checkAndApplyAnimalEffects(plantable: Plantable) {
        val plant = plantable.plant ?: return
        for (effect in plant.animalEffects) {
            plant.harvestEstimate *= effect.let{ kotlin.math.floor(it).toInt()}
        }
    }

    /** Calculates and logs statistics for each farm and plant type based on the harvested amounts.
     *
     * @param farms The list of farms to calculate statistics for.
     */
    fun calculateStatistics(farms: List<Farm>) {
        // total harvested for each farm (just total)
        for (farm in farms) {
            var sumFarmTotal = 0
            var sumPotato = 0
            var sumWheat = 0
            var sumPumpkin = 0
            var sumOat = 0
            var sumApple = 0
            var sumAlmond = 0
            var sumCherry = 0
            var sumGrape = 0
            var sumHarvestEstimate = 0

            for (field in farm.fields) {
                val p = (tilemap.getTileById(field) ?: error("error")) as Plantable
                val harvestedMap = p.harvestedAmountInSimulation

                sumFarmTotal += harvestedMap.values.sum()
                sumPotato += harvestedMap[FieldPlantType.POTATO] ?: 0
                sumWheat += harvestedMap[FieldPlantType.WHEAT] ?: 0
                sumPumpkin += harvestedMap[FieldPlantType.PUMPKIN] ?: 0
                sumOat += harvestedMap[FieldPlantType.OAT] ?: 0

                sumHarvestEstimate += p.plant?.harvestEstimate ?: 0
            }

            for (plantation in farm.plantations) {
                val p = (tilemap.getTileById(plantation) ?: error("null assertion message")) as Plantable
                val harvestedMap = p.harvestedAmountInSimulation

                sumFarmTotal += harvestedMap.values.sum()
                sumApple += harvestedMap[PlantationPlantType.APPLE] ?: 0
                sumGrape += harvestedMap[PlantationPlantType.GRAPE] ?: 0
                sumAlmond += harvestedMap[PlantationPlantType.ALMOND] ?: 0
                sumCherry += harvestedMap[PlantationPlantType.CHERRY] ?: 0

                sumHarvestEstimate += p.plant?.harvestEstimate ?: 0
            }

            Logger.logStatisticsForEachFarm(farm.id, sumFarmTotal)
            Logger.logStatisticsTotalHarvestedAmountForEachPlantType(FieldPlantType.POTATO, sumPotato)
            Logger.logStatisticsTotalHarvestedAmountForEachPlantType(FieldPlantType.WHEAT, sumWheat)
            Logger.logStatisticsTotalHarvestedAmountForEachPlantType(FieldPlantType.OAT, sumOat)
            Logger.logStatisticsTotalHarvestedAmountForEachPlantType(FieldPlantType.PUMPKIN, sumPumpkin)
            Logger.logStatisticsTotalHarvestedAmountForEachPlantType(PlantationPlantType.APPLE, sumApple)
            Logger.logStatisticsTotalHarvestedAmountForEachPlantType(PlantationPlantType.GRAPE, sumGrape)
            Logger.logStatisticsTotalHarvestedAmountForEachPlantType(PlantationPlantType.ALMOND, sumAlmond)
            Logger.logStatisticsTotalHarvestedAmountForEachPlantType(PlantationPlantType.CHERRY, sumCherry)

            Logger.logStatisticsTotalHarvestEstimateInMap(sumHarvestEstimate)
        }
    }
}

