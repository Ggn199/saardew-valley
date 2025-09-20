package de.unisaarland.cs.se.selab.parser

import de.unisaarland.cs.se.selab.Constants
import de.unisaarland.cs.se.selab.plant.Plant

/**
 * Farm Data Transfer Object (DTO) representing a farm in the simulation.
 */
data class FarmDto(
    val id: Int,
    val name: String,
    val farmsteads: List<Int>,
    val fields: List<Int>,
    val plantations: List<Int>,
    val machines: List<MachineDto>,   // from machine.schema
    val sowingPlans: List<SowingPlanDto> // from sowing-plan.schema
) {
    init {
        require(id >= 0) { "Farm id must be >= 0, got $id" }
        require(farmsteads.all { it >= 0 }) { "All farmsteads IDs must be >= 0" }
        require(fields.all { it >= 0 }) { "All field IDs must be >= 0" }
        require(plantations.all { it >= 0 }) { "All plantation IDs must be >= 0" }
    }
}
/**
 * Machine Data Transfer Object (DTO) representing a machine in the farm.
 */
data class MachineDto(
    val id: Int,
    val name: String,
    val actions: List<String>,
    val plants: List<String>,
    val duration: Int,
    val location: Int
) {
    init {
        require(id >= 0) { "Machine id must be >= 0, got $id" }
        require(actions.isNotEmpty()) { "Machine must have at least one action" }
        require(plants.isNotEmpty()) { "Machine must have at least one plant" }
        require(duration in 1..Constants.DAYS_IN_TICK) { "Machine duration must be 1..14, got $duration" }
        require(location >= 0) { "Machine location must be >= 0, got $location" }
    }
}

/**
 * Sowing Plan Data Transfer Object (DTO) representing a sowing plan in the farm.
 */
data class SowingPlanDto(
    val id: Int,
    val tick: Int,
    val plant: String,
    val fields: List<Int>? = null,
    val location: Int? = null,
    val radius: Int? = null
) {
    init {
        require(id >= 0) { "SowingPlan id must be >= 0, got $id" }
        require(tick >= 0) { "SowingPlan tick must be >= 0, got $tick" }
        require(plant in listOf<String>("POTATO","WHEAT","PUMPKIN","OATS")) { "SowingPlan plant cannot be empty" }
        require(fields != null || (location != null && radius != null)) {
            "SowingPlan must have either fields or location+radius"
        }
        fields?.let { require(it.all { f -> f >= 0 }) { "All field IDs must be >= 0" } }
        location?.let { require(it >= 0) { "Location must be >= 0" } }
        radius?.let { require(it >= 0) { "Radius must be >= 0" } }
    }
}
