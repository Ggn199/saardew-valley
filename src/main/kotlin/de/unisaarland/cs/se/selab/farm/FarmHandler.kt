package de.unisaarland.cs.se.selab.farm

import de.unisaarland.cs.se.selab.map.TileMap
import de.unisaarland.cs.se.selab.ActionType


class FarmHandler(
    var tilemap: TileMap,
    var farms: MutableList<Farm>,
    var machineController: MachineController
) {
    fun startFarmPhase(currentTick: Int, yearTick: Int) {
        for (farm in farms) {
            startFarming(farm, currentTick, yearTick)
        }
    }
    private fun startFarming(farm: Farm, currentTick: Int, yearTick: Int) {
        TODO()
    }
    private fun resetAllPlantables(farm: Farm) {
        TODO()
    }
    private fun resetAllMachines(machines: List<Machine>) {
        TODO()
    }
    private fun filterAndOrderActivePlans(sowingPlans: List<SowingPlan>, currentTick: Int): List<SowingPlan> {
        return sowingPlans.filter { it.tick == currentTick }.sortedBy { it.id }
    }
    private fun startSowing(plantables: List<Plantable>, sowingPlans: List<SowingPlan>, yearTick: Int) {
        TODO()
    }
    private fun startOperation(action: ActionType, plantables: List<Plantable>, currentTick: Int, yearTick: Int) {
        TODO()
    }
    private fun findBestActionThatRemainingMachinesCanDo(): ActionType? {
        TODO()
    }
    private fun getSuitablePlantablesOrdered(
        action: ActionType,
        plantables: List<Plantable>,
        plantType: PlantType,
        currentTick: Int,
        yearTick: Int
    ): List<Plantable> {
        TODO()
    }
    private fun filterPlantablesThatRequire(
        action: ActionType, plantables: List<Plantable>,
        currentTick: Int, yearTick: Int): List<Plantable> {
        return plantables.filter { it.requires(action, currentTick, yearTick) }
    }
    private fun filterPlantablesThatAreOfPlantType(plantType: PlantType, plantables: List<Plantable>): List<Plantable> {
        return plantables.filter { it.fieldPlantType.plantType == plantType }
    }
    private fun sortPlantablesByAscendingId(plantables: List<Plantable>): List<Plantable> {
        return plantables.sortedBy { it.id }
    }
    private fun getSuitableMachinesOrdered(action: ActionType): MutableList<Machine> {
        TODO()
    }
    private fun filterForAvailableMachinesThatCanDo(action: ActionType, machines: List<Machine>): List<Machine> {
        return machines.filter { it.isAvailable() && action in it.actions }
    }
    private fun filterMachinesThatCanWorkWith(plantType: PlantType, machines: List<Machine>): List<Machine> {
        return machines.filter { plantType in it.plants }
    }
    private fun sortMachinesByDurationAndAscendingId(machines: List<Machine>): List<Machine> {
        return machines.sortedWith(compareBy({ it.duration }, { it.id }))
    }
}
