package de.unisaarland.cs.se.selab
import de.unisaarland.cs.se.selab.map.TileMap
import de.unisaarland.cs.se.selab.incidents.IncidentHandler
import de.unisaarland.cs.se.selab.farm.FarmHandler


class Simulation(
    simData: SimulationData,
    maxTicks: Int,
    yearTick: Int,
    ) {
    private var currentTick = 0
    private val maxTicks: Int = maxTicks
    private val yearTick: Int = yearTick
    private val tilemap: TileMap = simData.tileMap

    private val cloudHandler: CloudHandler = simData.cloudHandler

    private val environmentHandler: EnvironmentHandler = EnvironmentHandler(tilemap)

    private val farmHandler: FarmHandler = FarmHandler(simData.farms, tilemap, environmentHandler)

    private val incidentHandler: IncidentHandler =
        IncidentHandler(simData.incidents, cloudHandler, tilemap, farmHandler)

    private val harvestCalculator: HarvestCalculator =
        HarvestCalculator(tilemap, simData.farms, environmentHandler)

}