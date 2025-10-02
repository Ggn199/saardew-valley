package de.unisaarland.cs.se.selab.farm
import de.unisaarland.cs.se.selab.ActionType
import de.unisaarland.cs.se.selab.Constants
import de.unisaarland.cs.se.selab.plant.PlantType

/**
 * Represents a machine in the farmstead.
 *
 * @property id The unique identifier of the machine.
 * @property name The name of the machine.
 * @property actions The list of actions the machine can perform.
 * @property duration The duration (in ticks) it takes for the machine to complete its action.
 * @property plants The list of plant types the machine can work with.
 * @property homeFarmsteadTileId The tile ID of the farmstead where the machine is located when not in use.
 * @property locatedTileId The current tile ID where the machine is located. Defaults to homeFarmsteadTileId.
 * @property used Indicates whether the machine is currently in use.
 * @property dayCounter A counter to track the number of days the machine has been used.
 * @property brokenTicksLeft The number of ticks left until the machine is repaired if it is broken.
 * @property isCarryingHarvest Indicates whether the machine is currently carrying harvested crops.
 * @property stuck Indicates whether the machine is stuck and cannot move or operate.
 */
data class Machine(
    val id: Int,
    val name: String,
    val actions: List<ActionType>,
    var duration: Int,
    val plants: List<PlantType>,
    var homeFarmsteadTileId: Int,
    var locatedTileId: Int = homeFarmsteadTileId,
    var used: Boolean = false,
    var dayCounter: Int = 0,
    var brokenTicksLeft: Int = 0,
    var isCarryingHarvest: Boolean = false,
    var stuck: Boolean = false
) {
    /**
     * Checks if the machine is available for use.
     *
     * A machine is considered available if it is not currently used and is not broken.
     *
     * @return true if the machine is available, false otherwise.
     */
    fun isAvailable(): Boolean {
        return !used && brokenTicksLeft == 0 &&
            dayCounter + duration <= Constants.DAYS_IN_TICK && !stuck
    }
}
