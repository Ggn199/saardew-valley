package de.unisaarland.cs.se.selab.plant


    const val DEFAULT_WEEDING_PENALTY = 0.9
    const val DEFAULT_LATE_SOWING_PENALTY = 0.8
    // POTATO
    val POTATO_HARVESTING_WINDOW = listOf(17, 18, 19, 20) // Sept-Oct
    val POTATO_SOWING_WINDOW = listOf(7, 8, 9, 10)      // Apr-May
    val POTATO_WEEDING_TICKS = listOf<Int>()           // handled by step
    const val POTATO_WEEDING_STEP = 2
    val POTATO_POLLINATION = listOf(3)            // 3 ticks after sowing
    const val POTATO_MIN_MOISTURE = 500
    const val POTATO_MAX_SUNLIGHT = 130
    const val POTATO_INITIAL_ESTIMATE = 1_000_000
    val POTATO_HARVEST_PENALTIES = emptyList<Double>() // harvest lost after frost
    const val POTATO_ANIMAL_PENALTY = 0.15

    // WHEAT
    val WHEAT_HARVESTING_WINDOW = listOf(11, 13)  // Jun - early Jul
    val WHEAT_SOWING_WINDOW = listOf(19, 20)      // Oct
    val WHEAT_WEEDING_TICKS = listOf<Int>(3, 9)        // after sowing
    val WHEAT_WEEDING_STEP = null
    val WHEAT_POLLINATION = listOf(9)             // May self-pollinates
    const val WHEAT_MIN_MOISTURE = 450
    const val WHEAT_MAX_SUNLIGHT = 90
    const val WHEAT_INITIAL_ESTIMATE = 1_500_000
    val WHEAT_HARVEST_PENALTIES = listOf(0.8, 0.0) // -20% each tick, then 0
    const val WHEAT_ANIMAL_PENALTY = 0.2

    // OAT
    val OAT_HARVESTING_WINDOW = listOf(13, 16)    // Jul-Aug
    val OAT_SOWING_WINDOW = listOf(6)             // late Mar
    val OAT_WEEDING_TICKS = listOf(1, 2, 3)       // first 3 ticks after sowing
    val OAT_WEEDING_STEP = null
    val OAT_POLLINATION = listOf<Int>()                // self-pollinates
    const val OAT_MIN_MOISTURE = 300
    const val OAT_MAX_SUNLIGHT = 90
    const val OAT_INITIAL_ESTIMATE = 1_200_000
    val OAT_HARVEST_PENALTIES = listOf(0.8, 0.0)  // same as wheat
    const val OAT_ANIMAL_PENALTY = 0.18

    // PUMPKIN
    val PUMPKIN_HARVESTING_WINDOW = listOf(17, 20) // Sept-Oct
    val PUMPKIN_SOWING_WINDOW = listOf(9, 12)      // May-Jun
    val PUMPKIN_WEEDING_TICKS = listOf<Int>()           // handled by step
    const val PUMPKIN_WEEDING_STEP = 2
    val PUMPKIN_POLLINATION = listOf(2)            // 2 ticks after sowing
    const val PUMPKIN_MIN_MOISTURE = 600
    const val PUMPKIN_MAX_SUNLIGHT = 120
    const val PUMPKIN_INITIAL_ESTIMATE = 500_000
    val PUMPKIN_HARVEST_PENALTIES = emptyList<Double>() // frost kills
    const val PUMPKIN_ANIMAL_PENALTY = 0.25


enum class FieldPlantType(
    override val harvestingWindow: List<Int>,
    val sowingWindow: List<Int>,
    val weedingTicks: List<Int>,
    val weedingStep: Int?,
    val pollinationRelativeToSowing: List<Int>,
    override val minMoisture: Int,
    override val maxSunlight: Int,
    override val initialHarvestEstimate: Int,
    override val harvestPenalties: List<Double>,
    override val animalAttackPenalty: Double,
    override val sunlightPenalty: Double = DEFAULT_SUNLIGHT_PENALTY,
    override val moisturePenaltyInGrams: Int = DEFAULT_MOISTURE_PENALTY_GRAMS,
    val weedingPenalty: Double = DEFAULT_WEEDING_PENALTY,
    val lateSowingPenalty: Double = DEFAULT_LATE_SOWING_PENALTY
) : PlantType {

    POTATO(
        harvestingWindow = POTATO_HARVESTING_WINDOW,
        sowingWindow = POTATO_SOWING_WINDOW,
        weedingTicks = POTATO_WEEDING_TICKS,
        weedingStep = POTATO_WEEDING_STEP,
        pollinationRelativeToSowing = POTATO_POLLINATION,
        minMoisture = POTATO_MIN_MOISTURE,
        maxSunlight = POTATO_MAX_SUNLIGHT,
        initialHarvestEstimate = POTATO_INITIAL_ESTIMATE,
        harvestPenalties = POTATO_HARVEST_PENALTIES,
        animalAttackPenalty = POTATO_ANIMAL_PENALTY
    ),

    WHEAT(
        harvestingWindow = WHEAT_HARVESTING_WINDOW,
        sowingWindow = WHEAT_SOWING_WINDOW,
        weedingTicks = WHEAT_WEEDING_TICKS,
        weedingStep = WHEAT_WEEDING_STEP,
        pollinationRelativeToSowing = WHEAT_POLLINATION,
        minMoisture = WHEAT_MIN_MOISTURE,
        maxSunlight = WHEAT_MAX_SUNLIGHT,
        initialHarvestEstimate = WHEAT_INITIAL_ESTIMATE,
        harvestPenalties = WHEAT_HARVEST_PENALTIES,
        animalAttackPenalty = WHEAT_ANIMAL_PENALTY
    ),

    OAT(
        harvestingWindow = OAT_HARVESTING_WINDOW,
        sowingWindow = OAT_SOWING_WINDOW,
        weedingTicks = OAT_WEEDING_TICKS,
        weedingStep = OAT_WEEDING_STEP,
        pollinationRelativeToSowing = OAT_POLLINATION,
        minMoisture = OAT_MIN_MOISTURE,
        maxSunlight = OAT_MAX_SUNLIGHT,
        initialHarvestEstimate = OAT_INITIAL_ESTIMATE,
        harvestPenalties = OAT_HARVEST_PENALTIES,
        animalAttackPenalty = OAT_ANIMAL_PENALTY
    ),

    PUMPKIN(
        harvestingWindow = PUMPKIN_HARVESTING_WINDOW,
        sowingWindow = PUMPKIN_SOWING_WINDOW,
        weedingTicks = PUMPKIN_WEEDING_TICKS,
        weedingStep = PUMPKIN_WEEDING_STEP,
        pollinationRelativeToSowing = PUMPKIN_POLLINATION,
        minMoisture = PUMPKIN_MIN_MOISTURE,
        maxSunlight = PUMPKIN_MAX_SUNLIGHT,
        initialHarvestEstimate = PUMPKIN_INITIAL_ESTIMATE,
        harvestPenalties = PUMPKIN_HARVEST_PENALTIES,
        animalAttackPenalty = PUMPKIN_ANIMAL_PENALTY
    );
}