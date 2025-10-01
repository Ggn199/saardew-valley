package de.unisaarland.cs.se.selab.farm

import de.unisaarland.cs.se.selab.ActionType
import de.unisaarland.cs.se.selab.Logger
import de.unisaarland.cs.se.selab.map.Plantable
import de.unisaarland.cs.se.selab.map.PlantableState
import de.unisaarland.cs.se.selab.map.TileMap
import de.unisaarland.cs.se.selab.map.TileType
import de.unisaarland.cs.se.selab.plant.FieldPlantType
import de.unisaarland.cs.se.selab.plant.PlantType
import de.unisaarland.cs.se.selab.plant.PlantationPlant

/**
 * Handles all farms and their operations during the farm phase.
 *
 * @property tilemap The tile map of the game.
 * @property farms The list of farms in the game.
 */
class FarmHandler(
    var tilemap: TileMap,
    var farms: MutableList<Farm>,
) {
    var machineController = MachineController()

    /**
     * Starts the farm phase for all farms.
     *
     * @param currentTick The current tick in the game.
     * @param yearTick The current tick within the year (0-23).
     */
    fun startFarmPhase(currentTick: Int, yearTick: Int) {
        for (farm in farms.sortedBy { it.id }) {
            Logger.logFarmStart(farm.id)
            startFarming(farm, currentTick, yearTick)
            Logger.logFarmFinished(farm.id)
        }
    }

    /**
     * Starts farming operations for a given farm.
     *
     * @param farm The farm to operate on.
     * @param yearTick The current tick within the year (0-23).
     */
    // ---------- Orchestrator -----------------------------------------------------

    private fun startFarming(farm: Farm, currentTick: Int, yearTick: Int) {
        val (fieldsAll, plantationsAll) = gatherPlantables(farm)
        val machines = farm.machines.sortedBy { it.id }.toMutableList()
        resetFarmState(fieldsAll, plantationsAll, machines, farm)

        val activePlans = filterAndOrderActivePlans(farm.sowingPlans.toMutableList(), currentTick)
        val activePlansIds = activePlans.map { it.id }
        Logger.logFarmSowingPlans(farm.id, activePlansIds)

        val spThatIsDoableInYearTick = mutableListOf<SowingPlan>()
        val helperField: Plantable? = fieldsAll.firstOrNull() // pick any plantable for the late-window helper

        for (sp in activePlans) {
            val baseWindow = sp.fieldPlantType.sowingWindow
            // extend the window by up to two extra ticks using the helper on Plantable
            val extendedWindow = helperField?.extendWithLateWindowWithTwoTicks(baseWindow) ?: baseWindow

            if (yearTick in extendedWindow) {
                spThatIsDoableInYearTick.add(sp)
            }
        }
        val fields = fieldsAll.sortedBy { it.id }.toMutableList()
        val plantations = plantationsAll.sortedBy { it.id }.toMutableList()
        runSowingPhase(fields, spThatIsDoableInYearTick, machines, farm.farmsteads, currentTick, yearTick, farm)
        runHarvestAndCuttingPhase(fields, plantations, machines, farm.farmsteads, currentTick, yearTick)

        val plantables = (fields.sortedBy { it.id } + plantations.sortedBy { it.id }).toMutableList()
        drainMachines(
            machines.sortedWith(compareBy({ it.duration }, { it.id })).toMutableList(),
            plantables,
            farm.farmsteads,
            currentTick,
            yearTick,
            listOf(ActionType.IRRIGATING, ActionType.WEEDING),
            true
        )
        // only passing plantations in second call
        val plantationCandidates = plantables
            .filter { it.type == TileType.PLANTATION && !it.operatedOnCurrentTick }
            .toMutableList()

        drainMachines(
            machines.sortedWith(compareBy({ it.duration }, { it.id })).toMutableList(),
            plantationCandidates,
            farm.farmsteads,
            currentTick,
            yearTick,
            listOf(ActionType.IRRIGATING, ActionType.MOWING),
            false
        )
    }

// ---------- Small helpers (single-purpose) ----------------------------------

    private fun gatherPlantables(farm: Farm): Pair<List<Plantable>, List<Plantable>> {
        val fields = farm.fields.mapNotNull { tilemap.getTileById(it) as? Plantable }
            .filter { it.type != TileType.VILLAGE }.toMutableList()
        val plantations = farm.plantations.mapNotNull { tilemap.getTileById(it) as? Plantable }.toMutableList()
        return fields to plantations
    }

    private fun resetFarmState(
        fields: List<Plantable>,
        plantations: List<Plantable>,
        machines: MutableList<Machine>,
        farm: Farm,
    ) {
        // Order mirrors your previous code
        resetAllPlantables((plantations + fields).toMutableList())
        resetAllMachines(machines, farm)
    }

    private fun runSowingPhase(
        fields: List<Plantable>,
        plans: List<SowingPlan>,
        machines: MutableList<Machine>,
        farmsteads: List<Int>,
        currentTick: Int,
        yearTick: Int,
        farm: Farm
    ) {
        if (plans.isEmpty() || machines.isEmpty()) return

        val sowingMachines = filterForAvailableMachinesThatCanDo(ActionType.SOWING, machines).toMutableList()
        if (sowingMachines.isEmpty()) return

        startSowing(
            fields.toMutableList(),
            plans.toMutableList(),
            sowingMachines,
            farmsteads.toMutableList(),
            currentTick,
            yearTick,
            farm
        )
    }

    private fun runHarvestAndCuttingPhase(
        fields: List<Plantable>,
        plantations: List<Plantable>,
        machines: MutableList<Machine>,
        farmsteads: List<Int>,
        currentTick: Int,
        yearTick: Int
    ) {
        startOperation(
            ActionType.HARVESTING,
            plantations.sortedBy { it.id }.toMutableList(),
            machines,
            farmsteads.toMutableList(),
            currentTick,
            yearTick
        )
        startOperation(
            ActionType.HARVESTING,
            fields.sortedBy { it.id }.toMutableList(),
            machines,
            farmsteads.sortedBy { it }.toMutableList(),
            currentTick,
            yearTick
        )
        startOperation(
            ActionType.CUTTING,
            plantations.sortedBy { it.id }.toMutableList(),
            machines,
            farmsteads.sortedBy { it }.toMutableList(),
            currentTick,
            yearTick
        )
    }

    private fun drainMachines(
        machines: MutableList<Machine>,
        plantables: MutableList<Plantable>,
        farmsteads: List<Int>,
        currentTick: Int,
        yearTick: Int,
        listOfActions: List<ActionType>,
        mustStartonField: Boolean = false
    ) {
        val sortedMachines = machines.sortedWith(
            compareBy(
                {
                    if (it.actions.contains(ActionType.IRRIGATING) &&
                        it.plants.any { p -> p is FieldPlantType }
                    ) {
                        0
                    } else {
                        1
                    }
                },
                { it.duration },
                { it.id }
            )
        )

        for (machine in sortedMachines) {
            for (actionType in listOfActions) {
                handleMachineAction(
                    machine,
                    actionType,
                    plantables,
                    farmsteads,
                    currentTick,
                    yearTick,
                    mustStartonField
                )
            }
        }
    }

    private fun handleMachineAction(
        machine: Machine,
        actionType: ActionType,
        plantables: List<Plantable>,
        farmsteads: List<Int>,
        currentTick: Int,
        yearTick: Int,
        mustStartonField: Boolean = false
    ) {
        if (actionType !in machine.actions) return
        if (!machine.isAvailable()) return

        val requiringPlantables = requiringPlantablesFor(
            machine = machine,
            actionType = actionType,
            plantables = plantables,
            currentTick = currentTick,
            yearTick = yearTick
        )

        if (requiringPlantables.isEmpty()) return

        val requiringPlantablesOrdered = orderFieldsFirstThenId(requiringPlantables)
        val requiringIds = requiringPlantablesOrdered.map { it.id }.toMutableList()

        // pick one representative plantType (first non-null one)
        //  val plantType = requiringPlantablesOrdered.firstNotNullOfOrNull { it.plant?.plantType }
        //    ?: return

        // single call per machine per action
        machineController.runDrainMachine(
            machine,
            tilemap,
            requiringIds,
            actionType,
            farmsteads,
            currentTick,
            yearTick,
            mustStartonField
        )
    }

    private fun orderFieldsFirstThenId(input: Collection<Plantable>): List<Plantable> =
        input
            .asSequence()
            .distinctBy { it.id } // guard
            .sortedWith(
                compareBy(
                    {
                        when (it.type) {
                            TileType.FIELD -> 0
                            TileType.PLANTATION -> 1
                            else -> 2
                        }
                    },
                    { it.id }
                )
            )
            .toList()

    private fun requiringPlantablesFor(
        machine: Machine,
        actionType: ActionType,
        plantables: List<Plantable>,
        currentTick: Int,
        yearTick: Int
    ): List<Plantable> {
        // Same pipeline/order: require -> !operatedOnCurrentTick -> type in machine.plants -> sort by id
        return filterPlantablesThatRequire(
            actionType,
            plantables.toMutableList(),
            currentTick,
            yearTick
        )
            .asSequence()
            .filter { !it.operatedOnCurrentTick }
            .filter { it.plant?.plantType in machine.plants }
            .sortedBy { it.id }
            .toList()
    }

 /*   private fun eligiblePlantableIdsWithType(
        machine: Machine,
        ids: List<Int>
    ): List<Pair<Int, PlantType>> {
        return ids.mapNotNull { id ->
            val plantable = tilemap.getTileById(id) as? Plantable
            val plant = plantable?.plant
            val type = plant?.plantType

            if (plantable == null) return@mapNotNull null
            if (plantable.operatedOnCurrentTick) return@mapNotNull null
            if (type == null || type !in machine.plants) return@mapNotNull null

            id to type
        }
    }
*/
    /**
     * Resets the state of all plantables at the start of a new tick.
     *
     * @param plantables The list of plantables to reset.
     */
    private fun resetAllPlantables(plantables: MutableList<Plantable>) {
        for (p in plantables) {
            resetPerTickFlags(p)
            updateFallowState(p)
            updatePlantationMowingCooldown(p)
            clearPerTickPlantEffects(p)
        }
    }

    private fun resetPerTickFlags(p: Plantable) {
        p.operatedOnCurrentTick = false
        p.harvestedAmountInTick.clear()
    }

    private fun updateFallowState(p: Plantable) {
        p.fallowForTicks = p.fallowForTicks?.let { if (it > 0) it - 1 else it }
        val isField = p.type == TileType.FIELD
        val fallowDone = p.state == PlantableState.FALLOW &&
            p.fallowForTicks == 0
        if (isField && fallowDone) {
            p.state = PlantableState.EMPTY
            p.fallowForTicks = null
        }
    }

    private fun updatePlantationMowingCooldown(p: Plantable) {
        if (p.type != TileType.PLANTATION) return
        val pl = p.plant as? PlantationPlant ?: return
        if (pl.needToBeMowedAfter > 0) pl.needToBeMowedAfter -= 1
        if (pl.needToBeMowedAfter < 0) pl.needToBeMowedAfter = 0
    }

    private fun clearPerTickPlantEffects(p: Plantable) {
        val pl = p.plant ?: return
        pl.pollinatedEffects.clear()
        pl.animalEffects.clear()
    }

    /**
     * Resets the state of all machines at the start of a new tick.
     *
     * @param machines The list of machines to reset.
     * @param farm The farm to which the machines belong.
     */
    private fun resetAllMachines(machines: MutableList<Machine>, farm: Farm) {
        for (machine in machines) {
            if (machine.brokenTicksLeft == -1) {
                // Permanently broken
                continue
            }
            if (!machine.stuck) {
                machine.dayCounter = 0
                machine.used = false
                if (machine.brokenTicksLeft > 0) {
                    machine.brokenTicksLeft--
                }
            } else {
                farm.machines.remove(machine)
            }
        }
    }

    /**
     * Filters and orders active sowing plans based on the current tick and year tick.
     *
     * @param sowingPlans The list of sowing plans to filter and order.
     * @param currentTick The current tick in the game.
     * @return A list of active sowing plans that can be executed in the current tick, ordered by their ID.
     */
  /*  private fun filterAndOrderActivePlans(
        sowingPlans: MutableList<SowingPlan>,
        currentTick: Int,
    ): MutableList<SowingPlan> {
        val plansNotCompletedYet = sowingPlans.filter { !it.completed }
        return plansNotCompletedYet.filter { it.tick <= currentTick }.sortedBy { it.id }.toMutableList()
    }*/
    private fun filterAndOrderActivePlans(
        sowingPlans: MutableList<SowingPlan>,
        currentTick: Int,
    ): MutableList<SowingPlan> {
        // Filter out completed plans first
        val plansNotCompletedYet = sowingPlans.filter { !it.completed }
        // Only consider plans whose activation tick is less than or equal to the current simulation tick
        val eligiblePlans = plansNotCompletedYet.filter { it.tick <= currentTick }
        // Sort by activation tick, then by id
        return eligiblePlans
            .sortedWith(compareBy<SowingPlan> { it.tick }.thenBy { it.id })
            .toMutableList()
    }

    /**
     * Starts the sowing process for a list of active sowing plans.
     *
     * @param plantables The list of plantables (fields) to sow.
     * @param activeSowingPlans The list of active sowing plans to execute.
     * @param machines The list of available machines for sowing.
     * @param farmsteadIds The list of farmstead IDs associated with the farm.
     * @param currentTick The current tick in the game.
     * @param yearTick The current tick within the year (0-23).
     */

    private fun startSowing(
        plantables: MutableList<Plantable>,
        activeSowingPlans: MutableList<SowingPlan>,
        machines: MutableList<Machine>,
        farmsteadIds: MutableList<Int>,
        currentTick: Int,
        yearTick: Int,
        farm: Farm // <-- new
    ) {
        val plansFulfilled = mutableSetOf<SowingPlan>()

        for (sowingPlan in activeSowingPlans) {
            val fieldsOfThisPlan = plantables.filter { it.id in sowingPlan.fields }.toMutableList()

            var suitablePlantables: List<Plantable> =
                getSuitablePlantablesOrdered(fieldsOfThisPlan, sowingPlan.fieldPlantType, currentTick, yearTick)
            var suitableMachines: List<Machine> =
                getSuitableMachinesOrdered(ActionType.SOWING, machines, sowingPlan.fieldPlantType)

            while (suitablePlantables.isNotEmpty() && suitableMachines.isNotEmpty()) {
                // sorting machines according to duration then by id
                val machine = suitableMachines.sortedWith(compareBy({ it.duration }, { it.id })).toMutableList().first()
                val unreachablePlantable = suitablePlantables.first()
                machineController.runMachine(
                    machine,
                    tilemap,
                    suitablePlantables.map { it.id }.toMutableList(),
                    ActionType.SOWING,
                    sowingPlan.fieldPlantType,
                    farmsteadIds,
                    currentTick,
                    yearTick,
                    sowingPlan
                )
                // If we reached here, at least one SOWING happened for this plan
                // (your doSowing() marks plan.completed = true too) → count as fulfilled.
                if (sowingPlan.completed) {
                    plansFulfilled.add(sowingPlan)
                }
                // Re-evaluate what’s left for the same plan (same as your code, but with the correct currentTick)
                suitablePlantables = getSuitablePlantablesOrdered(
                    fieldsOfThisPlan,
                    sowingPlan.fieldPlantType,
                    currentTick,
                    yearTick
                ).filter { !it.operatedOnCurrentTick }.toMutableList()

                if (suitablePlantables.isNotEmpty() && suitablePlantables.first() == unreachablePlantable) {
                    suitablePlantables.removeAt(0)
                }
                suitableMachines = getSuitableMachinesOrdered(
                    ActionType.SOWING,
                    machines,
                    sowingPlan.fieldPlantType
                )
            }
        }

        if (plansFulfilled.isNotEmpty()) {
            // Replace the Farm object in FarmHandler.farms with a copy that has the filtered plans.
            val idx = farms.indexOfFirst { it.id == farm.id }
            if (idx >= 0) {
                val filteredPlans = farm.sowingPlans.filter { it !in plansFulfilled }
                // Requires Farm to be a data class with copy(sowingPlans = ...).
                farms[idx] = farm.copy(sowingPlans = filteredPlans)
            }
        }
    }

    /**
     * Starts a specific farming operation (e.g., harvesting, cutting) on a list of plantables using available machines.
     *
     * @param action The type of action to perform (e.g., HARVESTING, CUTTING).
     * @param plantables The list of plantables (fields or plantations) to operate on.
     * @param machines The list of available machines for the operation.
     * @param farmsteadIds The list of farmstead IDs associated with the farm.
     * @param currentTick The current tick in the game.
     * @param yearTick The current tick within the year (0-23).
     */
    private fun startOperation(
        action: ActionType,
        plantables: MutableList<Plantable>,
        machines: MutableList<Machine>,
        farmsteadIds: MutableList<Int>,
        currentTick: Int,
        yearTick: Int
    ) {
        val requiring = filterPlantablesThatRequire(
            action,
            plantables,
            currentTick,
            yearTick
        ).sortedBy { it.id }.toMutableList()

        for (plantable in requiring) {
            val plant = plantable.plant ?: continue
            val suitableMachines = getSuitableMachinesOrdered(action, machines, plant.plantType)
            // Precompute once: reachable set (no harvest) for each machine at its current position
            val reachCache = machines.associateBy({ it.id }) { machine ->
                computeReachableSetLikeCanReach(tilemap, machine.locatedTileId, withHarvest = false)
            }
            // Pick the first machine that can reach this plantable
            val selectedMachine = suitableMachines.firstOrNull { machine ->
                plantable.id in reachCache[machine.id].orEmpty()
            } ?: continue // if none found, skip to next plantable

            val compatibleIds = if (action == ActionType.CUTTING) {
                requiring
                    .filter { it.plant?.plantType in selectedMachine.plants }
                    .map { it.id }
                    .toMutableList()
            } else {
                requiring
                    .filter { it.plant?.plantType == plant.plantType }
                    .map { it.id }
                    .toMutableList()
            }

            if (helper(plantable) && compatibleIds.isNotEmpty()) {
                machineController.runMachine(
                    selectedMachine,
                    tilemap,
                    compatibleIds,
                    action,
                    plant.plantType,
                    farmsteadIds,
                    currentTick,
                    yearTick,
                    null
                )
            }
        }
    }
    private fun computeReachableSetLikeCanReach(
        tileMap: TileMap,
        startId: Int,
        withHarvest: Boolean
    ): Set<Int> {
        val startTile = tileMap.getTileById(startId) ?: return emptySet()
        val machineFarmId = startTile.ownerId ?: return setOf(startId)

        val visited = mutableSetOf<Int>()
        val q = ArrayDeque<Int>()
        visited.add(startId)
        q.add(startId)

        while (q.isNotEmpty()) {
            val curId = q.removeFirst()
            val cur = tileMap.getTileById(curId) ?: continue
            for (adj in tileMap.getAdjacentTiles(cur)) {
                if (adj.id !in visited && tileMap.isValidStep(adj, machineFarmId, withHarvest)) {
                    visited.add(adj.id)
                    q.add(adj.id)
                }
            }
        }
        return visited
    }

    private fun helper(plantable: Plantable?): Boolean {
        return plantable != null && !plantable.operatedOnCurrentTick
    }

    /*
     * Finds the best action that the remaining available machines can perform on fields.
     *
     * @param machines The list of machines to check.
     * @return The best action type that can be performed, or null if no suitable action is found.

    private fun findBestActionThatRemainingMachinesCanDoForFields(machines: MutableList<Machine>): ActionType? {
        val availableMachinesOrdered = machines.filter { it.isAvailable() }.sortedBy { it.id }
        for (machine in availableMachinesOrdered) {
            if (machine.actions.contains(ActionType.IRRIGATING)) {
                return ActionType.IRRIGATING
            } else if (machine.actions.contains(ActionType.WEEDING)) {
                return ActionType.WEEDING
            }
        }
        return null
    }
    */
    /*
     * Finds the best action that the remaining available machines can perform on plantations.
     *
     * @param machines The list of machines to check.
     * @return The best action type that can be performed, or null if no suitable action is found.

    private fun findBestActionThatRemainingMachinesCanDoForPlantations(machines: MutableList<Machine>): ActionType? {
        val availableMachinesOrdered = machines.filter { it.isAvailable() }.sortedBy { it.id }
        for (machine in availableMachinesOrdered) {
            if (machine.actions.contains(ActionType.IRRIGATING)) {
                return ActionType.IRRIGATING
            } else if (machine.actions.contains(ActionType.MOWING)) {
                return ActionType.MOWING
            }
        }
        return null
    }
    */
/**
     * Gets a list of suitable plantables that can be planted with a specific plant type, ordered by ascending ID.
     *
     * @param plantables The list of plantables to filter.
     * @param plantType The type of plant to be planted.
     * @param currentTick The current tick in the game.
     * @param yearTick The current tick within the year (0-23).
     * @return A list of suitable plantables that can be planted with the specified plant type, ordered by ascending ID.
     */
    private fun getSuitablePlantablesOrdered(
        plantables: MutableList<Plantable>,
        plantType: PlantType,
        currentTick: Int,
        yearTick: Int
    ): MutableList<Plantable> {
        return sortPlantablesByAscendingId(
            filterPlantablesThatAreOfPlantType(
                plantType,
                filterPlantablesThatRequire(
                    ActionType.SOWING,
                    plantables,
                    currentTick,
                    yearTick
                )
            )
        )
    }

/** Filters plantables that require a specific action (e.g., sowing) at the current tick.
     *
     * @param plantables The list of plantables to filter.
     * @param currentTick The current tick in the game.
     * @param yearTick The current tick within the year (0-23).
     * @return A list of plantables that require the specified action at the current tick.
     */
    private fun filterPlantablesThatRequire(
        actionType: ActionType,
        plantables: MutableList<Plantable>,
        currentTick: Int,
        yearTick: Int
    ): MutableList<Plantable> {
        val filteredOnes = mutableListOf<Plantable>()
        for (plantable in plantables) {
            if (actionType in plantable.getRequiredActions(currentTick, yearTick)) {
                filteredOnes.add(plantable)
            }
        }
        return filteredOnes
    }

/** Filters plantables that can accommodate a specific plant type.
     *
     * @param plantType The type of plant to be planted.
     * @param plantables The list of plantables to filter.
     * @return A list of plantables that can accommodate the specified plant type.
     */
    private fun filterPlantablesThatAreOfPlantType(
        plantType: PlantType,
        plantables: MutableList<Plantable>
    ): MutableList<Plantable> {
        return plantables.filter { it.possiblePlantTypes.contains(plantType) }.toMutableList()
    }

/** Sorts plantables by their ascending ID.
     *
     * @param plantables The list of plantables to sort.
     * @return A list of plantables sorted by their ascending ID.
     */
    private fun sortPlantablesByAscendingId(plantables: MutableList<Plantable>): MutableList<Plantable> {
        return plantables
            .distinctBy { it.id }
            .sortedBy { it.id }
            .toMutableList()
    }

/** Gets a list of suitable machines that can perform a specific action on
     * a given plant type, ordered by duration and ascending ID.
     *
     * @param action The type of action to be performed (e.g., SOWING, HARVESTING).
     * @param machines The list of machines to filter.
     * @param plantType The type of plant associated with the action.
     * @return A list of suitable machines that can perform the specified action on
     * the given plant type, ordered by duration and ascending ID.
     */
    private fun getSuitableMachinesOrdered(
        action: ActionType,
        machines: MutableList<Machine>,
        plantType: PlantType
    ): MutableList<Machine> {
        return sortMachinesByDurationAndAscendingId(
            filterForAvailableMachinesThatCanDo(
                action,
                filterMachinesThatCanWorkWith(
                    plantType,
                    machines
                )
            )
        )
    }

/** Filters machines that are available and can perform a specific action.
     *
     * @param action The type of action to be performed (e.g., SOWING, HARVESTING).
     * @param machines The list of machines to filter.
     * @return A list of machines that are available and can perform the specified action.
     */
    private fun filterForAvailableMachinesThatCanDo(
        action: ActionType,
        machines: MutableList<Machine>
    ): MutableList<Machine> {
        return machines.filter { it.isAvailable() && action in it.actions }.toMutableList()
    }

/** Filters machines that can work with a specific plant type.
     *
     * @param plantType The type of plant to be planted.
     * @param machines The list of machines to filter.
     * @return A list of machines that can work with the specified plant type.
     */
    private fun filterMachinesThatCanWorkWith(
        plantType: PlantType,
        machines: MutableList<Machine>
    ): MutableList<Machine> {
        return machines.filter { plantType in it.plants }.toMutableList()
    }

/** Sorts machines by their duration and ascending ID.
     *
     * @param machines The list of machines to sort.
     * @return A list of machines sorted by their duration and ascending ID.
     */
    private fun sortMachinesByDurationAndAscendingId(machines: MutableList<Machine>): MutableList<Machine> {
        return machines
            .distinctBy { it.id }
            .sortedWith(compareBy<Machine> { it.duration }.thenBy { it.id })
            .toMutableList()
    }
}
