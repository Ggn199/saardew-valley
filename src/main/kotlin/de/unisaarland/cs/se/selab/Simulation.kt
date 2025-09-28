package de.unisaarland.cs.se.selab
import de.unisaarland.cs.se.selab.farm.FarmHandler
import de.unisaarland.cs.se.selab.incidents.IncidentHandler
import de.unisaarland.cs.se.selab.map.TileMap

/**
 * Represents a simulation of a farming game.
 *
 * @param simData the simulation data containing tile map, farms, incidents, and cloud handler
 * @param maxTicks the maximum number of ticks for the simulation
 * @param yearTick the current year tick
 */
class Simulation(
    simData: SimulationData,
    private val maxTicks: Int,
    startingYearTick: Int
) {
    private var currentTick = 0
    private var yearTick = startingYearTick
    private val tilemap: TileMap = simData.tileMap

    private val cloudHandler: CloudHandler = simData.cloudHandler

    private val environmentHandler: EnvironmentHandler = EnvironmentHandler(tilemap)

    private val farmHandler: FarmHandler = FarmHandler(tilemap, simData.farms)

    private val incidentHandler: IncidentHandler =
        IncidentHandler(tilemap, simData.incidents)

    private val harvestCalculator: HarvestCalculator =
        HarvestCalculator(tilemap)

    /** Updates the initial harvest estimates for all farms.
     * This should be called before the simulation starts to set up initial values.
     */
    fun updateInitialHarvestEstimates() {
        harvestCalculator.updateInitialHarvestEstimates(yearTick, farmHandler.farms)
    }

    /** Runs the simulation until the maximum number of ticks is reached.
     * Logs the start and end of the simulation, as well as statistics at the end.
     */
    fun run() {
        if (canTick()) {
            Logger.logSimStart(yearTick)
        }
        while (canTick()) {
            tick()
        }
        terminate()
    }

    /** Checks if the simulation can proceed to the next tick.
     * @return true if the current tick is less than the maximum ticks, false otherwise.
     */
    private fun canTick() = currentTick < maxTicks

    /** Advances the simulation by one tick.
     * This includes setting sunlight, reducing soil moisture, handling farm actions,
     * processing incidents, and updating harvest estimates.
     * Logs the start of each tick.
     */
    private fun tick() {
        Logger.logTickStartedInYearTick(currentTick, yearTick)
        // 1. set sunlights and reduce moisture phase
        environmentHandler.setSunlightForTick(yearTick)
        environmentHandler.reduceSoilMoisture()

        // 1.5 Cloud Phase
        cloudHandler.moveClouds()

        // 2. Farm Phase
        farmHandler.startFarmPhase(currentTick, yearTick)

        // 3. Incident Phase
        incidentHandler.handleIncidents(currentTick)

        // 4. Harvest Calculation Phase
        harvestCalculator.updateHarvestEstimates(currentTick, yearTick, farmHandler.farms)
        currentTick++
        if (yearTick == Constants.MAX_YEAR_TICKS) {
            yearTick = 1
        } else {
            yearTick++
        }
    }

    /** Terminates the simulation.
     * This includes logging the end of the simulation, calculating and logging statistics,
     * and closing the logger.
     */
    private fun terminate() {
        if (maxTicks != 0) {
            Logger.logSimEnd(currentTick)
        }
        Logger.logStatisticsCalculated()
        harvestCalculator.calculateStatistics(farmHandler.farms)
        Logger.close()
    }
}
