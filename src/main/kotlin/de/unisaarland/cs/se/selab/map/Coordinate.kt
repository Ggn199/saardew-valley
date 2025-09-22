package de.unisaarland.cs.se.selab.map

/** A coordinate on the sim map.
 *  The origin (0,0) is in the top-left corner of the map.
 *  The x-coordinate increases to the right, and the y-coordinate increases downwards.
 */
 data class Coordinate(
    val x: Int,
    val y: Int
)
