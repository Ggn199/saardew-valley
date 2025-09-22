package de.unisaarland.cs.se.selab.map

import de.unisaarland.cs.se.selab.plant.PlantType
import de.unisaarland.cs.se.selab.plant.FieldPlantType
import de.unisaarland.cs.se.selab.plant.FieldPlant
import de.unisaarland.cs.se.selab.plant.Plant
import de.unisaarland.cs.se.selab.ActionType
import de.unisaarland.cs.se.selab.plant.PlantationPlant
import de.unisaarland.cs.se.selab.plant.PlantationPlantType
import kotlin.collections.MutableMap
import de.unisaarland.cs.se.selab.Constants


/**
 * Represents a plantable tile on the map.
 *
 * @property state current state of the plantable tile
 * @property possiblePlantTypes list of plant types that can be planted on this tile
 * @property moistureCapacity maximum moisture capacity of the tile
 * @property plant the plant currently growing on the tile, if any
 * @property sunlight current sunlight level on the tile, if applicable
 * @property moisture current moisture level on the tile
 * @property fallowForTicks number of ticks the tile has been fallow, if applicable
 * @property operatedOnCurrentTick flag indicating if an action has been performed on this tile in the current tick
 * @property harvestedAmountInTick map tracking harvested amounts by plant type for the current tick
 * @property harvestedAmountInSimulation map tracking total harvested amounts by plant type for the entire simulation
 * @property harvestedAtYearTick the year tick when the last harvest occurred, if applicable
 */
