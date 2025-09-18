package de.unisaarland.cs.se.selab.plant

class PlantationPlant (
    override val plantType: PlantationPlantType,
    harvestEstimate: Int,
    pollinatedEffects: List<Int>,
    animalEffects: List<Int>,
    var alreadyCut: Boolean = false,
    var cutAtTick: Int? = null,
    var needToBeMowedAfter: Int = 0
) : Plant {

    override fun isBlooming(tick: Int): Boolean {
        return false
    }
}