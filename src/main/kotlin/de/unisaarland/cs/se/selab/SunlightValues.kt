package de.unisaarland.cs.se.selab

/**
 * Contains constants for sunlight values
 */
object SunlightValues {
    /** Maps yearTick (1–24) to average sunlight hours per tick. */
    val sunlightPerTick: Map<Int, Int> = mapOf(
        Constants.JANUARY_FIRST_HALF to Constants.SUNLIGHT_JANUARY,
        Constants.JANUARY_SECOND_HALF to Constants.SUNLIGHT_JANUARY,
        Constants.FEBRUARY_FIRST_HALF to Constants.SUNLIGHT_FEBRUARY,
        Constants.FEBRUARY_SECOND_HALF to Constants.SUNLIGHT_FEBRUARY,
        Constants.MARCH_FIRST_HALF to Constants.SUNLIGHT_MARCH,
        Constants.MARCH_SECOND_HALF to Constants.SUNLIGHT_MARCH,
        Constants.APRIL_FIRST_HALF to Constants.SUNLIGHT_APRIL,
        Constants.APRIL_SECOND_HALF to Constants.SUNLIGHT_APRIL,
        Constants.MAY_FIRST_HALF to Constants.SUNLIGHT_MAY,
        Constants.MAY_SECOND_HALF to Constants.SUNLIGHT_MAY,
        Constants.JUNE_FIRST_HALF to Constants.SUNLIGHT_JUNE,
        Constants.JUNE_SECOND_HALF to Constants.SUNLIGHT_JUNE,
        Constants.JULY_FIRST_HALF to Constants.SUNLIGHT_JULY,
        Constants.JULY_SECOND_HALF to Constants.SUNLIGHT_JULY,
        Constants.AUGUST_FIRST_HALF to Constants.SUNLIGHT_AUGUST,
        Constants.AUGUST_SECOND_HALF to Constants.SUNLIGHT_AUGUST,
        Constants.SEPTEMBER_FIRST_HALF to Constants.SUNLIGHT_SEPTEMBER,
        Constants.SEPTEMBER_SECOND_HALF to Constants.SUNLIGHT_SEPTEMBER,
        Constants.OCTOBER_FIRST_HALF to Constants.SUNLIGHT_OCTOBER,
        Constants.OCTOBER_SECOND_HALF to Constants.SUNLIGHT_OCTOBER,
        Constants.NOVEMBER_FIRST_HALF to Constants.SUNLIGHT_NOVEMBER,
        Constants.NOVEMBER_SECOND_HALF to Constants.SUNLIGHT_NOVEMBER,
        Constants.DECEMBER_FIRST_HALF to Constants.SUNLIGHT_DECEMBER,
        Constants.DECEMBER_SECOND_HALF to Constants.SUNLIGHT_DECEMBER
    )
}

