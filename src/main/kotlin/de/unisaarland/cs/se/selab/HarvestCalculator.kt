package de.unisaarland.cs.se.selab

import de.unisaarland.cs.se.selab.farm.Farm
import de.unisaarland.cs.se.selab.map.Plantable
import de.unisaarland.cs.se.selab.map.TileMap
import de.unisaarland.cs.se.selab.map.TileType
import de.unisaarland.cs.se.selab.plant.FieldPlant
import de.unisaarland.cs.se.selab.plant.FieldPlantType
import de.unisaarland.cs.se.selab.plant.PlantationPlant
import de.unisaarland.cs.se.selab.plant.PlantationPlantType
import kotlin.math.floor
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
                if (tilemap.getTileById(tileId)?.type == TileType.VILLAGE) {
                    continue
                }
                val plantAble = (tilemap.getTileById(tileId) ?: error("Tile does not exist")) as Plantable
                val plant = plantAble.plant
                if (plantAble.plant == null) continue
                if (plant?.plantType is PlantationPlantType) {
                    val missingActions = mutableListOf<ActionType>()
                    checkAndApplySunlightEffects(plantAble)
                    checkAndApplyMoistureEffects(plantAble)
                    // Action penalties: CUTTING -> MOWING -> HARVESTING
                    checkAndApplyMissedCuttingEffects(currentTick, yearTick, plantAble, missingActions)
                    checkAndApplyMissedMowingEffects(currentTick, yearTick, plantAble, missingActions)
                    checkAndApplyMissedIrrigatingEffects(currentTick, yearTick, plantAble, missingActions)
                    checkAndApplyLateHarvestingEffects(plantAble, missingActions)

                    checkAndApplyPollinationEffects(plantAble)
                    checkAndApplyAnimalEffects(plantAble)
                    logMissingActionsInOrder(tileId, missingActions)
                } else {
                    val missingActions = mutableListOf<ActionType>()
                    // Late SOWING applied first
                    checkAndApplyLateSowingEffects(plantAble)

                    checkAndApplySunlightEffects(plantAble)
                    checkAndApplyMoistureEffects(plantAble)

                    // Missed WEEDING
                    checkAndApplyMissedWeedingEffects(currentTick, yearTick, plantAble, missingActions)

                    checkAndApplyMissedIrrigatingEffects(currentTick, yearTick, plantAble, missingActions)
                    // Late/missed HARVESTING
                    checkAndApplyLateHarvestingEffects(plantAble, missingActions)

                    checkAndApplyPollinationEffects(plantAble)
                    checkAndApplyAnimalEffects(plantAble)
                    logMissingActionsInOrder(tileId, missingActions)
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
    private fun checkAndApplyMissedMowingEffects(
        currentTick: Int,
        yearTick: Int,
        plantable: Plantable,
        missingActions: MutableList<ActionType>
    ) {
        if (ActionType.MOWING in plantable.getRequiredActions(currentTick, yearTick)) {
            val plant = (plantable.plant ?: error("null assertion message")) as PlantationPlant
            plant.harvestEstimate =
                (plant.harvestEstimate * plant.plantType.mowingPenalty).let { floor(it).toInt() }
            missingActions.add(ActionType.MOWING)
            Logger.logHarvestEstimateChanged(plantable.id, plant.harvestEstimate, plant.plantType)
        }
    }

    /** Checks if cutting was missed and applies the corresponding penalty to the harvest estimate.
     *
     * @param currentTick The current tick in the game.
     * @param yearTick The current tick within the year (0-359).
     * @param plantable The plantable tile (field or plantation) to check.
     */
    private fun checkAndApplyMissedCuttingEffects(
        currentTick: Int,
        yearTick: Int,
        plantable: Plantable,
        missingActions: MutableList<ActionType>
    ) {
        if (ActionType.CUTTING in plantable.getRequiredActions(currentTick, yearTick)) {
            val plant = (plantable.plant ?: error("nul assertion message")) as PlantationPlant
            // Apply cutting penalty and round down to the nearest integer
            plant.harvestEstimate =
                (plant.harvestEstimate * plant.plantType.cuttingPenalty).let { floor(it).toInt() }
            missingActions.add(ActionType.CUTTING)
            Logger.logHarvestEstimateChanged(plantable.id, plant.harvestEstimate, plant.plantType)
        }
    }

    /** Checks if weeding was missed and applies the corresponding penalty to the harvest estimate.
     *
     * @param currentTick The current tick in the game.
     * @param yearTick The current tick within the year (0-359).
     * @param plantable The plantable tile (field or plantation) to check.
     */
    private fun checkAndApplyMissedWeedingEffects(
        currentTick: Int,
        yearTick: Int,
        plantable: Plantable,
        missingActions: MutableList<ActionType>
    ) {
        if (ActionType.WEEDING in plantable.getRequiredActions(currentTick, yearTick)) {
            val plant = (plantable.plant ?: error("null assertion")) as FieldPlant
            val fieldPlantType = plant.plantType
            plant.harvestEstimate =
                (plant.harvestEstimate * fieldPlantType.weedingPenalty).let { floor(it).toInt() }
            missingActions.add(ActionType.WEEDING)
            Logger.logHarvestEstimateChanged(plantable.id, plant.harvestEstimate, plant.plantType)
        }
    }

    /** Checks if irrigating was missed and applies the corresponding penalty to the harvest estimate.
     *
     * @param currentTick The current tick in the game.
     * @param yearTick The current tick within the year (0-359).
     * @param plantable The plantable tile (field or plantation) to check.
     * @param missingActions The list to add missing actions to.
     */
    private fun checkAndApplyMissedIrrigatingEffects(
        currentTick: Int,
        yearTick: Int,
        plantable: Plantable,
        missingActions: MutableList<ActionType>
    ) {
        if (ActionType.IRRIGATING in plantable.getRequiredActions(currentTick, yearTick)) {
            // Assuming there's an irrigatingPenalty property in the plant type
            missingActions.add(ActionType.IRRIGATING)
        }
    }

    /** Checks if harvesting was late and applies the corresponding penalty to the harvested amount.
     *
     * @param plantable The plantable tile (field or plantation) to check.
     */

    private fun checkAndApplyLateHarvestingEffects(plantable: Plantable, missingActions: MutableList<ActionType>) {
        if (plantable.harvestedAmountInSimulation.isEmpty()) return
        val plantTypes = plantable.harvestedAmountInSimulation.keys
        val harvestedAt = plantable.harvestedAtYearTick

        for (plantType in plantTypes) {
            if (harvestedAt !in plantType.harvestingWindow) {
                missingActions.add(ActionType.HARVESTING)
                val deficit = harvestedAt?.minus(plantType.harvestingWindow.max())
                val penalties = plantType.harvestPenalties

                val newAmount = when {
                    deficit == 1 && penalties.isNotEmpty() ->
                        floor((plantable.harvestedAmountInSimulation[plantType] ?: 0) * penalties[0]).toInt()
                    deficit == 2 && penalties.size > 1 ->
                        floor((plantable.harvestedAmountInSimulation[plantType] ?: 0) * penalties[1]).toInt()
                    deficit == 3 && penalties.size > 2 ->
                        floor((plantable.harvestedAmountInSimulation[plantType] ?: 0) * penalties[2]).toInt()
                    else -> 0
                }

                plantable.harvestedAmountInSimulation[plantType] = newAmount
                Logger.logHarvestEstimateChanged(plantable.id, newAmount, plantType)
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
                    newEstimate.coerceAtLeast(0.0).let { floor(it).toInt() }
            }
        }
    }

    private fun checkAndApplyMoistureEffects(plantable: Plantable) {
        val plant = plantable.plant ?: return
        val minMoist = plant.plantType.minMoisture
        val moisture = plantable.moisture
        if (moisture <= 0 && plant.harvestEstimate > 0) {
            plant.harvestEstimate = 0
            Logger.logHarvestEstimateChanged(plantable.id, 0, plant.plantType)
            return
        }
        if (moisture < minMoist) {
            val deficit = minMoist - moisture
            val steps = deficit / Constants.MOISTURE_PENALTY_HELPER
            if (steps > 0) {
                val perStepPenalty = plant.plantType.moisturePenaltyInGrams.toDouble()
                val reduction = steps * perStepPenalty
                plant.harvestEstimate =
                    (
                        plant.harvestEstimate -
                            reduction
                        ).coerceAtLeast(0.0).let { floor(it).toInt() }
                Logger.logHarvestEstimateChanged(plantable.id, plant.harvestEstimate, plant.plantType)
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
                    newEstimate.coerceAtLeast(0.0).let { floor(it).toInt() }
                Logger.logHarvestEstimateChanged(plantable.id, plant.harvestEstimate, plant.plantType)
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
            plant.harvestEstimate *= effect.let { floor(it).toInt() }
            Logger.logHarvestEstimateChanged(plantable.id, plant.harvestEstimate, plant.plantType)
        }
    }

    /** Checks and applies animal effects on the harvest estimate.
     *
     * @param plantable The plantable tile (field or plantation) to check.
     */
    private fun checkAndApplyAnimalEffects(plantable: Plantable) {
        val plant = plantable.plant ?: return
        for (effect in plant.animalEffects) {
            plant.harvestEstimate *= effect.let { floor(it).toInt() }
            Logger.logHarvestEstimateChanged(plantable.id, plant.harvestEstimate, plant.plantType)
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
                val tile = tilemap.getTileById(field) ?: error("error")
                if (tile.type == TileType.VILLAGE) {
                    continue
                }
                val p = tile as Plantable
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
    private fun logMissingActionsInOrder(tileId: Int, missingActions: List<ActionType>) {
        if (missingActions.isEmpty()) return

        val actionOrder = listOf(
            ActionType.WEEDING,
            ActionType.CUTTING,
            ActionType.MOWING,
            ActionType.IRRIGATING,
            ActionType.HARVESTING
        )
        val orderedMissingActions = actionOrder.filter { it in missingActions }

        if (orderedMissingActions.isNotEmpty()) {
            Logger.logActionNotPerformed(tileId, orderedMissingActions)
        }
    }
}
