package de.unisaarland.cs.se.selab.plant

/**
 * A field plant that can be planted on fields.
 * @param plantType the type of the field plant
 * @param lastWeededAt the tick when the field was last weeded, null if never weeded
 * @param sowedAtTick the tick when the field was sowed
 */
class FieldPlant(
    override val plantType: FieldPlantType,
    var lastWeededAt: Int? = null,
    var sowedAtTick: Int
) : Plant(plantType.initialHarvestEstimate.toInt(), mutableListOf(), mutableListOf()) {

    /** A field blooming certain amount of ticks after sowed.
     * @param yearTick is current tick
     * @return true if the field is blooming, false otherwise
     */
    override fun isBlooming(yearTick: Int): Boolean {
        val deficit = yearTick - sowedAtTick
        return deficit in plantType.pollinationRelativeToSowing
    }
}
