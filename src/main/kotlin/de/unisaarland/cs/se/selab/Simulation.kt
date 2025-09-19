package de.unisaarland.cs.se.selab
import de.unisaarland.cs.se.selab.map.TileMap
import de.unisaarland.cs.se.selab.incidents.IncidentHandler
import de.unisaarland.cs.se.selab.farm.FarmHandler


class Simulation(
    simData: SimulationData,
    private val maxTicks: Int,
    private val yearTick: Int,
    ) {
    private var currentTick = 0
    private val tilemap: TileMap = simData.tileMap

    private val cloudHandler: CloudHandler = simData.cloudHandler

    private val environmentHandler: EnvironmentHandler = EnvironmentHandler(tilemap)

    private val farmHandler: FarmHandler = FarmHandler(tilemap, simData.farms)

    private val incidentHandler: IncidentHandler =
        IncidentHandler(tilemap, simData.incidents)

    private val harvestCalculator: HarvestCalculator =
        HarvestCalculator(tilemap)
    fun run() {
        Logger.logSimStart(yearTick)
        while (canTick()) {
            tick()
        }
        terminate()
    }

    private fun canTick() = currentTick < maxTicks

    private fun tick() {
        // 1. set sunlights and reduce moisture phase
        environmentHandler.setSunlightForTick(currentTick)
        environmentHandler.reduceSoilMoisture()
        // 2. Farm Phase
        farmHandler.startFarmPhase(currentTick, yearTick)

        // 3. Incident Phase
        incidentHandler.handleIncidents(currentTick)

        // 4. Harvest Calculation Phase
        harvestCalculator.calculateHarvestEstimates(currentTick, yearTick, farmHandler.farms)
        currentTick++
    }

    private fun terminate() {
        Logger.logSimEnd(currentTick)
        Logger.logStatisticsCalculated()
        harvestCalculator.calculateStatistics(farmHandler.farms)
        Logger.close()

    }
}