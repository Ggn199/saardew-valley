package de.unisaarland.cs.se.selab
import de.unisaarland.cs.se.selab.farm.Farm
import de.unisaarland.cs.se.selab.map.TileMap
import de.unisaarland.cs.se.selab.incidents.Incident


/** A data class representing the simulation data */
data class SimulationData(
    var tileMap: TileMap,
    var farms: MutableList<Farm>,
    var scenarioData : MutableList<Incident>,
    var cloudHandler: CloudHandler
)