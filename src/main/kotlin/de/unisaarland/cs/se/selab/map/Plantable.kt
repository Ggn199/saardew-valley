package de.unisaarland.cs.se.selab.map
import de.unisaarland.cs.se.selab.farm.ActionType
import de.unisaarland.cs.se.selab.plant.PlantType
import de.unisaarland.cs.se.selab.plant.Plant

class Plantable(
    id: Int,
    type: TileType,
    coordinates: Coordinate,
    direction: Direction? = null,
    airflow: Boolean = false,
    ownerId: Int? = null,
    shed: Boolean = false,
    var state: PlantableState,
    var plant: Plant? = null,
    var possiblePlantTypes: List<PlantType>,
    var sunlight: Int? = null,
    val moistureCapacity: Int,
    var moisture: Int = moistureCapacity,
    var fallowForTicks: Int? = null,
    var operatedOnCurrentTick: Boolean = false,
    var harvestedAmountInTick: Int = 0,
    var harvestedAmountInSimulation: Int = 0
) : Tile(id, type, coordinates, direction, airflow, ownerId, shed) {

    fun getRequiredActions(currentTick: Int, yearTick: Int): List<ActionType> {
        // Implement logic here
        return emptyList()
    }
}