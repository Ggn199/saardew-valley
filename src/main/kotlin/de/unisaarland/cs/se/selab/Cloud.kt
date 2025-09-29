package de.unisaarland.cs.se.selab

/** Represents a cloud in the simulation.
 *
 * @property id The unique identifier of the cloud.
 * @property location The current location of the cloud on the map.
 * @property amount The amount of water the cloud holds.
 * @property duration The remaining duration (in ticks) the cloud will exist.
 * @property tileTraversalsLeft The number of tile traversals left for the cloud.
 */
class Cloud(
    val id: Int,
    var location: Int,
    var amount: Int,
    var duration: Int,
    var tileTraversalsLeft: Int = 10
)
