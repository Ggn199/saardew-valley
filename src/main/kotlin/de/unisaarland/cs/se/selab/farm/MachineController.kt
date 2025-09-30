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
// Replace the existing runMachine with this version:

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
        // Resolve farm id exactly like canReach does: from the START tile (may be null on roads/meadows)
        val startFarmId: Int? = tileMap.getTileById(machine.locatedTileId)?.ownerId

        // Pre-filter once via reachability set (O(1) membership via HashSet)
        val initialReachable = computeReachableSet(
            tileMap = tileMap,
            startId = machine.locatedTileId,
            withHarvest = machine.isCarryingHarvest,
            machineFarmId = startFarmId
        )

        val plantables = plantableIds
            .asSequence()
            .mapNotNull { tileMap.getTileById(it) as? Plantable }
            .filter { it.id in initialReachable }
            .sortedBy { it.id }
            .toMutableList()

        if (plantables.isEmpty()) return

        val visited = mutableListOf<Int>()

        // First action
        val first = plantables.removeFirst()
        actOnceOn(
            machine = machine,
            tile = first,
            actionType = actiontype,
            defaultPlantType = plantType,
            currentTick = currentTick,
            yearTick = yearTick,
            sowingPlan = sowingPlan,
            visited = visited
        )

        // Continuation: recompute one reachability set per hop (to respect cargo/village constraint),
        // intersect with radius-2 neighborhood, choose lowest id
        while (canContinue(machine) && plantables.isNotEmpty()) {
            val next = selectNextPlantable(
                tileMap = tileMap,
                machine = machine,
                candidates = plantables
            ) ?: break

            actOnceOn(
                machine = machine,
                tile = next,
                actionType = actiontype,
                defaultPlantType = plantType,
                currentTick = currentTick,
                yearTick = yearTick,
                sowingPlan = sowingPlan,
                visited = visited
            )
            plantables.removeIf { it.id == next.id }
        }

        // Unchanged return behavior and logging
        returnToFarmstead(machine, farmsteadIds, visited, tileMap, plantType)
    }

    /* ---------- tiny helpers to keep complexity low (inside MachineController) ---------- */

    private fun actOnceOn(
        machine: Machine,
        tile: Plantable,
        actionType: ActionType,
        defaultPlantType: PlantType,
        currentTick: Int,
        yearTick: Int,
        sowingPlan: SowingPlan?,
        visited: MutableList<Int>
    ) {
        moveMachineTo(machine, tile)
        visited.add(tile.id)

        val chosenType =
            if (actionType == ActionType.CUTTING) {
                tile.plant?.plantType ?: defaultPlantType
            } else {
                defaultPlantType
            }

        doAction(machine, actionType, chosenType, tile, currentTick, yearTick, sowingPlan)
    }

    private fun selectNextPlantable(
        tileMap: TileMap,
        machine: Machine,
        candidates: List<Plantable>
    ): Plantable? {
        val inRadius = tileMap.getTileIdsInRadius(machine.locatedTileId, 2).toHashSet()
        val hopFarmId: Int? = tileMap.getTileById(machine.locatedTileId)?.ownerId
        val hopReachable = computeReachableSet(
            tileMap = tileMap,
            startId = machine.locatedTileId,
            withHarvest = machine.isCarryingHarvest,
            machineFarmId = hopFarmId
        )

        return candidates
            .asSequence()
            .filter { it.id in inRadius && it.id in hopReachable }
            .minByOrNull { it.id }
    }

    private fun computeReachableSet(
        tileMap: TileMap,
        startId: Int,
        withHarvest: Boolean,
        machineFarmId: Int?
    ): Set<Int> {
        val visited = mutableSetOf<Int>()
        val queue = ArrayDeque<Int>()
        visited.add(startId)
        queue.add(startId)

        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()
            val currentTile = tileMap.getTileById(current) ?: continue
            for (adj in tileMap.getAdjacentTiles(currentTile)) { // uses your topology
                val adjId = adj.id
                if (adjId !in visited && tileMap.isValidStep(adj, machineFarmId, withHarvest)) {
                    visited.add(adjId)
                    queue.add(adjId)
                }
            }
        }
        return visited
    }

    /**
     * Runs the machine to drain (irrigate, weed, mow) the given plantables.
     *
     * @param machine The machine to be run.
     * @param tileMap The tile map of the farm.
     * @param plantableIds The list of plantables to act upon.
     * @param actionType The type of action to perform (e.g., irrigating, weeding, mowing).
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
        // Resolve farm id at current position (matches canReach semantics)
        val startFarmId: Int? = tileMap.getTileById(machine.locatedTileId)?.ownerId

        // Pre-filter once by reachability using a single BFS from the start
        val initialReachable = computeReachableSet(
            tileMap = tileMap,
            startId = machine.locatedTileId,
            withHarvest = machine.isCarryingHarvest,
            machineFarmId = startFarmId
        )

        val plantables = plantableIds
            .asSequence()
            .mapNotNull { tileMap.getTileById(it) as? Plantable }
            .filter { it.id in initialReachable }
            .toMutableList()

        if (plantables.isEmpty()) return

        val visited = mutableListOf<Int>()

        // First tile (respect "mustStartOnField" for IRRIGATING)
        val first = chooseFirstTileForDrain(actionType, mustStartOnField, plantables) ?: return
        actOnceOnDrain(machine, first, actionType, currentTick, yearTick, visited)

        // Continue while time remains; per-hop: ONE BFS + a radius-2 set
        while (canContinue(machine) && plantables.isNotEmpty()) {
            val next = selectNextPlantableForDrain(tileMap, machine, actionType, plantables) ?: break
            actOnceOnDrain(machine, next, actionType, currentTick, yearTick, visited)
            plantables.removeIf { it.id == next.id }
        }

        // Same return behavior (dummy type only for harvest logging aggregation)
        val dummyType = visited.firstNotNullOfOrNull {
            (tileMap.getTileById(it) as? Plantable)?.plant?.plantType
        } ?: machine.plants.first()

        returnToFarmstead(machine, farmsteadIds, visited, tileMap, dummyType)
    }

    /* ---------------- tiny helpers to keep complexity low ---------------- */

    private fun chooseFirstTileForDrain(
        actionType: ActionType,
        mustStartOnField: Boolean,
        plantables: MutableList<Plantable>
    ): Plantable? {
        if (actionType == ActionType.IRRIGATING && mustStartOnField) {
            val idx = plantables.indexOfFirst { it.type == TileType.FIELD }
            return if (idx >= 0) plantables.removeAt(idx) else null
        }
        return plantables.removeFirstOrNull()
    }

    private fun selectNextPlantableForDrain(
        tileMap: TileMap,
        machine: Machine,
        actionType: ActionType,
        plantables: List<Plantable>
    ): Plantable? {
        val inRadius = tileMap.getTileIdsInRadius(machine.locatedTileId, 2).toHashSet()
        val hopFarmId: Int? = tileMap.getTileById(machine.locatedTileId)?.ownerId
        val hopReachable = computeReachableSet(
            tileMap = tileMap,
            startId = machine.locatedTileId,
            withHarvest = machine.isCarryingHarvest,
            machineFarmId = hopFarmId
        )

        val candidates = plantables.filter { it.id in inRadius && it.id in hopReachable }
        if (candidates.isEmpty()) return null

        return if (actionType == ActionType.IRRIGATING) {
            // Prefer fields when irrigating (preserves original behavior)
            candidates.firstOrNull { it.type == TileType.FIELD } ?: candidates.minByOrNull { it.id }
        } else {
            candidates.minByOrNull { it.id }
        }
    }

    private fun actOnceOnDrain(
        machine: Machine,
        tile: Plantable,
        actionType: ActionType,
        currentTick: Int,
        yearTick: Int,
        visited: MutableList<Int>
    ) {
        moveMachineTo(machine, tile)
        visited.add(tile.id)
        val pt = tile.plant?.plantType ?: return
        doAction(machine, actionType, pt, tile, currentTick, yearTick, null)
    }

