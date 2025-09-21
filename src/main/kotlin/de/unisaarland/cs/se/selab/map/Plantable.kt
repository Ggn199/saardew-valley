package de.unisaarland.cs.se.selab.map

import de.unisaarland.cs.se.selab.plant.PlantType
import de.unisaarland.cs.se.selab.plant.FieldPlantType
import de.unisaarland.cs.se.selab.plant.FieldPlant
import de.unisaarland.cs.se.selab.plant.Plant
import de.unisaarland.cs.se.selab.ActionType
import de.unisaarland.cs.se.selab.plant.PlantationPlant
import de.unisaarland.cs.se.selab.plant.PlantationPlantType


class Plantable(
    id: Int,
    coordinates: Coordinate,
    type: TileType,
    ownerId: Int? = null,
    airflow: Boolean = false,
    direction: Direction? = null,
    var state: PlantableState,
    var plant: Plant? = null,
    var possiblePlantTypes: List<PlantType>,
    var sunlight: Int? = null,
    val moistureCapacity: Int,
    var moisture: Int = moistureCapacity,
    var fallowForTicks: Int? = null,
    var operatedOnCurrentTick: Boolean = false,
    var harvestedAmountInTick: Double = 0.0,
    var harvestedAmountInSimulation: Double = 0.0
) : Tile(id, coordinates, type, ownerId, airflow, direction, false) {

    fun getRequiredActions(currentTick: Int, yearTick: Int): MutableList<ActionType> {
        if (type != TileType.FIELD && type != TileType.PLANTATION) {
            return mutableListOf()
        }
        if (operatedOnCurrentTick) return mutableListOf()

        if (state == PlantableState.DEAD) {
            return mutableListOf()
        }

        if (state == PlantableState.FALLOW) {
            return mutableListOf()
        }

        val actionsNeeded = mutableListOf<ActionType>()


        // IRRIGATING
        if (plant != null) {
            if (moisture < plant!!.plantType.minMoisture) {
                actionsNeeded.add(ActionType.IRRIGATING)
            }
        }

        // WEEDING
        if (type == TileType.FIELD && state == PlantableState.GROWING) {
            val fieldPlantType = plant!!.plantType as FieldPlantType
            val fieldPlant = plant as FieldPlant
            if (fieldPlantType.weedingStep != null) { // steps like every 2 ticks
                if (fieldPlant.lastWeededAt == null) { // first time weeding
                    val ticksSinceSowing = currentTick - fieldPlant.sowedAtTick
                    if (ticksSinceSowing == fieldPlantType.weedingStep) {
                        actionsNeeded.add(ActionType.WEEDING)
                    }
                } else { // not first time weeding
                    val ticksSinceWeeding = currentTick - fieldPlant.lastWeededAt!!
                    if (ticksSinceWeeding == fieldPlantType.weedingStep) {
                        actionsNeeded.add(ActionType.WEEDING)
                    }
                }

            } else { // specific ticks
                val ticksSinceSowing = currentTick - fieldPlant.sowedAtTick
                if (ticksSinceSowing in fieldPlantType.weedingTicks && fieldPlant.lastWeededAt != currentTick) {
                    actionsNeeded.add(ActionType.WEEDING)
                }
            }


        }
        // MOWING // year tick
        if (type == TileType.PLANTATION && state == PlantableState.GROWING) {
            val plant = plant as PlantationPlant
            val plantationPlantType = plant.plantType
            if (yearTick in plantationPlantType.mowingTicks && plant.needToBeMowedAfter == 0) {
                actionsNeeded.add(ActionType.MOWING)
            }
        }

        // CUTTING // year tick
        if (type == TileType.PLANTATION && state == PlantableState.GROWING) {
            val plantationPlantType = plant!!.plantType as PlantationPlantType
            if (yearTick in plantationPlantType.cuttingWindow && (plant as PlantationPlant).cutAtTick != currentTick) {
                actionsNeeded.add(ActionType.CUTTING)
            }
        }

        // HARVESTING // year tick // for both FIELD AND PLANTATION
        if (state == PlantableState.GROWING) {
            if (yearTick in plant!!.plantType.harvestingWindow) {
                actionsNeeded.add(ActionType.HARVESTING)
            }
        }
        // SOWING FOR FIELDS
        if (type == TileType.FIELD && state == PlantableState.EMPTY) {
            val fieldPlantType = plant!!.plantType as FieldPlantType
            if (yearTick in fieldPlantType.sowingWindow && (plant as FieldPlant).sowedAtTick != currentTick) {
                actionsNeeded.add(ActionType.SOWING)
            }
        }

        return actionsNeeded

    }
}