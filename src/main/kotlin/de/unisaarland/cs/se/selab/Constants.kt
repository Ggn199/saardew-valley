package de.unisaarland.cs.se.selab

/**
 * This object contains all constants used in the simulation.
 * It includes time periods, penalty factors, and specific parameters for different crops.
 */
object Constants {
    // January
    const val JANUARY_FIRST_HALF = 1
    const val JANUARY_SECOND_HALF = 2

    // February
    const val FEBRUARY_FIRST_HALF = 3
    const val FEBRUARY_SECOND_HALF = 4

    // March
    const val MARCH_FIRST_HALF = 5
    const val MARCH_SECOND_HALF = 6

    // April
    const val APRIL_FIRST_HALF = 7
    const val APRIL_SECOND_HALF = 8

    // May
    const val MAY_FIRST_HALF = 9
    const val MAY_SECOND_HALF = 10

    // June
    const val JUNE_FIRST_HALF = 11
    const val JUNE_SECOND_HALF = 12

    // July
    const val JULY_FIRST_HALF = 13
    const val JULY_SECOND_HALF = 14

    // August
    const val AUGUST_FIRST_HALF = 15
    const val AUGUST_SECOND_HALF = 16

    // September
    const val SEPTEMBER_FIRST_HALF = 17
    const val SEPTEMBER_SECOND_HALF = 18

    // October
    const val OCTOBER_FIRST_HALF = 19
    const val OCTOBER_SECOND_HALF = 20

    // November
    const val NOVEMBER_FIRST_HALF = 21
    const val NOVEMBER_SECOND_HALF = 22

    // December
    const val DECEMBER_FIRST_HALF = 23
    const val DECEMBER_SECOND_HALF = 24

    // Sunlight values (average hours per tick)
    const val SUNLIGHT_JANUARY = 98
    const val SUNLIGHT_FEBRUARY = 112
    const val SUNLIGHT_MARCH = 126
    const val SUNLIGHT_APRIL = 140
    const val SUNLIGHT_MAY = 168
    const val SUNLIGHT_JUNE = 168
    const val SUNLIGHT_JULY = 168
    const val SUNLIGHT_AUGUST = 154
    const val SUNLIGHT_SEPTEMBER = 126
    const val SUNLIGHT_OCTOBER = 112
    const val SUNLIGHT_NOVEMBER = 98
    const val SUNLIGHT_DECEMBER = 84

    const val DEFAULT_WEEDING_PENALTY = 0.9
    const val DEFAULT_LATE_SOWING_PENALTY = 0.8

    // Relative offsets for weeding & pollination
    const val ONE_TICK_AFTER_SOWING = 1
    const val TWO_TICKS_AFTER_SOWING = 2
    const val THREE_TICKS_AFTER_SOWING = 3
    const val NINE_TICKS_AFTER_SOWING = 9

    // Generic penalty factors
    const val PENALTY_FULL_LOSS = 0.0
    const val PENALTY_HALF_YIELD = 0.5
    const val PENALTY_MINUS_10_PERCENT = 0.9
    const val PENALTY_MINUS_20_PERCENT = 0.8
    const val PENALTY_MINUS_70_PERCENT = 0.3
    const val PENALTY_MINUS_5_PERCENT = 0.95

    // FIELD CONSTANTS

    // POTATO
    val POTATO_HARVESTING_WINDOW = listOf(
        SEPTEMBER_FIRST_HALF,
        SEPTEMBER_SECOND_HALF,
        OCTOBER_FIRST_HALF,
        OCTOBER_SECOND_HALF
    )
    val POTATO_SOWING_WINDOW = listOf(APRIL_FIRST_HALF, APRIL_SECOND_HALF, MAY_FIRST_HALF, MAY_SECOND_HALF)
    val POTATO_WEEDING_TICKS = emptyList<Int>() // handled by step
    const val POTATO_WEEDING_STEP = TWO_TICKS_AFTER_SOWING
    val POTATO_POLLINATION = listOf(THREE_TICKS_AFTER_SOWING) // 3 ticks after sowing
    const val POTATO_MIN_MOISTURE = 500
    const val POTATO_MAX_SUNLIGHT = 130
    const val POTATO_INITIAL_ESTIMATE = 1_000_000
    val POTATO_HARVEST_PENALTIES = emptyList<Double>() // harvest lost after frost
    const val POTATO_ANIMAL_PENALTY = 0.5

