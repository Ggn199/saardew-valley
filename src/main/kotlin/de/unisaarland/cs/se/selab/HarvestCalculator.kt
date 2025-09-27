package de.unisaarland.cs.se.selab

import de.unisaarland.cs.se.selab.farm.Farm
import de.unisaarland.cs.se.selab.map.Plantable
import de.unisaarland.cs.se.selab.map.TileMap
import de.unisaarland.cs.se.selab.map.TileType
import de.unisaarland.cs.se.selab.plant.FieldPlant
import de.unisaarland.cs.se.selab.plant.FieldPlantType
import de.unisaarland.cs.se.selab.plant.Plant
import de.unisaarland.cs.se.selab.plant.PlantType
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
        farms.asSequence()
            .flatMap { (it.fields + it.plantations).asSequence() }
            .sorted()
            .forEach { tileId ->
                val tile = tilemap.getTileById(tileId) ?: return@forEach
                if (tile.type == TileType.VILLAGE) return@forEach

                val plantable = tile as? Plantable ?: return@forEach
                val plant = plantable.plant ?: return@forEach

                if (plant.plantType is FieldPlantType) {
                    processFieldPlantable(plantable, plant, currentTick, yearTick)
                } else {
                    processPlantationPlantable(plantable, plant, currentTick, yearTick)
                }

                printMissedActions(currentTick, yearTick, plantable)
            }
    }

    private fun processFieldPlantable(
        plantable: Plantable,
        plant: Plant,
        currentTick: Int,
        yearTick: Int
    ) {
        val before = plant.harvestEstimate

        // Late SOWING first
        checkAndApplyLateSowingEffects(plantable)

        // Common effects
        checkAndApplySunlightEffects(plantable)
        checkAndApplyMoistureEffects(plantable)

        // Field-specific missed action
        checkAndApplyMissedWeedingEffects(currentTick, yearTick, plantable)

        // Late/missed harvesting
        checkAndApplyLateHarvestingEffects(plantable)

        // Other shared effects
        checkAndApplyPollinationEffects(plantable)
        checkAndApplyAnimalEffects(plantable)

        val after = plant.harvestEstimate
        printHarvestEstimatesChanged(plantable, before, after)
    }

    private fun processPlantationPlantable(
        plantable: Plantable,
        plant: Plant,
        currentTick: Int,
        yearTick: Int
    ) {
        val before = plant.harvestEstimate

        // Common effects
        checkAndApplySunlightEffects(plantable)
        checkAndApplyMoistureEffects(plantable)

        // Action penalties: CUTTING -> MOWING -> HARVESTING
        checkAndApplyMissedCuttingEffects(currentTick, yearTick, plantable)
        checkAndApplyMissedMowingEffects(currentTick, yearTick, plantable)
        checkAndApplyLateHarvestingEffects(plantable)

        // Other shared effects
        checkAndApplyPollinationEffects(plantable)
        checkAndApplyAnimalEffects(plantable)

        val after = plant.harvestEstimate
        printHarvestEstimatesChanged(plantable, before, after)
    }

    private fun printHarvestEstimatesChanged(
        plantable: Plantable,
        currentEstimate: Int,
        estimateAfterEffects: Int
    ) {
        if (currentEstimate != estimateAfterEffects) {
            plantable.plant?.let { plant ->
                Logger.logHarvestEstimateChanged(
                    plantable.id,
                    estimateAfterEffects,
                    plant.plantType
                )
            }
        }
    }

    // private fun printHarvestEstimatesChanged(plantable: Plantable) {
    //    if (plantable.plant == null && plantable.harvestedAmountInTick != 0) return
    // }

    private fun printMissedActions(currentTick: Int, yearTick: Int, plantable: Plantable) {
        val missedActions = plantable.getRequiredActions(currentTick, yearTick)
        if (missedActions.isNotEmpty()) {
            val sortedMissedActions = missedActions.sortedBy { action ->
                when (action) {
                    ActionType.WEEDING -> Constants.ZERO
                    ActionType.CUTTING -> Constants.ONE
                    ActionType.MOWING -> Constants.TWO
                    ActionType.IRRIGATING -> Constants.THREE
                    ActionType.HARVESTING -> Constants.FOUR
                    else -> Int.MAX_VALUE
                }
            }
            Logger.logActionNotPerformed(plantable.id, sortedMissedActions)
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
                (plant.harvestEstimate * plant.plantType.mowingPenalty).let { floor(it).toInt() }
            Logger.logHarvestEstimateChanged(plantable.id, plant.harvestEstimate, plant.plantType)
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
                (plant.harvestEstimate * plant.plantType.cuttingPenalty).let { floor(it).toInt() }
            Logger.logHarvestEstimateChanged(plantable.id, plant.harvestEstimate, plant.plantType)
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
                (plant.harvestEstimate * fieldPlantType.weedingPenalty).let { floor(it).toInt() }
            Logger.logHarvestEstimateChanged(plantable.id, plant.harvestEstimate, plant.plantType)
        }
    }

    /** Checks if harvesting was late and applies the corresponding penalty to the harvested amount.
     *
     * @param plantable The plantable tile (field or plantation) to check.
     */

    private fun checkAndApplyLateHarvestingEffects(plantable: Plantable) {
        val map = plantable.harvestedAmountInSimulation
        if (map.isEmpty()) return

        val harvestedAt = plantable.harvestedAtYearTick ?: return

        fun lateDeficit(plantType: PlantType, harvestedAtTick: Int): Int? {
            val maxTick = plantType.harvestingWindow.maxOrNull() ?: return null
            return if (harvestedAtTick > maxTick) harvestedAtTick - maxTick else null
        }

        fun applyPenalty(amount: Int, plantType: PlantType, deficit: Int): Int {
            // penalties[0] applies at deficit==1, penalties[1] at deficit==2, etc.
            val penalties = plantType.harvestPenalties
            return when {
                deficit <= 0 -> amount
                deficit <= penalties.size -> floor(amount * penalties[deficit - 1]).toInt().coerceAtLeast(0)
                else -> 0 // beyond defined late-window → total loss (fits WHEAT/OAT rules)
            }
        }

        // iterate over snapshot to avoid concurrent modification pitfalls
        for ((ptype, amount) in map.toMap()) {
            val deficit = lateDeficit(ptype, harvestedAt) ?: continue
            map[ptype] = applyPenalty(amount, ptype, deficit)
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
                Logger.logHarvestEstimateChanged(plantable.id, plant.harvestEstimate, plant.plantType)
            }
        }
    }

    private fun checkAndApplyMoistureEffects(plantable: Plantable) {
        val plant = plantable.plant ?: return
        val minMoist = plant.plantType.minMoisture
        val moisture = plantable.moisture
        if (moisture <= 0) {
            plant.harvestEstimate = 0
            if (plantable.type == TileType.FIELD) {
                plantable.plant = null
            }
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
        var effects = 1.0
        for (effect in plant.pollinatedEffects) {
            effects += effect
        }
        plant.harvestEstimate = (plant.harvestEstimate * effects).let { floor(it).toInt() }
    }

    /** Checks and applies animal effects on the harvest estimate.
     *
     * @param plantable The plantable tile (field or plantation) to check.
     */
    private fun checkAndApplyAnimalEffects(plantable: Plantable) {
        val plant = plantable.plant ?: return
        for (effect in plant.animalEffects) {
            plant.harvestEstimate = (plant.harvestEstimate * effect).let { floor(it).toInt() }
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
}
