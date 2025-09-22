package de.unisaarland.cs.se.selab.plant
import de.unisaarland.cs.se.selab.Constants

/**
 * PlantationPlantType represents the different types of plants that can be grown in plantations.
 */
enum class PlantationPlantType(
    // override val harvestingWindow: List<Int>,
    val cuttingWindow: List<Int>,
    val mowingTicks: List<Int>,
    val pollinationTicks: List<Int>,
    val mowingPenalty: Double = 0.9,
    val cuttingPenalty: Double = 0.5,
    // override val initialHarvestEstimate: Double,
    // override val harvestPenalties: List<Double>,
    // override val animalAttackPenalty: Double,
    // override val minMoisture: Int,
    // override val maxSunlight: Int

) : PlantType {
    APPLE(
        // harvestingWindow = Constants.APPLE_HARVESTING_WINDOW,
        cuttingWindow = Constants.APPLE_CUTTING_WINDOW,
        mowingTicks = Constants.APPLE_MOWING_TICKS,
        pollinationTicks = Constants.APPLE_POLLINATION,
        // minMoisture = Constants.APPLE_MIN_MOISTURE,
        // maxSunlight = Constants.APPLE_MAX_SUNLIGHT,
        // initialHarvestEstimate = Constants.APPLE_INITIAL_ESTIMATE,
        // harvestPenalties = Constants.APPLE_HARVEST_PENALTIES,
        // animalAttackPenalty = Constants.APPLE_ANIMAL_PENALTY
    ) {
        override val harvestingWindow: List<Int>
            get() = Constants.APPLE_HARVESTING_WINDOW
        override val minMoisture: Int
            get() = Constants.APPLE_MIN_MOISTURE
        override val maxSunlight: Int
            get() = Constants.APPLE_MAX_SUNLIGHT
        override val initialHarvestEstimate: Double
            get() = Constants.APPLE_INITIAL_ESTIMATE
        override val animalAttackPenalty: Double
            get() = Constants.APPLE_ANIMAL_PENALTY
        override val harvestPenalties: List<Double>
            get() = Constants.APPLE_HARVEST_PENALTIES
    },

    ALMOND(
        // harvestingWindow = Constants.ALMOND_HARVESTING_WINDOW,
        cuttingWindow = Constants.ALMOND_CUTTING_WINDOW,
        mowingTicks = Constants.ALMOND_MOWING_TICKS,
        pollinationTicks = Constants.ALMOND_POLLINATION,
        // minMoisture = Constants.ALMOND_MIN_MOISTURE,
        // maxSunlight = Constants.ALMOND_MAX_SUNLIGHT,
        // initialHarvestEstimate = Constants.ALMOND_INITIAL_ESTIMATE,
        // harvestPenalties = Constants.ALMOND_HARVEST_PENALTIES,
        // animalAttackPenalty = Constants.ALMOND_ANIMAL_PENALTY
    ) {
        override val harvestingWindow: List<Int>
            get() = Constants.ALMOND_HARVESTING_WINDOW
        override val minMoisture: Int
            get() = Constants.ALMOND_MIN_MOISTURE
        override val maxSunlight: Int
            get() = Constants.ALMOND_MAX_SUNLIGHT
        override val initialHarvestEstimate: Double
            get() = Constants.ALMOND_INITIAL_ESTIMATE
        override val animalAttackPenalty: Double
            get() = Constants.ALMOND_ANIMAL_PENALTY
        override val harvestPenalties: List<Double>
            get() = Constants.ALMOND_HARVEST_PENALTIES
    },

    CHERRY(
        // harvestingWindow = Constants.CHERRY_HARVESTING_WINDOW,
        cuttingWindow = Constants.CHERRY_CUTTING_WINDOW,
        mowingTicks = Constants.CHERRY_MOWING_TICKS,
        pollinationTicks = Constants.CHERRY_POLLINATION,
        // minMoisture = Constants.CHERRY_MIN_MOISTURE,
        // maxSunlight = Constants.CHERRY_MAX_SUNLIGHT,
        // initialHarvestEstimate = Constants.CHERRY_INITIAL_ESTIMATE,
        // harvestPenalties = Constants.CHERRY_HARVEST_PENALTIES,
        // animalAttackPenalty = Constants.CHERRY_ANIMAL_PENALTY
    ) {
        override val harvestingWindow: List<Int>
            get() = Constants.CHERRY_HARVESTING_WINDOW
        override val minMoisture: Int
            get() = Constants.CHERRY_MIN_MOISTURE
        override val maxSunlight: Int
            get() = Constants.CHERRY_MAX_SUNLIGHT
        override val initialHarvestEstimate: Double
            get() = Constants.CHERRY_INITIAL_ESTIMATE
        override val animalAttackPenalty: Double
            get() = Constants.CHERRY_ANIMAL_PENALTY
        override val harvestPenalties: List<Double>
            get() = Constants.CHERRY_HARVEST_PENALTIES
    },

    GRAPE(
        // harvestingWindow = Constants.GRAPE_HARVESTING_WINDOW,
        cuttingWindow = Constants.GRAPE_CUTTING_WINDOW,
        mowingTicks = Constants.GRAPE_MOWING_TICKS,
        pollinationTicks = Constants.GRAPE_POLLINATION,
        // minMoisture = Constants.GRAPE_MIN_MOISTURE,
        // maxSunlight = Constants.GRAPE_MAX_SUNLIGHT,
        // initialHarvestEstimate = Constants.GRAPE_INITIAL_ESTIMATE,
        // harvestPenalties = Constants.GRAPE_HARVEST_PENALTIES,
        // animalAttackPenalty = Constants.GRAPE_ANIMAL_PENALTY
    ) {
        override val harvestingWindow: List<Int>
            get() = Constants.GRAPE_HARVESTING_WINDOW
        override val minMoisture: Int
            get() = Constants.GRAPE_MIN_MOISTURE
        override val maxSunlight: Int
            get() = Constants.GRAPE_MAX_SUNLIGHT
        override val initialHarvestEstimate: Double
            get() = Constants.GRAPE_INITIAL_ESTIMATE
        override val animalAttackPenalty: Double
            get() = Constants.GRAPE_ANIMAL_PENALTY
        override val harvestPenalties: List<Double>
            get() = Constants.GRAPE_HARVEST_PENALTIES
    }
}
