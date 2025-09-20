package de.unisaarland.cs.se.selab.plant


public abstract class Plant(

    val harvestEstimate: Int,
    val pollinatedEffects: MutableList<Int>,
    val animalEffects: List<Int>
) {
    abstract fun isBlooming(tick: Int): Boolean
    abstract val plantType: PlantType
}