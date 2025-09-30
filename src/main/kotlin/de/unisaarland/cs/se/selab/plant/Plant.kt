package de.unisaarland.cs.se.selab.plant

/**
 * Represents a plant in the game.
 *
 * @param harvestEstimate estimated harvest value for the plant
 * @param pollinatedEffects list of effects triggered by pollination
 * @param animalEffects list of effects triggered by animal interactions
 */
abstract class Plant(

    var harvestEstimate: Int,
    var pollinatedEffects: MutableList<Double>,
    var animalEffects: MutableList<Double>
) {
    /**
     * Checks if the plant is blooming at the given tick.
     *
     * @param yearTick the current year tick
     * @return true if the plant is blooming, false otherwise
     */
    abstract fun isBlooming(yearTick: Int): Boolean
    abstract val plantType: PlantType
}
