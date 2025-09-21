package de.unisaarland.cs.se.selab.plant


abstract class Plant(

    var harvestEstimate: Double,
    var pollinatedEffects: MutableList<Double>,
    var animalEffects: MutableList<Double>
) {
    abstract fun isBlooming(tick: Int): Boolean
    abstract val plantType: PlantType
}