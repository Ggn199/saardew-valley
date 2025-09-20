package de.unisaarland.cs.se.selab.plant


public abstract class Plant(

    var harvestEstimate: Int,
    var pollinatedEffects: MutableList<Double>,
    var animalEffects: MutableList<Double>
) {
    abstract fun isBlooming(tick: Int): Boolean
    abstract val plantType: PlantType
}