package de.unisaarland.cs.se.selab.farm

import de.unisaarland.cs.se.selab.map.TileMap
import de.unisaarland.cs.se.selab.ActionType
import de.unisaarland.cs.se.selab.map.Plantable
import de.unisaarland.cs.se.selab.plant.PlantType
import de.unisaarland.cs.se.selab.plant.FieldPlantType


class FarmHandler(
    var tilemap: TileMap,
    var farms: MutableList<Farm>,
) {
    var machineController = MachineController()

    fun startFarmPhase(currentTick: Int, yearTick: Int) {
        for (farm in farms) {
            startFarming(farm, currentTick, yearTick)
        }
    }
    private fun startFarming(farm: Farm, currentTick: Int, yearTick: Int) {
        var fields = farm.fields
        var plantations = farm.plantations
        val sowingPlans = farm.sowingPlans
        val machines = farm.machines

        resetAllPlantables(farm)
        resetAllMachines(machines)

        val activePlans = filterAndOrderActivePlans(sowingPlans.toMutableList(), currentTick)
        val machinesDoSowing = filterForAvailableMachinesThatCanDo(ActionType.SOWING, machines.toMutableList())
        if (!activePlans.isEmpty() && !machinesDoSowing.isEmpty()) {
            startSowing(fields, activePlans, yearTick)
        }

        // startOperation(ActionType.HARVESTING, plantations,)




    }
    private fun resetAllPlantables(farm: Farm) {
        TODO()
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
    private fun filterAndOrderActivePlans(sowingPlans:MutableList<SowingPlan>, currentTick: Int):MutableList<SowingPlan> {
        return sowingPlans.filter { it.tick == currentTick }.sortedBy { it.id }.toMutableList()
    }
    private fun startSowing(plantables:MutableList<Plantable>, sowingPlans:MutableList<SowingPlan>, yearTick: Int) {
        TODO()
    }
    private fun startOperation(action: ActionType, plantables:MutableList<Plantable>, currentTick: Int, yearTick: Int) {
        TODO()
    }
    private fun findBestActionThatRemainingMachinesCanDo(): ActionType? {
        TODO()
    }

    private fun getSuitablePlantablesOrdered(
        action: ActionType,
        plantables:MutableList<Plantable>,
        plantType: PlantType,
        currentTick: Int,
        yearTick: Int
    ):MutableList<Plantable> {
        return sortPlantablesByAscendingId(
            filterPlantablesThatAreOfPlantType(
                plantType,
                filterPlantablesThatRequire(
                    action,
                    plantables,
                    currentTick,
                    yearTick
                )
            )
        )
    }

    private fun filterPlantablesThatRequire(
        action: ActionType,
        plantables: MutableList<Plantable>,
        currentTick: Int, yearTick: Int): MutableList<Plantable> {
        return plantables.filter { p ->
            p.getRequiredActions(currentTick, yearTick).contains(action)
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
