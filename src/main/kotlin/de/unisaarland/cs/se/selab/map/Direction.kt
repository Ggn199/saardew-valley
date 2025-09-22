package de.unisaarland.cs.se.selab.map

/**
 * Enum representing the eight cardinal and intercardinal directions.
 */
enum class Direction {
    NORTH,
    EAST,
    SOUTH,
    WEST,
    NORTHEAST,
    SOUTHEAST,
    SOUTHWEST,
    NORTHWEST;

    /**
     * Companion object for Direction enum.
     * Provides a factory method to create a Direction from an angle string.
     */
    companion object {
        /**
         * Returns the Direction corresponding to the given angle string.
         * Throws IllegalArgumentException if the angle is not valid.
         *
         * @param angle The angle as a string (e.g., "0", "45", ...)
         * @return The corresponding Direction enum value
         * @throws IllegalArgumentException if the angle is invalid
         */
        fun createDirection(angle: String): Direction {
            return when (angle) {
                "0" -> NORTH
                "45" -> NORTHEAST
                "90" -> EAST
                "135" -> SOUTHEAST
                "180" -> SOUTH
                "225" -> SOUTHWEST
                "270" -> WEST
                "315" -> NORTHWEST
                else -> throw IllegalArgumentException("Invalid angle for direction: $angle")
            }
        }
    }
}
