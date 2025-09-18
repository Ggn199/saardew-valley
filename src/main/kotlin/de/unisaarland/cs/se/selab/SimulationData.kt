package de.unisaarland.cs.se.selab
import de.unisaarland.cs.se.selab.farm.Farm
import de.unisaarland.cs.se.selab.map.TileMap
import de.unisaarland.cs.se.selab.incidents.Incident


/** A data class representing the simulation data */
data class SimulationData(
    var tileMap: TileMap,
    var clouds: List<Cloud>,
    var farms: List<Farm>,
    var incidents: List<Incident>
)