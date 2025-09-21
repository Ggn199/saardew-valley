package de.unisaarland.cs.se.selab.plant


class FieldPlant(
    override val plantType: FieldPlantType,
    var lastWeededAt: Int? = null,
    var sowedAtTick: Int
) : Plant(0, mutableListOf(), mutableListOf()) {

    override fun isBlooming(tick: Int): Boolean {
        TODO()
        return false
    }
}