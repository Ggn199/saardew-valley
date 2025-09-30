package de.unisaarland.cs.se.selab.plant

/**
 * plants that grow in plantations
 */

class PlantationPlant(
    override val plantType: PlantationPlantType,
    var alreadyCut: Boolean = false,
    var needToBeMowedAfter: Int = 0
) : Plant(plantType.initialHarvestEstimate.toInt(), mutableListOf(), mutableListOf()) {

    /** A plantation plant is never blooming
     * @param yearTick The year tick
     */
    override fun isBlooming(yearTick: Int): Boolean {
        return yearTick in plantType.pollinationTicks
    }
}
