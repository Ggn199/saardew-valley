package de.unisaarland.cs.se.selab.plant

import de.unisaarland.cs.se.selab.Constants

/** Different types of plants that can be planted in fields.
 *
 * Each plant type has its own characteristics, such as sowing window, weeding ticks, pollination period,
 * harvesting window, and penalties for various factors affecting the harvest.
 */
/**
 * FieldPlantType represents the different types of plants that can be grown in fields.
 *
 * Each plant type has specific characteristics such as sowing window, weeding requirements,
 * pollination periods, and penalties for various farming activities.
 */

enum class FieldPlantType(
    // override val harvestingWindow: List<Int>,
    val sowingWindow: List<Int>,
    val weedingTicks: List<Int>,
    val weedingStep: Int?,
    val pollinationRelativeToSowing: List<Int>,
    // override val minMoisture: Int,
    // override val maxSunlight: Int,
    // override val initialHarvestEstimate: Int,
    // override val harvestPenalties: List<Double>,
    // override val animalAttackPenalty: Double,
    // override val sunlightPenalty: Double = DEFAULT_SUNLIGHT_PENALTY,
    // override val moisturePenaltyInGrams: Int = DEFAULT_MOISTURE_PENALTY_GRAMS,
    val weedingPenalty: Double = Constants.DEFAULT_WEEDING_PENALTY,
    val lateSowingPenalty: Double = Constants.DEFAULT_LATE_SOWING_PENALTY,

) : PlantType {

    POTATO(
        //  harvestingWindow = POTATO_HARVESTING_WINDOW,
        sowingWindow = Constants.POTATO_SOWING_WINDOW,
        weedingTicks = Constants.POTATO_WEEDING_TICKS,
        weedingStep = Constants.POTATO_WEEDING_STEP,
        pollinationRelativeToSowing = Constants.POTATO_POLLINATION,
        // minMoisture = POTATO_MIN_MOISTURE,
        // maxSunlight = POTATO_MAX_SUNLIGHT,
        // initialHarvestEstimate = POTATO_INITIAL_ESTIMATE,
        // harvestPenalties = POTATO_HARVEST_PENALTIES,
        // animalAttackPenalty = POTATO_ANIMAL_PENALTY
    ) {
        override val harvestingWindow: List<Int>
            get() = Constants.POTATO_HARVESTING_WINDOW
        override val minMoisture: Int
            get() = Constants.POTATO_MIN_MOISTURE
        override val maxSunlight: Int
            get() = Constants.POTATO_MAX_SUNLIGHT
        override val initialHarvestEstimate: Double
            get() = Constants.POTATO_INITIAL_ESTIMATE
        override val animalAttackPenalty: Double
            get() = Constants.POTATO_ANIMAL_PENALTY
        override val harvestPenalties: List<Double>
            get() = Constants.POTATO_HARVEST_PENALTIES
    },

    WHEAT(
        // harvestingWindow = WHEAT_HARVESTING_WINDOW,
        sowingWindow = Constants.WHEAT_SOWING_WINDOW,
        weedingTicks = Constants.WHEAT_WEEDING_TICKS,
        weedingStep = Constants.WHEAT_WEEDING_STEP,
        pollinationRelativeToSowing = Constants.WHEAT_POLLINATION,
        // minMoisture = WHEAT_MIN_MOISTURE,
        // maxSunlight = WHEAT_MAX_SUNLIGHT,
        // initialHarvestEstimate = WHEAT_INITIAL_ESTIMATE,
        // harvestPenalties = WHEAT_HARVEST_PENALTIES,
        // animalAttackPenalty = WHEAT_ANIMAL_PENALTY
    ) {
        override val harvestingWindow: List<Int>
            get() = Constants.WHEAT_HARVESTING_WINDOW
        override val minMoisture: Int
            get() = Constants.WHEAT_MIN_MOISTURE
        override val maxSunlight: Int
            get() = Constants.WHEAT_MAX_SUNLIGHT
        override val initialHarvestEstimate: Double
            get() = Constants.WHEAT_INITIAL_ESTIMATE
        override val animalAttackPenalty: Double
            get() = Constants.WHEAT_ANIMAL_PENALTY
        override val harvestPenalties: List<Double>
            get() = Constants.WHEAT_HARVEST_PENALTIES
    },

    OAT(
        // harvestingWindow = OAT_HARVESTING_WINDOW,
        sowingWindow = Constants.OAT_SOWING_WINDOW,
        weedingTicks = Constants.OAT_WEEDING_TICKS,
        weedingStep = Constants.OAT_WEEDING_STEP,
        pollinationRelativeToSowing = Constants.OAT_POLLINATION,
        // minMoisture = OAT_MIN_MOISTURE,
        // maxSunlight = OAT_MAX_SUNLIGHT,
        // initialHarvestEstimate = OAT_INITIAL_ESTIMATE,
        // harvestPenalties = OAT_HARVEST_PENALTIES,
        // animalAttackPenalty = OAT_ANIMAL_PENALTY
    ) {
        override val harvestingWindow: List<Int>
            get() = Constants.OAT_HARVESTING_WINDOW
        override val minMoisture: Int
            get() = Constants.OAT_MIN_MOISTURE
        override val maxSunlight: Int
            get() = Constants.OAT_MAX_SUNLIGHT
        override val initialHarvestEstimate: Double
            get() = Constants.OAT_INITIAL_ESTIMATE
        override val animalAttackPenalty: Double
            get() = Constants.OAT_ANIMAL_PENALTY
        override val harvestPenalties: List<Double>
            get() = Constants.OAT_HARVEST_PENALTIES
    },

    PUMPKIN(
        // harvestingWindow = PUMPKIN_HARVESTING_WINDOW,
        sowingWindow = Constants.PUMPKIN_SOWING_WINDOW,
        weedingTicks = Constants.PUMPKIN_WEEDING_TICKS,
        weedingStep = Constants.PUMPKIN_WEEDING_STEP,
        pollinationRelativeToSowing = Constants.PUMPKIN_POLLINATION,
        // minMoisture = PUMPKIN_MIN_MOISTURE,
        // maxSunlight = PUMPKIN_MAX_SUNLIGHT,
        // initialHarvestEstimate = PUMPKIN_INITIAL_ESTIMATE,
        // harvestPenalties = PUMPKIN_HARVEST_PENALTIES,
        // animalAttackPenalty = PUMPKIN_ANIMAL_PENALTY
    ) {
        override val harvestingWindow: List<Int>
            get() = Constants.PUMPKIN_HARVESTING_WINDOW
        override val minMoisture: Int
            get() = Constants.PUMPKIN_MIN_MOISTURE
        override val maxSunlight: Int
            get() = Constants.PUMPKIN_MAX_SUNLIGHT
        override val initialHarvestEstimate: Double
            get() = Constants.PUMPKIN_INITIAL_ESTIMATE
        override val animalAttackPenalty: Double
            get() = Constants.PUMPKIN_ANIMAL_PENALTY
        override val harvestPenalties: List<Double>
            get() = Constants.PUMPKIN_HARVEST_PENALTIES
    }
}
