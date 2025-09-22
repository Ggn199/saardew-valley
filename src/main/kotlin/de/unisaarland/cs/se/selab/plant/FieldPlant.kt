package de.unisaarland.cs.se.selab.plant


class FieldPlant(
    override val plantType: FieldPlantType,
    var lastWeededAt: Int? = null,
    var sowedAtTick: Int
) : Plant(0.0, mutableListOf(), mutableListOf()) {

    /** A field blooming certain amount of ticks after sowed.
    * @param tick is current tick
    * @return true if the field is blooming, false otherwise
    */
    override fun isBlooming(tick: Int): Boolean {
        val deficit = tick - sowedAtTick
        return deficit in plantType.pollinationRelativeToSowing
    }
}