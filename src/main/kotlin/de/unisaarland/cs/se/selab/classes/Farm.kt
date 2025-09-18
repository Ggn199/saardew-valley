package de.unisaarland.cs.se.selab.classes

data class Farm(
    val id: Int,
    val name: String,
    val farmsteads: List<Int>,
    val fields: List<Int>,
    val plantations: List<Int>,
    val machines: List<Machine>,
    val sowingPlans: List<SowingPlan>
)
