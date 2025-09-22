package de.unisaarland.cs.se.selab.farm

import de.unisaarland.cs.se.selab.map.TileMap
import de.unisaarland.cs.se.selab.map.Tile
import de.unisaarland.cs.se.selab.map.Plantable
import de.unisaarland.cs.se.selab.plant.PlantType
import de.unisaarland.cs.se.selab.ActionType
import de.unisaarland.cs.se.selab.Constants
import de.unisaarland.cs.se.selab.Logger
import de.unisaarland.cs.se.selab.map.PlantableState
import de.unisaarland.cs.se.selab.map.TileType
import de.unisaarland.cs.se.selab.plant.FieldPlant
import de.unisaarland.cs.se.selab.plant.FieldPlantType
import de.unisaarland.cs.se.selab.plant.PlantationPlant

class MachineController {

    fun runMachine(
        machine: Machine, tileMap: TileMap, plantables: MutableList<Plantable>,
        actiontype: ActionType, plantType: PlantType, farmsteadIds: List<Int>, currentTick: Int, yearTick: Int, sowingPlanId: Int?
    ) {
        if (tileMap.canReach(machine.locatedTileId, plantables.first().id, machine.isCarryingHarvest)) {
            val plantablesVisited = mutableListOf<Int>()
            moveMachineTo(machine, tileMap.getTileById(plantables.first().id))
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
                }
            }
            returnToFarmstead(machine, farmsteadIds,plantablesVisited, tileMap, plantType)
        } else {
            return
        }
    }

    fun moveMachineTo(machine: Machine, tile: Tile?) {
        machine.locatedTileId = tile?.id ?: machine.locatedTileId
    }


    fun doAction(
        machine: Machine,
        action: ActionType,
        plantType: PlantType,
        plantable: Plantable,
        currentTick: Int,
        yearTick: Int,
        sowingPlanId : Int?
    ) {
        Logger.logFarmAction(machine.id, action, plantable.id, machine.duration)
        when (action) {
            ActionType.SOWING -> {
                val plant = FieldPlant(plantType as FieldPlantType, 0, yearTick)
                plantable.plant = plant
                plantable.state = PlantableState.GROWING
                plant.harvestEstimate = plantType.initialHarvestEstimate
                Logger.logFarmSowing(machine.id, plantType, sowingPlanId)
            }
            ActionType.HARVESTING -> {
                val amount = plantable.plant?.harvestEstimate ?: 0.0
                val planttype = plantable.plant?.plantType
                plantable.plant?.harvestEstimate = 0.0
                plantable.addHarvest(plantable.harvestedAmountInTick, plantType, amount)
                plantable.addHarvest(plantable.harvestedAmountInSimulation, plantType, amount)
                if (plantable.type == TileType.FIELD) {
                    plantable.plant = null
                }
                plantable.fallowForTicks = Constants.FALLOW_DURATION
                plantable.harvestedAtYearTick = yearTick
                machine.isCarryingHarvest = true
                when (plantable.type) {
                    TileType.FIELD -> plantable.state = PlantableState.FALLOW
                    //TileType.PLANTATION -> plantable.state = PlantableState.EMPTY
                    // I did not add this for now because plantations will grow continuously
                    else -> {}
                }
                Logger.logFarmHarvest(machine.id, amount.toInt(), planttype)
            }
            ActionType.CUTTING -> {
                val plant = plantable.plant as PlantationPlant
                plant.alreadyCut = true
                plant.cutAtTick = currentTick
            }
            ActionType.IRRIGATING -> {
                plantable.moisture = plantable.moistureCapacity
            }
            ActionType.WEEDING -> {
                val plant = plantable.plant as FieldPlant
                plant.lastWeededAt = currentTick
            }
            ActionType.MOWING -> {
                val plant = plantable.plant as PlantationPlant
                plant.needToBeMowedAfter = 1
            }
        }
        machine.dayCounter += machine.duration
        machine.used = true
    }

    fun isBroken(machine: Machine): Boolean {
        return machine.brokenTicksLeft > 0
    }

    fun canContinue(machine: Machine): Boolean {
        return !(isBroken(machine) || (Constants.DAYS_IN_TICK - machine.dayCounter) < machine.duration)
    }

    fun returnToFarmstead(
        machine: Machine,
        farmsteadIds: List<Int>,
        plantablesVisited: MutableList<Int>,
        tileMap: TileMap,
        plantType: PlantType
    ){
        val targetId: Int? =
            if (tileMap.canReach(machine.locatedTileId, machine.homeFarmsteadTileId, machine.isCarryingHarvest)) {
                if (tileMap.getTileById(machine.homeFarmsteadTileId)?.shed ?: false){machine.homeFarmsteadTileId} else null
            } else {
                farmsteadIds.sorted().firstOrNull {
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

            Logger.logMachineHarvested(machine.id, sumOfHarvest.toInt(), plantType)
        }else {
            machine.stuck = true
            Logger.logFarmMachineDidNotReturn(machine.id)
        }
    }
}