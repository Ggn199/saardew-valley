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
     * @param plantableIds The list of plantables to act upon.
     * @param actiontype The type of action to perform (e.g., sowing, harvesting).
     * @param plantType The type of plant involved in the action.
     * @param farmsteadIds The list of farmstead tile IDs for returning after actions.
     * @param currentTick The current tick in the simulation.
     * @param yearTick The current tick within the year.
     * @param sowingPlan The sowing plan, if applicable.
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
        sowingPlan: SowingPlan?
    ) {
        var reachable = tileMap.reachableFrom(machine.locatedTileId, machine.isCarryingHarvest)

        val plantables = plantableIds.mapNotNull {
            tileMap.getTileById(it) as? Plantable
        }.filter {
            it.id in reachable
        }.toMutableList()
        if (plantables.isEmpty()) return

        val plantablesVisited = mutableListOf<Int>()

        // Start with the first reachable tile
        val first: Plantable = when (actiontype) {
            ActionType.CUTTING -> { plantables.removeFirstOrNull() }
            else -> {
                val match = plantables.firstOrNull { it.plant?.plantType == plantType }
                match?.also { plantables.remove(it) }
            }
        } ?: return
        moveMachineTo(machine, first)

        if (actiontype == ActionType.CUTTING) { // Special case for cutting
            doAction(machine, actiontype, first.plant?.plantType ?: plantType, first, currentTick, yearTick, sowingPlan)
        } else {
            doAction(machine, actiontype, plantType, first, currentTick, yearTick, sowingPlan)
        }
        plantablesVisited.add(first.id)

        // Continue while the machine can act and there are reachable targets nearby
        while (canContinue(machine) && plantables.isNotEmpty()) {
            // recompute reachable set from *current* position
            reachable = tileMap.reachableFrom(machine.locatedTileId, machine.isCarryingHarvest)

            val inRadius = tileMap.getTileIdsInRadius(machine.locatedTileId, 2).toSet()
//            val nextTile = plantables
//                .asSequence()
//                .filter { it.id in inRadius && it.id in reachable }
//                .minByOrNull { it.id }
//                ?: break

            val nextTile = plantables
                .asSequence()
                .filter { it.id in inRadius && it.id in reachable }
                .filter { actiontype == ActionType.CUTTING || it.plant?.plantType == plantType }
                .minByOrNull { it.id } ?: break

            val nextType = if (actiontype == ActionType.CUTTING) {
                nextTile.plant?.plantType ?: plantType
            } else {
                plantType
            }

            moveMachineTo(machine, nextTile)
            if (actiontype == ActionType.CUTTING) {
                doAction(
                    machine,
                    actiontype,
                    nextType,
                    nextTile,
                    currentTick,
                    yearTick,
                    sowingPlan
                )
            } else {
                doAction(machine, actiontype, plantType, nextTile, currentTick, yearTick, sowingPlan)
            }
            plantablesVisited.add(nextTile.id)

            // Remove it from remaining list
            plantables.removeIf { it.id == nextTile.id }
        }

        returnToFarmstead(machine, farmsteadIds, plantablesVisited, tileMap, plantType)
    }

    /**
     * Runs the machine to drain (irrigate, weed, mow) the given plantables.
     *
     * @param machine The machine to be run.
     * @param tileMap The tile map of the farm.
     * @param plantableIds The list of plantables to act upon.
     * @param actionType The type of action to perform (e.g., irrigating, weeding, mowing).
     * @param plantType The type of plant involved in the action.
     * @param farmsteadIds The list of farmstead tile IDs for returning after actions.
     * @param currentTick The current tick in the simulation.
     * @param yearTick The current tick within the year.
     */
    fun runDrainMachine(
        machine: Machine,
        tileMap: TileMap,
        plantableIds: MutableList<Int>,
        actionType: ActionType,
        farmsteadIds: List<Int>,
        currentTick: Int,
        yearTick: Int,
        mustStartOnField: Boolean
    ) {
        val reachable = tileMap.reachableFrom(machine.locatedTileId, machine.isCarryingHarvest)

        val plantables = plantableIds.mapNotNull { tileMap.getTileById(it) as? Plantable }
            .filter { it.id in reachable }
            .toMutableList()
        if (plantables.isEmpty()) return

        val visited = mutableListOf<Int>()
        val first = chooseFirstTile(actionType, mustStartOnField, plantables) ?: return

        actOnTile(machine, first, actionType, currentTick, yearTick, visited)

        while (canContinue(machine) && plantables.isNotEmpty()) {
            val next = chooseNextTile(machine, tileMap, actionType, plantables, reachable) ?: break
            actOnTile(machine, next, actionType, currentTick, yearTick, visited)
            plantables.removeIf { it.id == next.id }
        }

        val dummyType = visited.firstNotNullOfOrNull {
            (tileMap.getTileById(it) as? Plantable)?.plant?.plantType
        } ?: machine.plants.first()

        returnToFarmstead(machine, farmsteadIds, visited, tileMap, dummyType)
    }

    private fun chooseFirstTile(
        actionType: ActionType,
        mustStartOnField: Boolean,
        plantables: MutableList<Plantable>
    ): Plantable? {
        return if (actionType == ActionType.IRRIGATING && mustStartOnField) {
            plantables.firstOrNull { it.type == TileType.FIELD }?.also { plantables.remove(it) }
        } else {
            plantables.removeFirstOrNull()
        }
    }

    private fun chooseNextTile(
        machine: Machine,
        tileMap: TileMap,
        actionType: ActionType,
        plantables: List<Plantable>,
        reachable: Set<Int> // 🚀 pass in reachable set
    ): Plantable? {
        val inRadius = tileMap.getTileIdsInRadius(machine.locatedTileId, 2).toSet()
        val candidates = plantables.filter { it.id in inRadius && it.id in reachable }
        if (candidates.isEmpty()) return null

        return if (actionType == ActionType.IRRIGATING) {
            candidates.firstOrNull { it.type == TileType.FIELD } ?: candidates.minByOrNull { it.id }
        } else {
            candidates.minByOrNull { it.id }
        }
    }

    private fun actOnTile(
        machine: Machine,
        tile: Plantable,
        actionType: ActionType,
        currentTick: Int,
        yearTick: Int,
        visited: MutableList<Int>
    ) {
        moveMachineTo(machine, tile)
        visited.add(tile.id)
        tile.plant?.plantType?.let {
            doAction(machine, actionType, it, tile, currentTick, yearTick, null)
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

    // --- tiny helpers ------------------------------------------------------------
    private fun Machine.logAction(action: ActionType, plantable: Plantable) =
        Logger.logFarmAction(id, action, plantable.id, duration)

    private fun markOperated(plantable: Plantable) {
        plantable.operatedOnCurrentTick = true
    }

    // Field-only
    private fun doWeeding(machine: Machine, plantable: Plantable, yearTick: Int) {
        val plant = plantable.plant as? FieldPlant ?: return
        plant.lastWeededAt = yearTick
        markOperated(plantable)
        machine.logAction(ActionType.WEEDING, plantable)
    }

    // Plantation-only
    private fun doCutting(machine: Machine, plantable: Plantable) {
        val plant = plantable.plant as? PlantationPlant ?: return
        plant.alreadyCut = true
        markOperated(plantable)
        machine.logAction(ActionType.CUTTING, plantable)
    }

    // Plantation-only
    private fun doMowing(machine: Machine, plantable: Plantable) {
        val plant = plantable.plant as? PlantationPlant ?: return
        plant.needToBeMowedAfter = 1
        markOperated(plantable)
        machine.logAction(ActionType.MOWING, plantable)
    }

    private fun doIrrigating(machine: Machine, plantable: Plantable) {
        plantable.moisture = plantable.moistureCapacity
        markOperated(plantable)
        machine.logAction(ActionType.IRRIGATING, plantable)
    }

    private fun doSowing(
        machine: Machine,
        plantType: PlantType,
        plantable: Plantable,
        yearTick: Int,
        sowingPlan: SowingPlan?
    ) {
        val fieldType = plantType as? FieldPlantType ?: return
        val plant = FieldPlant(fieldType, sowedAtTick = yearTick, lastWeededAt = null)
        plant.harvestEstimate = plantType.initialHarvestEstimate
        plantable.plant = plant
        plantable.state = PlantableState.GROWING
        markOperated(plantable)
        machine.logAction(ActionType.SOWING, plantable)
        sowingPlan?.completed = true
        if (sowingPlan != null) {
            Logger.logFarmSowing(machine.id, plantType, sowingPlan.id)
        }
    }

    private fun doHarvesting(
        machine: Machine,
        plantable: Plantable,
        yearTick: Int,
    ) {
        val plant = plantable.plant ?: return
        if (plant.harvestEstimate == 0) return

        val amount = plant.harvestEstimate
        val harvestedType = plant.plantType
        plant.harvestEstimate = 0

        // record both per-tick and per-simulation
        plantable.addHarvest(plantable.harvestedAmountInTick, harvestedType, amount)
        plantable.addHarvest(plantable.harvestedAmountInSimulation, harvestedType, amount)

        if (plantable.type == TileType.FIELD) {
            plantable.plant = null
            plantable.state = PlantableState.FALLOW
            plantable.fallowForTicks = Constants.FALLOW_DURATION
        } else {
            (plant as PlantationPlant).alreadyCut = false
        }

        plantable.harvestedAtYearTick = yearTick
        machine.isCarryingHarvest = true

        markOperated(plantable)
        machine.logAction(ActionType.HARVESTING, plantable)
        Logger.logFarmHarvest(machine.id, amount, harvestedType)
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
     * @param sowingPlan The sowing plan, if applicable.
     */
    fun doAction(
        machine: Machine,
        action: ActionType,
        plantType: PlantType,
        plantable: Plantable,
        currentTick: Int,
        yearTick: Int,
        sowingPlan: SowingPlan?
    ) {
        if (plantable.operatedOnCurrentTick) return
        if (currentTick < 0) { return } // redundant check
        when (action) {
            ActionType.SOWING -> doSowing(machine, plantType, plantable, yearTick, sowingPlan)
            ActionType.HARVESTING -> doHarvesting(machine, plantable, yearTick)
            ActionType.CUTTING -> doCutting(machine, plantable)
            ActionType.IRRIGATING -> doIrrigating(machine, plantable)
            ActionType.WEEDING -> doWeeding(machine, plantable, yearTick)
            ActionType.MOWING -> doMowing(machine, plantable)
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
