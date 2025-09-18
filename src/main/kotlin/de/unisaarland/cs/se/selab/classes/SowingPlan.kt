package de.unisaarland.cs.se.selab.classes

 data class SowingPlan(
    val id: Int,
    val tick: Int,
    val fieldPlantType: FieldPlantType,
    val fields: List<Int>
)
