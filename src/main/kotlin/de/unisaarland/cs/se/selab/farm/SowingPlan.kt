package de.unisaarland.cs.se.selab.farm

import de.unisaarland.cs.se.selab.plant.FieldPlantType

/**
 * Represents a sowing plan for planting field plants.
 *
 * A sowing plan specifies the details of when and where to plant a certain type of field plant.
 *
 * @param id unique identifier for the sowing plan
 * @param tick the tick at which the sowing plan is executed
 * @param fieldPlantType the type of field plant to be planted
 * @param fields list of field IDs where the field plant will be planted
 */

data class SowingPlan(
    val id: Int,
    val tick: Int,
    val fieldPlantType: FieldPlantType,
    val fields: List<Int>
) {
    var completed = false
}
