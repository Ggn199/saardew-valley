package de.unisaarland.cs.se.selab

import de.unisaarland.cs.se.selab.plant.PlantType

/**
 * Stores the harvest estimates for each plant type and farm for logging
 */

object HarvestArchive {
    val plantTypeToHarvestEstimate: MutableMap<PlantType, Int> = mutableMapOf()
    val farmToHarvestEstimate: MutableMap<Int, Int> = mutableMapOf()

    /** Adds delta to the current harvest estimate for the given plant type.
     * If there is no current estimate, it initializes it with delta.
     */
    fun addHarvest(type: PlantType, delta: Int) {
        plantTypeToHarvestEstimate[type] = (plantTypeToHarvestEstimate[type] ?: 0) + delta
    }

    /** Adds delta to the current harvest estimate for the given farm.
     * If there is no current estimate, it initializes it with delta.
     */
    fun addHarvest(int: Int, delta: Int) {
        farmToHarvestEstimate[int] = (farmToHarvestEstimate[int] ?: 0) + delta
    }
}
