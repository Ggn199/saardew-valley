package de.unisaarland.cs.se.selab

/**
 * Contains constants for sunlight values
 */
object SunlightValues {
    /** Maps yearTick (1–24) to average sunlight hours per tick. */
    val sunlightPerTick: Map<Int, Int> = mapOf(
        Constants.JANUARY_FIRST_HALF to Constants.SUNLIGHT_JANUARY / 2,
        Constants.JANUARY_SECOND_HALF to Constants.SUNLIGHT_JANUARY / 2,
        Constants.FEBRUARY_FIRST_HALF to Constants.SUNLIGHT_FEBRUARY / 2,
        Constants.FEBRUARY_SECOND_HALF to Constants.SUNLIGHT_FEBRUARY / 2,
        Constants.MARCH_FIRST_HALF to Constants.SUNLIGHT_MARCH / 2,
        Constants.MARCH_SECOND_HALF to Constants.SUNLIGHT_MARCH / 2,
        Constants.APRIL_FIRST_HALF to Constants.SUNLIGHT_APRIL / 2,
        Constants.APRIL_SECOND_HALF to Constants.SUNLIGHT_APRIL / 2,
        Constants.MAY_FIRST_HALF to Constants.SUNLIGHT_MAY / 2,
        Constants.MAY_SECOND_HALF to Constants.SUNLIGHT_MAY / 2,
        Constants.JUNE_FIRST_HALF to Constants.SUNLIGHT_JUNE / 2,
        Constants.JUNE_SECOND_HALF to Constants.SUNLIGHT_JUNE / 2,
        Constants.JULY_FIRST_HALF to Constants.SUNLIGHT_JULY / 2,
        Constants.JULY_SECOND_HALF to Constants.SUNLIGHT_JULY / 2,
        Constants.AUGUST_FIRST_HALF to Constants.SUNLIGHT_AUGUST / 2,
        Constants.AUGUST_SECOND_HALF to Constants.SUNLIGHT_AUGUST / 2,
        Constants.SEPTEMBER_FIRST_HALF to Constants.SUNLIGHT_SEPTEMBER / 2,
        Constants.SEPTEMBER_SECOND_HALF to Constants.SUNLIGHT_SEPTEMBER / 2,
        Constants.OCTOBER_FIRST_HALF to Constants.SUNLIGHT_OCTOBER / 2,
        Constants.OCTOBER_SECOND_HALF to Constants.SUNLIGHT_OCTOBER / 2,
        Constants.NOVEMBER_FIRST_HALF to Constants.SUNLIGHT_NOVEMBER / 2,
        Constants.NOVEMBER_SECOND_HALF to Constants.SUNLIGHT_NOVEMBER / 2,
        Constants.DECEMBER_FIRST_HALF to Constants.SUNLIGHT_DECEMBER / 2,
        Constants.DECEMBER_SECOND_HALF to Constants.SUNLIGHT_DECEMBER / 2
    )
}