    // WHEAT
    val WHEAT_HARVESTING_WINDOW = listOf(JUNE_FIRST_HALF, JULY_FIRST_HALF)
    val WHEAT_SOWING_WINDOW = listOf(OCTOBER_FIRST_HALF, OCTOBER_SECOND_HALF)
    val WHEAT_WEEDING_STEP = null
    val WHEAT_POLLINATION = listOf(MAY_SECOND_HALF) // May self-pollinates
    val WHEAT_WEEDING_TICKS = listOf(THREE_TICKS_AFTER_SOWING, NINE_TICKS_AFTER_SOWING)
    const val WHEAT_MIN_MOISTURE = 450
    const val WHEAT_MAX_SUNLIGHT = 90
    const val WHEAT_INITIAL_ESTIMATE = 1_500_000
    val WHEAT_HARVEST_PENALTIES = listOf(
        PENALTY_MINUS_20_PERCENT,
        PENALTY_MINUS_20_PERCENT,
        PENALTY_FULL_LOSS
    ) // -20% each tick, then 0
    const val WHEAT_ANIMAL_PENALTY = 0.5

// OAT

    val OAT_HARVESTING_WINDOW = listOf(JULY_FIRST_HALF, AUGUST_SECOND_HALF)
    val OAT_SOWING_WINDOW = listOf(MARCH_SECOND_HALF) // late Mar
    val OAT_WEEDING_TICKS = listOf(
        ONE_TICK_AFTER_SOWING,
        TWO_TICKS_AFTER_SOWING,
        THREE_TICKS_AFTER_SOWING
    ) // first 3 ticks after sowing
    val OAT_WEEDING_STEP = null
    val OAT_POLLINATION = emptyList<Int>() // self-pollinates
    const val OAT_MIN_MOISTURE = 300
    const val OAT_MAX_SUNLIGHT = 90
    const val OAT_INITIAL_ESTIMATE = 1_200_000
    val OAT_HARVEST_PENALTIES = listOf(
        PENALTY_MINUS_20_PERCENT,
        PENALTY_MINUS_20_PERCENT,
        PENALTY_FULL_LOSS
    ) // same as wheat
    const val OAT_ANIMAL_PENALTY = 0.5

    // PUMPKIN
    val PUMPKIN_HARVESTING_WINDOW = listOf(SEPTEMBER_FIRST_HALF, OCTOBER_SECOND_HALF)
    val PUMPKIN_SOWING_WINDOW = listOf(MAY_FIRST_HALF, JUNE_SECOND_HALF)
    val PUMPKIN_WEEDING_TICKS = emptyList<Int>() // handled by step
    const val PUMPKIN_WEEDING_STEP = TWO_TICKS_AFTER_SOWING
    val PUMPKIN_POLLINATION = listOf(TWO_TICKS_AFTER_SOWING) // 2 ticks after sowing
    const val PUMPKIN_MIN_MOISTURE = 600
    const val PUMPKIN_MAX_SUNLIGHT = 120
    const val PUMPKIN_INITIAL_ESTIMATE = 500_000
    val PUMPKIN_HARVEST_PENALTIES = emptyList<Double>() // frost kills
    const val PUMPKIN_ANIMAL_PENALTY = 0.5

    // PLANTATION CONSTANTS

    // APPLE
    val APPLE_HARVESTING_WINDOW = listOf(
        SEPTEMBER_FIRST_HALF,
        SEPTEMBER_SECOND_HALF,
        OCTOBER_FIRST_HALF
    ) // Sept – early Oct

    val APPLE_CUTTING_WINDOW = listOf(
        NOVEMBER_FIRST_HALF,
        NOVEMBER_SECOND_HALF,
        DECEMBER_FIRST_HALF,
        DECEMBER_SECOND_HALF,
        JANUARY_FIRST_HALF,
        JANUARY_SECOND_HALF,
        FEBRUARY_FIRST_HALF,
        FEBRUARY_SECOND_HALF
    ) // Nov – Feb
    val APPLE_MOWING_TICKS = listOf(JUNE_FIRST_HALF, SEPTEMBER_FIRST_HALF) // June + Sept
    val APPLE_POLLINATION = listOf(APRIL_FIRST_HALF, MAY_FIRST_HALF, MAY_SECOND_HALF) // Apr–May
    const val APPLE_MIN_MOISTURE = 100
    const val APPLE_MAX_SUNLIGHT = 50
    const val APPLE_INITIAL_ESTIMATE = 1_700_000
    val APPLE_HARVEST_PENALTIES = listOf(PENALTY_HALF_YIELD, PENALTY_FULL_LOSS) // half yield, then loss
    const val APPLE_ANIMAL_PENALTY = 0.9

    // ALMOND
    val ALMOND_HARVESTING_WINDOW = listOf(
        AUGUST_FIRST_HALF,
        AUGUST_SECOND_HALF,
        SEPTEMBER_FIRST_HALF,
        SEPTEMBER_SECOND_HALF,
        OCTOBER_FIRST_HALF
    ) // Aug – early Oct

    val ALMOND_CUTTING_WINDOW = listOf(
        NOVEMBER_FIRST_HALF,
        NOVEMBER_SECOND_HALF,
        DECEMBER_FIRST_HALF,
        DECEMBER_SECOND_HALF,
        JANUARY_FIRST_HALF,
        JANUARY_SECOND_HALF,
        FEBRUARY_FIRST_HALF,
        FEBRUARY_SECOND_HALF
    ) // Nov – Feb

