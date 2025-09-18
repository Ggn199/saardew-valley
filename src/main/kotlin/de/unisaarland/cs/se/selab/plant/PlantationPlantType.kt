package de.unisaarland.cs.se.selab.plant

// APPLE
val APPLE_HARVESTING_WINDOW = listOf(17, 19)
val APPLE_CUTTING_WINDOW = listOf(21, 24, 1, 2) // Nov-Feb
val APPLE_MOWING_TICKS = listOf(11, 17)        // Jun + Sep
val APPLE_POLLINATION = listOf(8, 9)           // Apr-May
const val APPLE_MIN_MOISTURE = 100
const val APPLE_MAX_SUNLIGHT = 50
const val APPLE_INITIAL_ESTIMATE = 1_700_000
val APPLE_HARVEST_PENALTIES = listOf(0.5, 0.0) // late harvest halves then 0
const val APPLE_ANIMAL_PENALTY = 0.2

// ALMOND
val ALMOND_HARVESTING_WINDOW = listOf(15, 19)  // Aug - early Oct
val ALMOND_CUTTING_WINDOW = listOf(21, 24, 1, 2)
val ALMOND_MOWING_TICKS = listOf(11, 17)
val ALMOND_POLLINATION = listOf(3, 4)          // Feb-Mar
const val ALMOND_MIN_MOISTURE = 400
const val ALMOND_MAX_SUNLIGHT = 130
const val ALMOND_INITIAL_ESTIMATE = 800_000
val ALMOND_HARVEST_PENALTIES = listOf(0.9, 0.0) // –10% then loss
const val ALMOND_ANIMAL_PENALTY = 0.15

// CHERRY
val CHERRY_HARVESTING_WINDOW = listOf(13, 14)  // Jul
val CHERRY_CUTTING_WINDOW = listOf(21, 24, 1, 2)
val CHERRY_MOWING_TICKS = listOf(11)           // Jun
val CHERRY_POLLINATION = listOf(8, 9)          // Apr-May
const val CHERRY_MIN_MOISTURE = 150
const val CHERRY_MAX_SUNLIGHT = 120
const val CHERRY_INITIAL_ESTIMATE = 1_200_000
val CHERRY_HARVEST_PENALTIES = listOf(0.3, 0.0) // –70% then loss
const val CHERRY_ANIMAL_PENALTY = 0.18

// GRAPE
val GRAPE_HARVESTING_WINDOW = listOf(17, 20)   // early Sept + 3 ticks
val GRAPE_CUTTING_WINDOW = listOf(14, 15)      // Jul-Aug
val GRAPE_MOWING_TICKS = listOf(7, 13)         // Apr + Jul
val GRAPE_POLLINATION = listOf(12, 13)         // Jun-Jul
const val GRAPE_MIN_MOISTURE = 250
const val GRAPE_MAX_SUNLIGHT = 150
const val GRAPE_INITIAL_ESTIMATE = 1_200_000
val GRAPE_HARVEST_PENALTIES = listOf(0.95, 0.9, 0.85) // –5% per tick for 3 ticks
const val GRAPE_ANIMAL_PENALTY = 0.2


enum class PlantationPlantType(
    override val harvestingWindow: List<Int>,
    val cuttingWindow: List<Int>,
    val mowingTicks: List<Int>,
    val pollinationTicks: List<Int>,
    override val initialHarvestEstimate: Int,
    override val harvestPenalties: List<Double>,
    override val animalAttackPenalty: Double,
    override val minMoisture: Int,
    override val maxSunlight: Int


) : PlantType {
    APPLE(
        harvestingWindow = APPLE_HARVESTING_WINDOW,
        cuttingWindow = APPLE_CUTTING_WINDOW,
        mowingTicks = APPLE_MOWING_TICKS,
        pollinationTicks = APPLE_POLLINATION,
        minMoisture = APPLE_MIN_MOISTURE,
        maxSunlight = APPLE_MAX_SUNLIGHT,
        initialHarvestEstimate = APPLE_INITIAL_ESTIMATE,
        harvestPenalties = APPLE_HARVEST_PENALTIES,
        animalAttackPenalty = APPLE_ANIMAL_PENALTY
    ),

    ALMOND(
        harvestingWindow = ALMOND_HARVESTING_WINDOW,
        cuttingWindow = ALMOND_CUTTING_WINDOW,
        mowingTicks = ALMOND_MOWING_TICKS,
        pollinationTicks = ALMOND_POLLINATION,
        minMoisture = ALMOND_MIN_MOISTURE,
        maxSunlight = ALMOND_MAX_SUNLIGHT,
        initialHarvestEstimate = ALMOND_INITIAL_ESTIMATE,
        harvestPenalties = ALMOND_HARVEST_PENALTIES,
        animalAttackPenalty = ALMOND_ANIMAL_PENALTY
    ),

    CHERRY(
        harvestingWindow = CHERRY_HARVESTING_WINDOW,
        cuttingWindow = CHERRY_CUTTING_WINDOW,
        mowingTicks = CHERRY_MOWING_TICKS,
        pollinationTicks = CHERRY_POLLINATION,
        minMoisture = CHERRY_MIN_MOISTURE,
        maxSunlight = CHERRY_MAX_SUNLIGHT,
        initialHarvestEstimate = CHERRY_INITIAL_ESTIMATE,
        harvestPenalties = CHERRY_HARVEST_PENALTIES,
        animalAttackPenalty = CHERRY_ANIMAL_PENALTY
    ),

    GRAPE(
        harvestingWindow = GRAPE_HARVESTING_WINDOW,
        cuttingWindow = GRAPE_CUTTING_WINDOW,
        mowingTicks = GRAPE_MOWING_TICKS,
        pollinationTicks = GRAPE_POLLINATION,
        minMoisture = GRAPE_MIN_MOISTURE,
        maxSunlight = GRAPE_MAX_SUNLIGHT,
        initialHarvestEstimate = GRAPE_INITIAL_ESTIMATE,
        harvestPenalties = GRAPE_HARVEST_PENALTIES,
        animalAttackPenalty = GRAPE_ANIMAL_PENALTY
    )

}
