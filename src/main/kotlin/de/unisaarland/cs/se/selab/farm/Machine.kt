package de.unisaarland.cs.se.selab.farm
import de.unisaarland.cs.se.selab.ActionType
import de.unisaarland.cs.se.selab.plant.PlantType

data class Machine(
    val id: Int,
    val name: String,
    val actions: List<ActionType>,
    var duration: Int,
    val plants: List<PlantType>,
    val homeFarmsteadTileId: Int,
    var locatedTileId: Int = homeFarmsteadTileId,
    var used: Boolean = false,
    var dayCounter: Int = 0,
    var brokenTicksLeft: Int = 0,
    var isCarryingHarvest: Boolean = false,
    var stuck : Boolean = false
) {
    fun isAvailable(): Boolean {
        return !used && brokenTicksLeft == 0
    }
}