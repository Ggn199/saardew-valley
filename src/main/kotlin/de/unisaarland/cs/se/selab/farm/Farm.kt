package de.unisaarland.cs.se.selab.farm

/** Represents a farm with its associated data.
 *
 * @property id The unique identifier of the farm.
 * @property name The name of the farm.
 * @property farmsteads A list of IDs representing the farmsteads on the farm.
 * @property fields A list of IDs representing the fields on the farm.
 * @property plantations A list of IDs representing the plantations on the farm.
 * @property machines A mutable list of machines available on the farm.
 * @property sowingPlans A list of sowing plans associated with the farm.
 */
data class Farm(
    val id: Int,
    val name: String,
    val farmsteads: List<Int>,
    val fields: List<Int>,
    val plantations: List<Int>,
    val machines: MutableList<Machine>,
    val sowingPlans: List<SowingPlan>
)
