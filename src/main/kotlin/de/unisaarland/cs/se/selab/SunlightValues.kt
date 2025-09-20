package de.unisaarland.cs.se.selab

object SunlightValues {
    /** Maps yearTick (1–24) to average sunlight hours per tick. */
    val sunlightPerTick: Map<Int, Int> = mapOf(
        1 to 98,  2 to 98,   // January
        3 to 112, 4 to 112,  // February
        5 to 126, 6 to 126,  // March
        7 to 140, 8 to 140,  // April
        9 to 168, 10 to 168, // May
        11 to 168, 12 to 168,// June
        13 to 168, 14 to 168,// July
        15 to 154, 16 to 154,// August
        17 to 126, 18 to 126,// September
        19 to 112, 20 to 112,// October
        21 to 98,  22 to 98, // November
        23 to 84,  24 to 84  // December
    )
}
