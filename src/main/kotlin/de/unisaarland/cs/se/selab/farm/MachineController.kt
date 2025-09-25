package de.unisaarland.cs.se.selab.farm

import de.unisaarland.cs.se.selab.ActionType
import de.unisaarland.cs.se.selab.Constants
import de.unisaarland.cs.se.selab.Logger
import de.unisaarland.cs.se.selab.map.Plantable
import de.unisaarland.cs.se.selab.map.PlantableState
import de.unisaarland.cs.se.selab.map.Tile
import de.unisaarland.cs.se.selab.map.TileMap
import de.unisaarland.cs.se.selab.map.TileType
import de.unisaarland.cs.se.selab.plant.FieldPlant
import de.unisaarland.cs.se.selab.plant.FieldPlantType
import de.unisaarland.cs.se.selab.plant.PlantType
import de.unisaarland.cs.se.selab.plant.PlantationPlant

/**
 * Controls the actions of a machine on the farm.
 */
class MachineController {
    /**
     * Runs the machine to perform actions on the given plantables.
     *
     * @param machine The machine to be run.
     * @param tileMap The tile map of the farm.
     * @param plantables The list of plantables to act upon.
     * @param actiontype The type of action to perform (e.g., sowing, harvesting).
     * @param plantType The type of plant involved in the action.
     * @param farmsteadIds The list of farmstead tile IDs for returning after actions.
     * @param currentTick The current tick in the simulation.
     * @param yearTick The current tick within the year.
     * @param sowingPlanId The ID of the sowing plan, if applicable.
     */
    fun runMachine(
        machine: Machine,
        tileMap: TileMap,
        plantableIds: MutableList<Int>,
        actiontype: ActionType,
        plantType: PlantType,
        farmsteadIds: List<Int>,
        currentTick: Int,
        yearTick: Int,
        sowingPlanId: Int?
    ) {
        val plantables = plantableIds.mapNotNull { tileMap.getTileById(it) as? Plantable }
            .toMutableList()
        if (tileMap.canReach(machine.locatedTileId, plantables.first().id, machine.isCarryingHarvest)) {
            val plantablesVisited = mutableListOf<Int>()
            val plantableId = plantables.first().id
            moveMachineTo(machine, tileMap.getTileById(plantableId))
            plantablesVisited.add(plantables.first().id)
            doAction(machine, actiontype, plantType, plantables.first(), currentTick, yearTick, sowingPlanId)
            plantables.removeAt(0)
            while (canContinue(machine) && plantables.isNotEmpty()) {
                val nextTile = tileMap.getNextTileInRange(
                    machine.locatedTileId,
                    plantables.mapNotNull { tileMap.getTileById(it.id) }
                )
                if (nextTile != null) {
                    moveMachineTo(machine, nextTile)
                    plantablesVisited.add(nextTile.id)
                    doAction(machine, actiontype, plantType, plantables.first(), currentTick, yearTick, sowingPlanId)
                    plantables.removeAt(0)
                } else {
                    returnToFarmstead(machine, farmsteadIds, plantablesVisited, tileMap, plantType)
                }
            }
            returnToFarmstead(machine, farmsteadIds, plantablesVisited, tileMap, plantType)
        } else {
            return
        }
    }

    /**
     * Moves the machine to the specified tile.
     *
     * @param machine The machine to be moved.
     * @param tile The target tile to move the machine to. If null, the machine remains in its current location.
     */
    fun moveMachineTo(machine: Machine, tile: Tile?) {
        machine.locatedTileId = tile?.id ?: machine.locatedTileId
    }