class Plantable(
    id: Int,
    coordinates: Coordinate,
    type: TileType,
    ownerId: Int? = null,
    airflow: Boolean = false,
    direction: Direction? = null,
    var state: PlantableState,
    var possiblePlantTypes: List<PlantType>,
    val moistureCapacity: Int
) : Tile(id, coordinates, type, ownerId, airflow, direction, false) {

    var plant: Plant? = null
    var sunlight: Int? = null
    var moisture: Int = moistureCapacity
    var fallowForTicks: Int? = null
    var operatedOnCurrentTick: Boolean = false
    var harvestedAmountInTick: MutableMap<PlantType, Double> = mutableMapOf()
    var harvestedAmountInSimulation: MutableMap<PlantType, Double> = mutableMapOf()
    var harvestedAtYearTick: Int? = null

    /**
     * Adds harvested amount to the given map for the specified plant type.
     *
     * @param harvestedAmountMap map to update with harvested amount
     * @param type plant type for which harvested amount is added
     * @param delta amount to add to harvested amount
     */
    fun addHarvest(harvestedAmountMap : MutableMap<PlantType, Double>, type: PlantType, delta: Double) {
        harvestedAmountMap[type] = (harvestedAmountMap[type] ?: 0.0) + delta
    }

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

        // helpers for late actions

        fun extendWithLateWindowWithTwoTicks(currentWindow : List<Int>): List<Int> {
            val extendedWindow = currentWindow.toMutableList()
            val lastTick = currentWindow.maxOrNull()
            if (lastTick != null) {
                when (lastTick) {
                    Constants.DECEMBER_FIRST_HALF -> {
                        extendedWindow.add(Constants.DECEMBER_SECOND_HALF)
                        extendedWindow.add(Constants.JANUARY_FIRST_HALF)
                    }
                    Constants.DECEMBER_SECOND_HALF -> {
                        extendedWindow.add(1)
                        extendedWindow.add(2)
                    }
                    else -> {
                        for (i in 1..2) {
                            extendedWindow.add(lastTick + i)
                        }
                    }
                }
            }
            return extendedWindow
        }

        fun extendWithLateWindowWithOneTick(currentWindow : List<Int>): List<Int> {
            val extendedWindow = currentWindow.toMutableList()
            val lastTick = currentWindow.maxOrNull()
            if (lastTick != null) {
                when (lastTick) {
                    Constants.DECEMBER_SECOND_HALF -> {
                        extendedWindow.add(1)
                    }
                    else -> {
                        extendedWindow.add(lastTick + 1)
                    }
                }
            }
            return extendedWindow
        }


        fun extendWithLateWindowWithThreeTicks(currentWindow : List<Int>): List<Int> {
            val extendedWindow = currentWindow.toMutableList()
            val lastTick = currentWindow.maxOrNull()
            if (lastTick != null) {
                when (lastTick) {
                    Constants.NOVEMBER_SECOND_HALF -> {
                        extendedWindow.add(Constants.DECEMBER_FIRST_HALF)
                        extendedWindow.add(Constants.DECEMBER_SECOND_HALF)
                        extendedWindow.add(Constants.JANUARY_FIRST_HALF)
                    }
                    Constants.DECEMBER_FIRST_HALF -> {
                        extendedWindow.add(Constants.DECEMBER_SECOND_HALF)
                        extendedWindow.add(Constants.JANUARY_FIRST_HALF)
                        extendedWindow.add(Constants.JANUARY_SECOND_HALF)
                    }
                    Constants.DECEMBER_SECOND_HALF -> {
                        extendedWindow.add(1)
                        extendedWindow.add(2)
                        extendedWindow.add(3)
                    }
                    else -> {
                        for (i in 1..3) {
                            extendedWindow.add(lastTick + i)
                        }
                    }
                }
            }
            return extendedWindow
        }

        // HARVESTING // year tick // for both FIELD AND PLANTATION
        if (state == PlantableState.GROWING) {
            if (type == TileType.FIELD){
                when (val plantType = plant?.plantType as FieldPlantType) {
                    FieldPlantType.POTATO -> {
                        if (yearTick in plant!!.plantType.harvestingWindow) {
                            actionsNeeded.add(ActionType.HARVESTING)
                        }
                    }
                    FieldPlantType.WHEAT -> {
                        val windowIncludingLateHarvest = extendWithLateWindowWithTwoTicks(plantType.harvestingWindow)
                        if (yearTick in windowIncludingLateHarvest) {
                            actionsNeeded.add(ActionType.HARVESTING)
                        }
                    }
                    FieldPlantType.OAT -> {
                        val windowIncludingLateHarvest = extendWithLateWindowWithTwoTicks(plantType.harvestingWindow)
                        if (yearTick in windowIncludingLateHarvest) {
                            actionsNeeded.add(ActionType.HARVESTING)
                        }
                    }
                    FieldPlantType.PUMPKIN -> {
                        if (yearTick in plant!!.plantType.harvestingWindow) {
                            actionsNeeded.add(ActionType.HARVESTING)
                        }
                    }
                }

            }
            if (type == TileType.PLANTATION) {
                when (val plantType = plant?.plantType as PlantationPlantType) {
                    PlantationPlantType.APPLE -> {
                        val windowIncludingLateHarvest = extendWithLateWindowWithOneTick(plantType.harvestingWindow)
                        if (yearTick in windowIncludingLateHarvest) {
                            actionsNeeded.add(ActionType.HARVESTING)
                        }
                    }
                    PlantationPlantType.CHERRY -> {
                        val windowIncludingLateHarvest = extendWithLateWindowWithOneTick(plantType.harvestingWindow)
                        if (yearTick in windowIncludingLateHarvest) {
                            actionsNeeded.add(ActionType.HARVESTING)
                        }
                    }
                    PlantationPlantType.ALMOND -> {
                        val windowIncludingLateHarvest = extendWithLateWindowWithOneTick(plantType.harvestingWindow)
                        if (yearTick in windowIncludingLateHarvest) {
                            actionsNeeded.add(ActionType.HARVESTING)
                        }
                    }
                    PlantationPlantType.GRAPE -> {
                        val windowIncludingLateHarvest =
                            extendWithLateWindowWithThreeTicks(plantType.harvestingWindow)
                        if (yearTick in windowIncludingLateHarvest) {
                            actionsNeeded.add(ActionType.HARVESTING)
                        }
                    }
                }

            }
        }

        // SOWING FOR FIELDS
        if (type == TileType.FIELD && state == PlantableState.EMPTY) {
            val fieldPlantType = plant!!.plantType as FieldPlantType
            val sowingWindowWithLateSowing = extendWithLateWindowWithTwoTicks(fieldPlantType.sowingWindow)
            if (yearTick in sowingWindowWithLateSowing && (plant as FieldPlant).sowedAtTick != currentTick) {
                actionsNeeded.add(ActionType.SOWING)
            }
        }

        return actionsNeeded

    }
}