    val ALMOND_MOWING_TICKS = listOf(JUNE_FIRST_HALF, SEPTEMBER_FIRST_HALF) // June + Sept
    val ALMOND_POLLINATION = listOf(FEBRUARY_FIRST_HALF, MARCH_FIRST_HALF, MARCH_SECOND_HALF) // Feb–Mar
    const val ALMOND_MIN_MOISTURE = 400
    const val ALMOND_MAX_SUNLIGHT = 130
    const val ALMOND_INITIAL_ESTIMATE = 800_000
    val ALMOND_HARVEST_PENALTIES = listOf(PENALTY_MINUS_10_PERCENT, PENALTY_FULL_LOSS) // -10%, then loss
    const val ALMOND_ANIMAL_PENALTY = 0.9

    // CHERRY
    val CHERRY_HARVESTING_WINDOW = listOf(JULY_FIRST_HALF, JULY_SECOND_HALF) // July

    val CHERRY_CUTTING_WINDOW = listOf(
        NOVEMBER_FIRST_HALF,
        NOVEMBER_SECOND_HALF,
        DECEMBER_FIRST_HALF,
        DECEMBER_SECOND_HALF,
        JANUARY_FIRST_HALF,
        JANUARY_SECOND_HALF,
        FEBRUARY_FIRST_HALF,
        FEBRUARY_SECOND_HALF
    ) // Nov – Feb

    val CHERRY_MOWING_TICKS = listOf(JUNE_FIRST_HALF) // June
    val CHERRY_POLLINATION = listOf(APRIL_FIRST_HALF, MAY_FIRST_HALF, MAY_SECOND_HALF) // Apr–May
    const val CHERRY_MIN_MOISTURE = 150
    const val CHERRY_MAX_SUNLIGHT = 120
    const val CHERRY_INITIAL_ESTIMATE = 1_200_000
    val CHERRY_HARVEST_PENALTIES = listOf(PENALTY_MINUS_70_PERCENT, PENALTY_FULL_LOSS) // -70%, then loss
    const val CHERRY_ANIMAL_PENALTY = 0.9

    // GRAPE
    val GRAPE_HARVESTING_WINDOW = listOf(
        SEPTEMBER_FIRST_HALF,
        SEPTEMBER_SECOND_HALF,
        OCTOBER_FIRST_HALF,
        OCTOBER_SECOND_HALF
    ) // early Sept + 3 ticks late harvest penalties
    val GRAPE_CUTTING_WINDOW = listOf(JULY_FIRST_HALF, AUGUST_FIRST_HALF, AUGUST_SECOND_HALF) // Jul–Aug
    val GRAPE_MOWING_TICKS = listOf(APRIL_FIRST_HALF, JULY_FIRST_HALF) // Apr + Jul
    val GRAPE_POLLINATION = listOf(JUNE_FIRST_HALF, JUNE_SECOND_HALF, JULY_FIRST_HALF) // Jun–Jul
    const val GRAPE_MIN_MOISTURE = 250
    const val GRAPE_MAX_SUNLIGHT = 150
    const val GRAPE_INITIAL_ESTIMATE = 1_200_000
    val GRAPE_HARVEST_PENALTIES = listOf(
        PENALTY_MINUS_5_PERCENT,
        PENALTY_MINUS_5_PERCENT,
        PENALTY_MINUS_5_PERCENT,
        PENALTY_FULL_LOSS
    ) // -5% per tick, up to 3 ticks
    const val GRAPE_ANIMAL_PENALTY = 0.5

    // Number constants
    const val DAYS_IN_TICK = 14

    // String constants
    const val ID = "id"
    const val NAME = "name"
    const val COORDINATES = "coordinates"
    const val FARM = "farm"
    const val PLANT = "plant"
    const val CATEGORY = "category"
    const val POSSIBLEPLANTS = "possiblePlants"
    const val AIRFLOW = "airflow"
    const val DIRECTION = "direction"
    const val CAPACITY = "capacity"
    const val SHED = "shed"
    const val INVALID_LOCATION_ERROR = "Incident id: %d has invalid location %d"
    const val UNKNOWN_PARSING_ERROR = "Unknown parsing error"
    const val LOCATION = "location"
    const val RADIUS = "radius"
    const val FIELDS = "fields"

    // helpers for penalty
    const val SUNLIGHT_PENALTY_HELPER = 25
    const val MOISTURE_PENALTY_HELPER = 100

    // fallow duration
    const val FALLOW_DURATION = 4

    const val MAX_YEAR_TICKS = 24
    const val MIN_YEAR_TICKS = 1

    const val ZERO = 0
    const val ONE = 1
    const val TWO = 2
    const val THREE = 3
    const val FOUR = 4
}
