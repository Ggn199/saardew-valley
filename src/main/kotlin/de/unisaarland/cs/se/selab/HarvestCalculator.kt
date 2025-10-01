package de.unisaarland.cs.se.selab

import de.unisaarland.cs.se.selab.farm.Farm
import de.unisaarland.cs.se.selab.map.Plantable
import de.unisaarland.cs.se.selab.map.PlantableState
import de.unisaarland.cs.se.selab.map.TileMap
import de.unisaarland.cs.se.selab.map.TileType
import de.unisaarland.cs.se.selab.plant.FieldPlant
import de.unisaarland.cs.se.selab.plant.FieldPlantType
import de.unisaarland.cs.se.selab.plant.Plant
import de.unisaarland.cs.se.selab.plant.PlantType
import de.unisaarland.cs.se.selab.plant.PlantationPlant
import de.unisaarland.cs.se.selab.plant.PlantationPlantType
import kotlin.collections.forEach
import kotlin.math.floor
import kotlin.math.pow
import kotlin.sequences.forEach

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

    /** Initializes the simulation by setting initial harvest estimates for plantations. */
    fun setInitialHarvestEstimatesPlantations(yearTick: Int, farms: List<Farm>) {
        farms.asSequence()
            .flatMap { it.plantations.asSequence() }
            .sorted()
            .forEach { tileId ->
                val tile = tilemap.getTileById(tileId) ?: return@forEach
                val plantable = tile as? Plantable ?: return@forEach
                checkAndApplyLateHarvestPenalties(plantable, yearTick, true)
            }
    }

    /** Updates the harvest estimates for all plantables in the tilemap.
     *
     * @param yearTick The current tick within the year (0-359).
     */
    private fun checkAndApplyLateHarvestPenalties(
        plantable: Plantable,
        yearTick: Int,
        startOfSim: Boolean = false
    ) {
        val yearTickRounded = yearTick % Constants.MAX_YEAR_TICKS
        val plant = plantable.plant ?: return
        val plantType = plant.plantType
        val resetTick = if (plantType is FieldPlantType) {
            plantType.sowingWindow.minOrNull() ?: return
        } else {
            Constants.NOVEMBER_FIRST_HALF
        }
        val maxHarvestTick = plantType.harvestingWindow.maxOrNull() ?: return
        if (isYearTickInHarvestWindow(yearTickRounded, resetTick, maxHarvestTick)) return
        val penalties = plantType.harvestPenalties
        val lateHarvestWindowSize = penalties.size
        val lateHarvestWindow = List(lateHarvestWindowSize) { (maxHarvestTick + it + 1) % Constants.MAX_YEAR_TICKS }
        if (yearTickRounded in lateHarvestWindow) {
            val delay = lateHarvestWindow.indexOf(yearTickRounded)
            if (startOfSim) {
                repeat(delay + 1) { i ->
                    plant.harvestEstimate = floor(plant.harvestEstimate * penalties[i]).toInt().coerceAtLeast(0)
                }
            } else {
                plant.harvestEstimate = floor(plant.harvestEstimate * penalties[delay]).toInt().coerceAtLeast(0)
            }
        } else {
            plant.harvestEstimate = 0
            if (plantable.type == TileType.FIELD) {
                plantable.plant = null
                plantable.state = PlantableState.FALLOW
                plantable.fallowForTicks = Constants.FALLOW_DURATION
            }
        }
    }
    private fun isYearTickInHarvestWindow(
        yearTick: Int,
        resetTick: Int,
        maxHarvestTick: Int
    ): Boolean {
        return if (resetTick < maxHarvestTick) {
            yearTick in (resetTick + 1)..maxHarvestTick
        } else {
            yearTick in (resetTick + 1)..Constants.MAX_YEAR_TICKS || yearTick in 0..maxHarvestTick
        }
    }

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
        checkAndApplyLateSowingEffects(plantable, yearTick)

        // Common effects
        checkAndApplySunlightEffects(plantable)
        checkAndApplyMoistureEffects(plantable)

        // Field-specific missed action
        checkAndApplyMissedWeedingEffects(currentTick, yearTick, plantable)

        // Late/missed harvesting
        checkAndApplyLateHarvestPenalties(plantable, (yearTick + 1) % Constants.MAX_YEAR_TICKS)

        // Other shared effects
        checkAndApplyPollinationEffects(plantable)
        checkAndApplyAnimalEffects(plantable)

        val after = plantable.plant?.harvestEstimate
        if (before != after) {
            printMissedActions(currentTick, yearTick, plantable, before)
        }
        if (after != null) {
            printHarvestEstimatesChanged(plantable, before, after, yearTick)
        }

        if (
            plant.harvestEstimate == 0 &&
            plantable.type == TileType.FIELD
        ) {
            plantable.plant = null
            if (plantable.state != PlantableState.FALLOW) {
                plantable.state = PlantableState.FALLOW
                plantable.fallowForTicks = Constants.FALLOW_DURATION
            }
        }
    }

    private fun processPlantationPlantable(
        plantable: Plantable,
        plant: Plant,
        currentTick: Int,
        yearTick: Int
    ) {
        if (yearTick == Constants.NOVEMBER_FIRST_HALF) {
            if (plantable.state == PlantableState.DEAD) return
            plant.harvestEstimate = plant.plantType.initialHarvestEstimate
        }
        val before = plant.harvestEstimate

        // Common effects
        checkAndApplySunlightEffects(plantable)
        checkAndApplyMoistureEffects(plantable)

        // Action penalties: CUTTING -> MOWING -> HARVESTING
        checkAndApplyMissedCuttingEffects(yearTick, plantable)
        checkAndApplyMissedMowingEffects(currentTick, yearTick, plantable)
        checkAndApplyLateHarvestPenalties(plantable, yearTick + 1)

        // Other shared effects
        checkAndApplyPollinationEffects(plantable)
        checkAndApplyAnimalEffects(plantable)

        val after = plantable.plant?.harvestEstimate
        if (before != after) {
            printMissedActions(currentTick, yearTick, plantable, before)
        }
        if (after != null) {
            printHarvestEstimatesChanged(plantable, before, after, yearTick)
        }
    }

    private fun printHarvestEstimatesChanged(
        plantable: Plantable,
        currentEstimate: Int,
        estimateAfterEffects: Int,
        yearTick: Int
    ) {
        if (
            currentEstimate != estimateAfterEffects ||
            (yearTick == Constants.NOVEMBER_FIRST_HALF && plantable.type == TileType.PLANTATION)
        ) {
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

    private fun printMissedActions(currentTick: Int, yearTick: Int, plantable: Plantable, before: Int) {
        val missedActions = plantable.getMissedActions(currentTick, yearTick, before)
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
        }
    }

    /** Checks if cutting was missed and applies the corresponding penalty to the harvest estimate.
     * @param yearTick The current tick within the year (0-359).
     * @param plantable The plantable tile (field or plantation) to check.
     */
    private fun checkAndApplyMissedCuttingEffects(yearTick: Int, plantable: Plantable) {
        val plant = plantable.plant ?: return
        if (plant is PlantationPlant) {
            if (plant.alreadyCut) return
            if (yearTick == plant.plantType.cuttingWindow.last()) {
                val planta = (plantable.plant ?: error("null assertion message")) as PlantationPlant
                // Apply cutting penalty and round down to the nearest integer
                plant.harvestEstimate =
                    (plant.harvestEstimate * planta.plantType.cuttingPenalty).let { floor(it).toInt() }
            }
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
        }
    }

//    /** Checks if harvesting was late and applies the corresponding penalty to the harvested amount.
//     *
//     * @param plantable The plantable tile (field or plantation) to check.
//     */
//
//    private fun checkAndApplyLateHarvestingEffects(plantable: Plantable) {
//        val map = plantable.harvestedAmountInSimulation
//        if (map.isEmpty()) return
//
//        val harvestedAt = plantable.harvestedAtYearTick ?: return
//
//        fun lateDeficit(plantType: PlantType, harvestedAtTick: Int): Int? {
//            val maxTick = plantType.harvestingWindow.maxOrNull() ?: return null
//            return if (harvestedAtTick > maxTick) harvestedAtTick - maxTick else null
//        }
//
//        fun applyPenalty(amount: Int, plantType: PlantType, deficit: Int): Int {
//            // penalties[0] applies at deficit==1, penalties[1] at deficit==2, etc.
//            val penalties = plantType.harvestPenalties
//            return when {
//                deficit <= 0 -> amount
//                deficit <= penalties.size -> floor(amount * penalties[deficit - 1]).toInt().coerceAtLeast(0)
//                else -> 0 // beyond defined late-window → total loss (fits WHEAT/OAT rules)
//            }
//        }
//
//        // iterate over snapshot to avoid concurrent modification pitfalls
//        for ((ptype, amount) in map.toMap()) {
//            val deficit = lateDeficit(ptype, harvestedAt) ?: continue
//            map[ptype] = applyPenalty(amount, ptype, deficit)
//        }
//    }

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
                val harvestEstimate = plant.harvestEstimate.toDouble()
                val newEstimate = loopSunlightEffects(harvestEstimate, steps, factor)
                plant.harvestEstimate = newEstimate.toInt()
            }
        }
    }

    private fun loopSunlightEffects(
        harvestEstimate: Double,
        steps: Int,
        factor: Double
    ): Double {
        var newEstimate = harvestEstimate
        repeat(steps) {
            newEstimate *= factor
            newEstimate = floor(newEstimate.coerceAtLeast(0.0))
        }
        return newEstimate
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
                val perStepPenalty = plant.plantType.moisturePenaltyInGrams
                val reduction = steps * perStepPenalty

                plant.harvestEstimate += reduction
                plant.harvestEstimate = plant.harvestEstimate.coerceAtLeast(0)
            }
        }
    }

    /** Checks and applies late sowing effects on the harvest estimate for field plants.
     *
     * @param plantable The plantable tile (field) to check.
     */
    private fun checkAndApplyLateSowingEffects(plantable: Plantable, yearTick: Int) {
        if (plantable.type == TileType.FIELD) {
            val plant = plantable.plant ?: return
            val fieldPlantType = plant.plantType as FieldPlantType
            val penalty = fieldPlantType.lateSowingPenalty
            val sowedAt = (plant as FieldPlant).sowedAtTick
            if (sowedAt == yearTick && sowedAt !in fieldPlantType.sowingWindow) {
                val deficit = sowedAt - fieldPlantType.sowingWindow.max()
                val newEstimate = plant.harvestEstimate * penalty.pow(deficit)
                plant.harvestEstimate =
                    newEstimate.coerceAtLeast(0.0).let { floor(it).toInt() }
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
            plant.harvestEstimate = (plant.harvestEstimate * (1 + (effect / Constants.HUNDRED)))
                .let { floor(it).toInt() }
        }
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
// 1. Calculate per-farm totals
        for (farm in farms.sortedBy { it.id }) {
            val farmHarvestedTotal = (farm.fields + farm.plantations)
                .mapNotNull { tilemap.getTileById(it) as? Plantable }
                .sumOf { it.harvestedAmountInSimulation.values.sum() }
            Logger.logStatisticsForEachFarm(farm.id, farmHarvestedTotal)
        }

        val allPlantables = farms.flatMap { it.fields + it.plantations }
            .mapNotNull { tilemap.getTileById(it) as? Plantable }

        val plantTypeTotals = mutableMapOf<PlantType, Int>().apply {
            FieldPlantType.entries.forEach { this[it] = 0 }
            PlantationPlantType.entries.forEach { this[it] = 0 }
        }
        for (plantable in allPlantables) {
            for ((type, amount) in plantable.harvestedAmountInSimulation) {
                plantTypeTotals[type] = (plantTypeTotals[type] ?: 0) + amount
            }
        }
        for ((type, total) in plantTypeTotals) {
            Logger.logStatisticsTotalHarvestedAmountForEachPlantType(type, total)
        }

// 3. Calculate total harvest estimate still in fields and plantations
        val totalHarvestEstimate = allPlantables.sumOf { it.plant?.harvestEstimate ?: 0 }
        Logger.logStatisticsTotalHarvestEstimateInMap(totalHarvestEstimate)
    }
}
