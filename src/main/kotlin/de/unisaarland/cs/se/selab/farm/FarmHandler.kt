package de.unisaarland.cs.se.selab.farm

import de.unisaarland.cs.se.selab.map.TileMap
import de.unisaarland.cs.se.selab.ActionType
import de.unisaarland.cs.se.selab.Logger
import de.unisaarland.cs.se.selab.map.Plantable
import de.unisaarland.cs.se.selab.plant.PlantType
import de.unisaarland.cs.se.selab.map.PlantableState
import de.unisaarland.cs.se.selab.map.TileType
import de.unisaarland.cs.se.selab.plant.PlantationPlant


class FarmHandler(
    var tilemap: TileMap,
    var farms: MutableList<Farm>,
) {
    var machineController = MachineController()

    fun startFarmPhase(currentTick: Int, yearTick: Int) {
        for (farm in farms) {
            Logger.logFarmStart(farm.id)
            startFarming(farm, currentTick, yearTick)
            Logger.logFarmFinished(farm.id)
        }
    }
    private fun startFarming(farm: Farm, currentTick: Int, yearTick: Int) {
        val fieldIds = farm.fields
        val plantationIds = farm.plantations
        val sowingPlans = farm.sowingPlans
        val machines = farm.machines.toMutableList()

        val fields = mutableListOf<Plantable>()
        for (fieldId in fieldIds) {
            val field = tilemap.getTileById(fieldId)
            if (field != null) {
                fields.add(field as Plantable)
            }
        }

        val plantations = mutableListOf<Plantable>()
        for (plantationId in plantationIds) {
            val plantation = tilemap.getTileById(plantationId)
            if (plantation != null) {
                plantations.add(plantation as Plantable)
            }
        }

        resetHarvestEstimateOfPlantations(plantations, yearTick, currentTick)
        resetAllPlantables((plantations + fields).toMutableList())
        resetAllMachines(machines)
        val activeplanstolog = sowingPlans.filter { it.tick <= currentTick }.sortedBy { it.id }
        Logger.logFarmSowingPlans(farm.id,activeplanstolog.map { it.id }) // I think expected log is here, if not change it to the line after second filtering
        val activePlans = filterAndOrderActivePlans(activeplanstolog.toMutableList(), currentTick, yearTick)
        val machinesDoSowing = filterForAvailableMachinesThatCanDo(ActionType.SOWING, machines.toMutableList()).toMutableList()
        if (!activePlans.isEmpty() && !machinesDoSowing.isEmpty()) {
            startSowing(fields, activePlans, machinesDoSowing ,farm.farmsteads.toMutableList() ,currentTick, yearTick)
        }

        startOperation(ActionType.HARVESTING, plantations, machines.toMutableList(),
            farm.farmsteads.toMutableList(), currentTick, yearTick)

        startOperation(ActionType.HARVESTING, fields, machines.toMutableList(),
            farm.farmsteads.toMutableList(), currentTick, yearTick)

        startOperation(ActionType.CUTTING, plantations, machines.toMutableList(),
            farm.farmsteads.toMutableList(), currentTick, yearTick)
        if (machines.isNotEmpty()) {
            while (machines.any { it.isAvailable() }) {
                val actionForFields = findBestActionThatRemainingMachinesCanDoForFields(machines.toMutableList())
                if (actionForFields != null) {
                    startOperation(actionForFields, fields, machines.toMutableList(),
                        farm.farmsteads.toMutableList(), currentTick, yearTick)
                }else{break}
            }
        }

        if (machines.isNotEmpty()) {
            while (machines.any { it.isAvailable() }) {
                val actionForPlantations = findBestActionThatRemainingMachinesCanDoForPlantations(machines.toMutableList())
                if (actionForPlantations != null) {
                    startOperation(actionForPlantations, plantations, machines.toMutableList(),
                        farm.farmsteads.toMutableList(), currentTick, yearTick)
                }else{break}
            }
        }


    }

    private fun resetHarvestEstimateOfPlantations(plantations : MutableList<Plantable>, yearTick: Int, currentTick: Int) {
        if (currentTick==0 || yearTick==21) {
            for (plantation in plantations) {
                val plant = plantation.plant as PlantationPlant
                plant.harvestEstimate = plant.plantType.initialHarvestEstimate
            }
        }
    }

    private fun resetAllPlantables(plantables: MutableList<Plantable>) {
        for (plantable in plantables) {
            plantable.operatedOnCurrentTick = false
            plantable.harvestedAmountInTick = mutableMapOf()
            plantable.fallowForTicks?.let {
                if (it > 0) {
                    plantable.fallowForTicks = it - 1
                }
            }
            if (plantable.type == TileType.FIELD && plantable.state == PlantableState.FALLOW && plantable.fallowForTicks == 0) {
                plantable.state = PlantableState.EMPTY
                plantable.fallowForTicks = null
            }

            if (plantable.type == TileType.PLANTATION) {
                val plant = plantable.plant as PlantationPlant?
                plant?.needToBeMowedAfter = -1
            }
        }
    }


    private fun resetAllMachines(machines:MutableList<Machine>) {
        for (machine in machines) {
            machine.dayCounter = 0
            machine.used = false
            if (machine.brokenTicksLeft > 0) {
                machine.brokenTicksLeft--
            }
        }
    }


    private fun filterAndOrderActivePlans(sowingPlans:MutableList<SowingPlan>, currentTick: Int, yearTick: Int):MutableList<SowingPlan> {
        val spThatIsDoableInYearTick = mutableListOf<SowingPlan>()
        for (sp in sowingPlans) {
            if (yearTick in sp.fieldPlantType.sowingWindow) {
                spThatIsDoableInYearTick.add(sp)
            }
        }
        return spThatIsDoableInYearTick.filter { it.tick == currentTick }.sortedBy { it.id }.toMutableList()
    }


    private fun startSowing(plantables:MutableList<Plantable>,
                            activeSowingPlans:MutableList<SowingPlan>,
                            machines : MutableList<Machine>, farmsteadIds : MutableList<Int>,currentTick: Int, yearTick: Int) {
        for (sowingPlan in activeSowingPlans)
        {
            val suitablePlantables = getSuitablePlantablesOrdered(
                plantables,
                sowingPlan.fieldPlantType,
                sowingPlan.tick,
                yearTick
            )
            val suitableMachines = getSuitableMachinesOrdered(
                ActionType.SOWING,
                machines,
                sowingPlan.fieldPlantType
            )
            if (suitablePlantables.isEmpty() || suitableMachines.isEmpty()) {
                continue
            }
            //val plantable = suitablePlantables.first()
            val machine = suitableMachines.first()
            machineController.runMachine(machine, tilemap, suitablePlantables, ActionType.SOWING, sowingPlan.fieldPlantType, farmsteadIds, currentTick, yearTick,sowingPlan.id)
        }
    }
    private fun startOperation(action: ActionType, plantables:MutableList<Plantable>,machines : MutableList<Machine>, farmsteadIds : MutableList<Int>, currentTick: Int,yearTick: Int) {
        for (plantable in plantables) {
            if (plantable.operatedOnCurrentTick) {
                continue
            }
            val suitableMachines = getSuitableMachinesOrdered(action, machines, plantable.plant!!.plantType)
            if (suitableMachines.isEmpty()) {
                continue
            }
            val machine = suitableMachines.first()
            machineController.runMachine(
                machine,
                tilemap,
                mutableListOf(plantable),
                action,
                plantable.plant!!.plantType,
                farmsteadIds,
                currentTick,
                yearTick,null)

        }
    }
    private fun findBestActionThatRemainingMachinesCanDoForFields(machines : MutableList<Machine>): ActionType? {
        val availableMachinesOrdered = machines.filter { it.isAvailable() }.sortedBy { it.id }
        for (machine in availableMachinesOrdered) {
            if (machine.actions.contains(ActionType.IRRIGATING)) {
                return ActionType.IRRIGATING
            }else if (machine.actions.contains(ActionType.WEEDING)) {
                return ActionType.WEEDING
            }
        }
        return null
    }

    private fun findBestActionThatRemainingMachinesCanDoForPlantations(machines : MutableList<Machine>): ActionType? {
        val availableMachinesOrdered =  machines.filter { it.isAvailable() }.sortedBy { it.id }
        for (machine in availableMachinesOrdered) {
            if (machine.actions.contains(ActionType.IRRIGATING)) {
                return ActionType.IRRIGATING
            }else if (machine.actions.contains(ActionType.MOWING)) {
                return ActionType.MOWING
            }
        }
        return null
    }

    private fun getSuitablePlantablesOrdered(
        plantables:MutableList<Plantable>,
        plantType: PlantType,
        currentTick: Int,
        yearTick: Int
    ):MutableList<Plantable> {
        return sortPlantablesByAscendingId(
            filterPlantablesThatAreOfPlantType(
                plantType,
                filterPlantablesThatRequire(
                    plantables,
                    currentTick,
                    yearTick
                )
            )
        )
    }

    private fun filterPlantablesThatRequire(
        plantables: MutableList<Plantable>,
        currentTick: Int, yearTick: Int): MutableList<Plantable> {
        return plantables.filter { p ->
            p.getRequiredActions(currentTick, yearTick).contains(ActionType.SOWING)
        }.toMutableList()
    }

    private fun filterPlantablesThatAreOfPlantType(plantType: PlantType, plantables:MutableList<Plantable>):MutableList<Plantable> {
        return plantables.filter { it.possiblePlantTypes.contains(plantType) }.toMutableList()
    }

    private fun sortPlantablesByAscendingId(plantables:MutableList<Plantable>):MutableList<Plantable> {
        return plantables.sortedBy { it.id }.toMutableList()
    }

    private fun getSuitableMachinesOrdered(action: ActionType, machines : MutableList<Machine>, plantType: PlantType): MutableList<Machine> {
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

    private fun filterForAvailableMachinesThatCanDo(action: ActionType, machines:MutableList<Machine>):MutableList<Machine> {
        return machines.filter { it.isAvailable() && action in it.actions }.toMutableList()
    }
    private fun filterMachinesThatCanWorkWith(plantType: PlantType, machines:MutableList<Machine>):MutableList<Machine> {
        return machines.filter { plantType in it.plants }.toMutableList()
    }
    private fun sortMachinesByDurationAndAscendingId(machines:MutableList<Machine>):MutableList<Machine> {
        return machines.sortedWith(compareBy({ it.duration }, { it.id })).toMutableList()
    }
}
