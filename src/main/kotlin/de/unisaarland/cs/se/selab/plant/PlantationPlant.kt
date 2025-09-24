package de.unisaarland.cs.se.selab.plant

/**
 * plants that grow in plantations
 */

class PlantationPlant(
    override val plantType: PlantationPlantType,
    var alreadyCut: Boolean = false,
    var cutAtTick: Int? = null,
    var needToBeMowedAfter: Int = 0
) : Plant(plantType.initialHarvestEstimate.toInt(), mutableListOf(), mutableListOf()) {

    /** A plantation plant is never blooming
     * @param tick The year tick
     */
    override fun isBlooming(tick: Int): Boolean {
        return tick in plantType.pollinationTicks
    }
}
