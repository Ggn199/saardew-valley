package de.unisaarland.cs.se.selab.plant


class FieldPlant(
    override val plantType: FieldPlantType,
    harvestEstimate: Int,
    pollinatedEffects: List<Int>,
    animalEffects: List<Int>,
    var lastWeededAt: Int? = null,
    var sowedAtTick: Int
) : Plant(harvestEstimate, pollinatedEffects, animalEffects) {

    override fun isBlooming(tick: Int): Boolean {
        return false
    }
}