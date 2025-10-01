package de.unisaarland.cs.se.selab.map

import de.unisaarland.cs.se.selab.ActionType
import de.unisaarland.cs.se.selab.Constants
import de.unisaarland.cs.se.selab.plant.FieldPlant
import de.unisaarland.cs.se.selab.plant.FieldPlantType
import de.unisaarland.cs.se.selab.plant.Plant
import de.unisaarland.cs.se.selab.plant.PlantType
import de.unisaarland.cs.se.selab.plant.PlantationPlant
import de.unisaarland.cs.se.selab.plant.PlantationPlantType
import kotlin.collections.MutableMap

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
    direction: Direction? = null,
    var state: PlantableState,
    var possiblePlantTypes: List<PlantType>,
    val moistureCapacity: Int,
    var plant: Plant? = null
) : Tile(id, coordinates, type, ownerId, direction, false) {
    var sunlight: Int? = null
    var moisture: Int = moistureCapacity
    var fallowForTicks: Int? = null
    var operatedOnCurrentTick: Boolean = false
    val harvestedAmountInTick: MutableMap<PlantType, Int> = mutableMapOf()
    val harvestedAmountInSimulation: MutableMap<PlantType, Int> = mutableMapOf()
    var harvestedAtYearTick: Int? = null

    /**
     * Adds harvested amount to the given map for the specified plant type.
     *
     * @param harvestedAmountMap map to update with harvested amount
     * @param type plant type for which harvested amount is added
     * @param delta amount to add to harvested amount
     */
    fun addHarvest(harvestedAmountMap: MutableMap<PlantType, Int>, type: PlantType, delta: Int) {
        harvestedAmountMap[type] = (harvestedAmountMap[type] ?: 0) + delta
    }

    /**
     * Determines the list of missed actions for the plantable tile based on its current state,
     * type, and timing within the simulation.
     *
     * @param currentTick the current tick in the simulation
     * @param yearTick the current tick within the year
     * @return list of missed actions that should have been performed on the tile
     */
    fun getMissedActions(currentTick: Int, yearTick: Int, before: Int): MutableList<ActionType> {
        if (type != TileType.FIELD && type != TileType.PLANTATION) return mutableListOf()
        if (
            state == PlantableState.FALLOW ||
            state == PlantableState.EMPTY ||
            state == PlantableState.DEAD
        ) {
            return mutableListOf()
        }
        if (before == 0) return mutableListOf()
        val currentPlant = plant ?: return mutableListOf()

        val actionsNeeded = mutableListOf<ActionType>()

        when (type) {
            TileType.FIELD -> {
                val maxHarvestTick = currentPlant.plantType.harvestingWindow.maxOrNull()
                val penalties = currentPlant.plantType.harvestPenalties
                val lateHarvestWindowSize = penalties.size
                for (i in 0 until lateHarvestWindowSize) {
                    if (yearTick == maxHarvestTick?.plus(i)) {
                        addFieldHarvestIfDue(actionsNeeded, yearTick)
                    }
                }
                if (moisture <= currentPlant.plantType.minMoisture - Constants.HUNDRED) {
                    addIrrigatingIfNeeded(actionsNeeded)
                }
                addFieldWeedingIfDue(actionsNeeded, currentTick, yearTick)
            }
            TileType.PLANTATION -> {
                addMissedPlantationActions(actionsNeeded, yearTick, currentPlant)
            }
            else -> { /* already filtered */ }
        }
        return actionsNeeded
    }

    private fun addMissedPlantationActions(
        actionsNeeded: MutableList<ActionType>,
        yearTick: Int,
        currentPlant: Plant
    ) {
        val maxHarvestTick = currentPlant.plantType.harvestingWindow.maxOrNull()
        val penalties = currentPlant.plantType.harvestPenalties
        val lateHarvestWindowSize = penalties.size
        for (i in 0 until lateHarvestWindowSize) {
            if (yearTick == maxHarvestTick?.plus(i)) {
                addPlantationHarvestIfDue(actionsNeeded, yearTick, true)
            }
        }
        if (moisture <= currentPlant.plantType.minMoisture - Constants.HUNDRED) {
            addIrrigatingIfNeeded(actionsNeeded)
        }
        val planta = currentPlant as? PlantationPlant ?: return
        if (yearTick == planta.plantType.cuttingWindow.last() && !planta.alreadyCut) {
            addPlantationCuttingIfDue(actionsNeeded, yearTick)
        }
        addPlantationMowingIfDue(actionsNeeded, yearTick)
    }

    /**
     * Determines the list of required actions for the plantable tile based on its current state,
     * type, and timing within the simulation.
     *
     * @param currentTick the current tick in the simulation
     * @param yearTick the current tick within the year
     * @return list of required actions to be performed on the tile
     */
    fun getRequiredActions(currentTick: Int, yearTick: Int): MutableList<ActionType> {
        if (type != TileType.FIELD && type != TileType.PLANTATION) return mutableListOf()
        if (operatedOnCurrentTick) return mutableListOf()
        if (state == PlantableState.DEAD) return mutableListOf()
        if (state == PlantableState.FALLOW) return mutableListOf()

        val actionsNeeded = mutableListOf<ActionType>()

        addIrrigatingIfNeeded(actionsNeeded)

        when (type) {
            TileType.FIELD -> {
                addFieldWeedingIfDue(actionsNeeded, currentTick, yearTick)
                addFieldHarvestIfDue(actionsNeeded, yearTick)
                addFieldSowingIfDue(actionsNeeded, yearTick)
            }
            TileType.PLANTATION -> {
                addPlantationMowingIfDue(actionsNeeded, yearTick)
                addPlantationCuttingIfDue(actionsNeeded, yearTick)
                addPlantationHarvestIfDue(actionsNeeded, yearTick)
            }
            else -> { /* already filtered */ }
        }

        return actionsNeeded
    }

    /* ========== small helpers to reduce per-function complexity ========== */

    private fun addIrrigatingIfNeeded(actionsNeeded: MutableList<ActionType>) {
        val currentPlant = plant ?: return
        if (moisture < currentPlant.plantType.minMoisture) {
            actionsNeeded.add(ActionType.IRRIGATING)
        }
    }

    /* ---------------- FIELD ---------------- */

    private fun addFieldWeedingIfDue(
        actionsNeeded: MutableList<ActionType>,
        currentTick: Int,
        yearTick: Int
    ) {
        if (currentTick < 0) {
            return
        }
        if (state != PlantableState.GROWING) return

        val fieldPlant = plant as? FieldPlant ?: return
        val fieldPlantType = fieldPlant.plantType

        val step = fieldPlantType.weedingStep
        val dueWeeding = if (step != null) {
            //  step-based periodic weeding (e.g., Potato every 2 ticks)
            val base = fieldPlant.lastWeededAt ?: fieldPlant.sowedAtTick
            val dif = (yearTick - base + Constants.MAX_YEAR_TICKS) % Constants.MAX_YEAR_TICKS
            dif > 0 && dif % step == 0 && fieldPlant.lastWeededAt != yearTick
        } else {
            val ticksInYear = Constants.MAX_YEAR_TICKS
            val sinceSow = (yearTick - fieldPlant.sowedAtTick + ticksInYear) % ticksInYear
            sinceSow in fieldPlantType.weedingTicks && fieldPlant.lastWeededAt != yearTick
        }

        if (dueWeeding) actionsNeeded.add(ActionType.WEEDING)
    }

    private fun addFieldHarvestIfDue(
        actionsNeeded: MutableList<ActionType>,
        yearTick: Int
    ) {
        val p = plant ?: return

        val fieldPlant = p as? FieldPlant ?: return
        if (state != PlantableState.GROWING || p.harvestEstimate == 0) return // early-exit
        when (val plantType = fieldPlant.plantType) {
            FieldPlantType.POTATO -> {
                if (yearTick in fieldPlant.plantType.harvestingWindow) {
                    actionsNeeded.add(ActionType.HARVESTING)
                }
            }
            FieldPlantType.WHEAT -> {
                val w = extendWithLateWindowWithTwoTicks(plantType.harvestingWindow)
                if (yearTick in w) actionsNeeded.add(ActionType.HARVESTING)
            }
            FieldPlantType.OAT -> {
                val w = extendWithLateWindowWithTwoTicks(plantType.harvestingWindow)
                if (yearTick in w) actionsNeeded.add(ActionType.HARVESTING)
            }
            FieldPlantType.PUMPKIN -> {
                if (yearTick in fieldPlant.plantType.harvestingWindow) {
                    actionsNeeded.add(ActionType.HARVESTING)
                }
            }
        }
    }

    private fun addFieldSowingIfDue(
        actionsNeeded: MutableList<ActionType>,
        yearTick: Int
    ) {
        if (state != PlantableState.EMPTY) return
        for (p in possiblePlantTypes) {
            val fieldPlantType = p as? FieldPlantType ?: return
            val sowingWindowWithLate = extendWithLateWindowWithTwoTicks(fieldPlantType.sowingWindow)
            if (yearTick in sowingWindowWithLate) {
                actionsNeeded.add(ActionType.SOWING)
            }
        }
    }

    /* ---------------- PLANTATION ---------------- */

    private fun addPlantationMowingIfDue(
        actionsNeeded: MutableList<ActionType>,
        yearTick: Int
    ) {
        if (state != PlantableState.GROWING) return
        if (plant?.harvestEstimate == 0) return
        val pl = (plant ?: error("null assertion message 4")) as PlantationPlant
        val pt = pl.plantType
        if (yearTick in pt.mowingTicks && pl.needToBeMowedAfter == 0) {
            actionsNeeded.add(ActionType.MOWING)
        }
    }

    private fun addPlantationCuttingIfDue(
        actionsNeeded: MutableList<ActionType>,
        yearTick: Int,
    ) {
        val p = plant ?: return // local snapshot, early-exit if null
        val plantationPlant = p as? PlantationPlant ?: return
        if (state != PlantableState.GROWING) return
        if (plant?.harvestEstimate == 0) return
        val plantationPlantType = plantationPlant.plantType
        if (yearTick in plantationPlantType.cuttingWindow && !plantationPlant.alreadyCut
        ) {
            actionsNeeded.add(ActionType.CUTTING)
        }
    }

    private fun addPlantationHarvestIfDue(
        actionsNeeded: MutableList<ActionType>,
        yearTick: Int,
        missed: Boolean = false
    ) {
        if (!missed && plant?.harvestEstimate == 0) return
        if (state != PlantableState.GROWING) return
        when (val pt = (plant?.plantType ?: error("null assertion message 1")) as PlantationPlantType) {
            PlantationPlantType.APPLE,
            PlantationPlantType.CHERRY,
            PlantationPlantType.ALMOND -> {
                val w = extendWithLateWindowWithOneTick(pt.harvestingWindow)
                if (yearTick in w) actionsNeeded.add(ActionType.HARVESTING)
            }
            PlantationPlantType.GRAPE -> {
                val w = extendWithLateWindowWithThreeTicks(pt.harvestingWindow)
                if (yearTick in w) actionsNeeded.add(ActionType.HARVESTING)
            }
        }
    }

    // helper functions for late actions

    /**
     * Extends the given harvesting window with three additional ticks based on specific rules.
     *
     * @param currentWindow the original harvesting window to be extended
     * @return a new list representing the extended harvesting window
     */
    fun extendWithLateWindowWithThreeTicks(currentWindow: List<Int>): List<Int> {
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

    /**
     * Extends the given harvesting window with three additional ticks based on specific rules.
     *
     * @param currentWindow the original harvesting window to be extended
     * @return a new list representing the extended harvesting window
     */
    fun extendWithLateWindowWithOneTick(currentWindow: List<Int>): List<Int> {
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

    /**
     * Extends the given harvesting window with two additional ticks based on specific rules.
     *
     * @param currentWindow the original harvesting window to be extended
     * @return a new list representing the extended harvesting window
     */
    fun extendWithLateWindowWithTwoTicks(currentWindow: List<Int>): List<Int> {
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
}