//    private fun chooseFirstTile(
//        actionType: ActionType,
//        mustStartOnField: Boolean,
//        plantables: MutableList<Plantable>
//    ): Plantable? {
//        return if (actionType == ActionType.IRRIGATING && mustStartOnField) {
//            plantables.firstOrNull { it.type == TileType.FIELD }?.also { plantables.remove(it) }
//        } else {
//            plantables.removeFirstOrNull()
//        }
//    }

//    private fun chooseNextTile(
//        machine: Machine,
//        tileMap: TileMap,
//        actionType: ActionType,
//        plantables: List<Plantable>,
//        reachable: Set<Int> // 🚀 pass in reachable set
//    ): Plantable? {
//        val inRadius = tileMap.getTileIdsInRadius(machine.locatedTileId, 2).toSet()
//        val candidates = plantables.filter { it.id in inRadius && it.id in reachable }
//        if (candidates.isEmpty()) return null
//
//        return if (actionType == ActionType.IRRIGATING) {
//            candidates.firstOrNull { it.type == TileType.FIELD } ?: candidates.minByOrNull { it.id }
//        } else {
//            candidates.minByOrNull { it.id }
//        }
//    }

//    private fun actOnTile(
//        machine: Machine,
//        tile: Plantable,
//        actionType: ActionType,
//        currentTick: Int,
//        yearTick: Int,
//        visited: MutableList<Int>
//    ) {
//        moveMachineTo(machine, tile)
//        visited.add(tile.id)
//        tile.plant?.plantType?.let {
//            doAction(machine, actionType, it, tile, currentTick, yearTick, null)
//        }
//    }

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
