package de.unisaarland.cs.se.selab.farm

import de.unisaarland.cs.se.selab.plant.FieldPlantType

data class SowingPlan(
    val id: Int,
    val tick: Int,
    val fieldPlantType: FieldPlantType,
    val fields: List<Int>
)
