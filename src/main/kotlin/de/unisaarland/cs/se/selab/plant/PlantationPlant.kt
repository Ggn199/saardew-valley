package de.unisaarland.cs.se.selab.plant

class PlantationPlant (
    override val plantType: PlantationPlantType,
    var alreadyCut: Boolean = false,
    var cutAtTick: Int? = null,
    var needToBeMowedAfter: Int = 0
) : Plant(plantType.initialHarvestEstimate,mutableListOf(), mutableListOf()) {

    override fun isBlooming(tick: Int): Boolean {
        TODO()
        return false
    }
}