    /**
     * Performs the specified action with the machine on the given plantable.
     *
     * @param machine The machine performing the action.
     * @param action The type of action to perform (e.g., sowing, harvesting).
     * @param plantType The type of plant involved in the action.
     * @param plantable The plantable on which the action is performed.
     * @param currentTick The current tick in the simulation.
     * @param yearTick The current tick within the year.
     * @param sowingPlanId The ID of the sowing plan, if applicable.
     */
    fun doAction(
        machine: Machine,
        action: ActionType,
        plantType: PlantType,
        plantable: Plantable,
        currentTick: Int,
        yearTick: Int,
        sowingPlanId: Int?
    ) {
        if (plantable.operatedOnCurrentTick) return // quick fix but we should talk about this
        Logger.logFarmAction(machine.id, action, plantable.id, machine.duration)
        when (action) {
            ActionType.SOWING -> {
                val plant = FieldPlant(plantType as FieldPlantType, 0, yearTick)
                plantable.plant = plant
                plantable.state = PlantableState.GROWING
                plant.harvestEstimate = plantType.initialHarvestEstimate
                plantable.operatedOnCurrentTick = true
                if (sowingPlanId != null) {
                    Logger.logFarmSowing(machine.id, plantType, sowingPlanId)
                }
            }

            ActionType.HARVESTING -> {
                val amount = plantable.plant?.harvestEstimate ?: 0
                val planttype = plantable.plant?.plantType
                plantable.plant?.harvestEstimate = 0
                plantable.addHarvest(plantable.harvestedAmountInTick, plantType, amount)
                plantable.addHarvest(plantable.harvestedAmountInSimulation, plantType, amount)
                if (plantable.type == TileType.FIELD) {
                    plantable.plant = null
                }
                plantable.operatedOnCurrentTick = true
                plantable.fallowForTicks = Constants.FALLOW_DURATION
                plantable.harvestedAtYearTick = yearTick
                machine.isCarryingHarvest = true
                when (plantable.type) {
                    TileType.FIELD -> plantable.state = PlantableState.FALLOW
                    // TileType.PLANTATION -> plantable.state = PlantableState.EMPTY
                    // I did not add this for now because plantations will grow continuously
                    else -> {}
                }
                if (planttype != null) {
                    Logger.logFarmHarvest(machine.id, amount, planttype)
                }
            }

            ActionType.CUTTING -> {
                val plant = (plantable.plant ?: error("assertion message")) as PlantationPlant
                plant.alreadyCut = true
                plant.cutAtTick = currentTick
                plantable.operatedOnCurrentTick = true
            }

            ActionType.IRRIGATING -> {
                plantable.moisture = plantable.moistureCapacity
                plantable.operatedOnCurrentTick = true
            }

            ActionType.WEEDING -> {
                val plant = (plantable.plant ?: error("null assertion message")) as FieldPlant
                plant.lastWeededAt = currentTick
                plantable.operatedOnCurrentTick = true
            }

            ActionType.MOWING -> {
                val plant = (plantable.plant ?: error("null assertion message")) as PlantationPlant
                plant.needToBeMowedAfter = 1
                plantable.operatedOnCurrentTick = true
            }
        }
        machine.dayCounter += machine.duration
        machine.used = true
    }

    /**
     * Checks if the machine is currently broken.
     *
     * @param machine The machine to check.
     * @return true if the machine is broken, false otherwise.
     */
    fun isBroken(machine: Machine): Boolean {
        return machine.brokenTicksLeft > 0
    }

    /**
     * Determines if the machine can continue its operation based on its condition and remaining time.
     *
     * @param machine The machine to check.
     * @return true if the machine can continue, false otherwise.
     */
    fun canContinue(machine: Machine): Boolean {
        return !(isBroken(machine) || Constants.DAYS_IN_TICK - machine.dayCounter < machine.duration)
    }

    /**
     * Returns the machine to the farmstead after completing its actions.
     *
     * @param machine The machine to be returned.
     * @param farmsteadIds The list of farmstead tile IDs for potential return locations.
     * @param plantablesVisited The list of plantable tile IDs that the machine visited during its operation.
     * @param tileMap The tile map of the farm.
     * @param plantType The type of plant involved in the machine's actions.
     */
    fun returnToFarmstead(
        machine: Machine,
        farmsteadIds: List<Int>,
        plantablesVisited: MutableList<Int>,
        tileMap: TileMap,
        plantType: PlantType
    ) {
        if (machine.locatedTileId == machine.homeFarmsteadTileId) {
            return
        }
        val targetId: Int? =
            if (tileMap.canReach(machine.locatedTileId, machine.homeFarmsteadTileId, machine.isCarryingHarvest)) {
                machine.homeFarmsteadTileId
            } else {
                farmsteadIds.sorted().filter { tileMap.getTileById(it)?.shed ?: false }.firstOrNull {
                    tileMap.canReach(machine.locatedTileId, it, machine.isCarryingHarvest)
                }
            }

        if (targetId != null) {
            moveMachineTo(machine, tileMap.getTileById(targetId))
            machine.isCarryingHarvest = false
            Logger.logFarmMachineReturned(machine.id, machine.locatedTileId)

            val sumOfHarvest = plantablesVisited
                .mapNotNull { tileMap.getTileById(it) as? Plantable }
                .sumOf { p -> p.harvestedAmountInTick.values.sum() }
            if (sumOfHarvest > 0) {
                Logger.logMachineHarvested(machine.id, sumOfHarvest, plantType)
            }
        } else {
            machine.stuck = true
            Logger.logFarmMachineDidNotReturn(machine.id)
        }
    }
}
