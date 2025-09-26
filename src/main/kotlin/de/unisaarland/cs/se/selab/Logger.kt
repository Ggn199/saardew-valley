package de.unisaarland.cs.se.selab

import de.unisaarland.cs.se.selab.plant.PlantType
import java.io.FileOutputStream
import java.io.PrintWriter

/**
 * Logger for the simulation.
 */

object Logger {

    var logLevel: LogLevel = LogLevel.DEBUG
        private set
    private var isStdout = true
    private var writer: PrintWriter = PrintWriter(System.out, true)

    /**
     * Log levels for the logger.
     */
    fun configure(level: LogLevel, out: String) {
        // close old writer if it was a file
        if (!isStdout) {
            runCatching {
                writer.flush()
                writer.close()
            }
        }
        logLevel = level
        isStdout = out == "stdout"
        val outStream = runCatching { FileOutputStream(out) }.getOrDefault(System.out)
        writer = if (isStdout) PrintWriter(System.out, true) else PrintWriter(outStream, true)
    }

    private fun log(level: LogLevel, msg: String) {
        val threshold = when (logLevel) {
            LogLevel.DEBUG -> 2
            LogLevel.INFO -> 1
            LogLevel.IMPORTANT -> 0
        }
        val priority = when (level) {
            LogLevel.DEBUG -> 2
            LogLevel.INFO -> 1
            LogLevel.IMPORTANT -> 0
        }
        if (priority <= threshold) {
            writer.println(msg)
        }
    }

    /**
     * Closes the writer if it is not stdout.
     */
    fun close() {
        if (!isStdout) {
            runCatching {
                writer.flush()
                writer.close()
            }
        }
    }

    /**
     * Logs that the given file has been successfully parsed and validated.
     *
     * @param filename The name of the file that was parsed and validated.
     */
    fun logParsedAndValidated(filename: String) {
        log(LogLevel.INFO, "[INFO] Initialization Info: $filename successfully parsed and validated.")
    }

    /**
     * Logs that the given file is invalid.
     *
     * @param filename The name of the file that is invalid.
     */

    fun logInvalidFile(filename: String) {
        log(LogLevel.IMPORTANT, "[IMPORTANT] Initialization Info: $filename is invalid.")
    }

    /**
     * Logs that the simulation has started at the given year tick.
     *
     * @param yearTick The year tick at which the simulation started.
     */

    fun logSimStart(yearTick: Int) {
        log(LogLevel.INFO, "[INFO] Simulation Info: Simulation started at tick $yearTick within the year.")
    }

    /**
     * Logs that the simulation has ended at the given tick.
     *
     * @param tick The tick at which the simulation ended.
     */

    fun logSimEnd(tick: Int) {
        log(LogLevel.IMPORTANT, "[IMPORTANT] Simulation Info: Simulation ended at tick $tick.")
    }

    /**
     * Logs that the given tick has started at the given year tick.
     *
     * @param tick The tick that has started.
     * @param yearTick The year tick at which the tick started.
     */

    fun logTickStartedInYearTick(tick: Int, yearTick: Int) {
        log(LogLevel.INFO, "[INFO] Simulation Info: Tick $tick started at tick $yearTick within the year.")
    }

    /**
     * Logs that the soil moisture is below threshold in the given amount of field and plantation tiles.
     *
     * @param amountField The amount of field tiles with soil moisture below threshold.
     * @param amountPlantation The amount of plantation tiles with soil moisture below threshold.
     */

    fun logInfoSoilMoisture(amountField: Int, amountPlantation: Int) {
        log(
            LogLevel.INFO,
            "[INFO] Soil Moisture: The soil moisture is below threshold" +
                " in $amountField FIELD and $amountPlantation PLANTATION tiles."
        )
    }

    /**
     * Logs that the given cloud has rained down the given amount of water on the given tile.
     *
     * @param cloudID The ID of the cloud that rained.
     * @param tileID The ID of the tile on which the cloud rained.
     * @param amount The amount of water that the cloud rained down.
     */

    fun logRain(cloudID: Int, tileID: Int, amount: Int) {
        log(LogLevel.IMPORTANT, "[IMPORTANT] Cloud Rain: Cloud $cloudID on tile $tileID rained down $amount L water.")
    }

    /**
     * Logs that the given cloud moved the given amount of fluid from the start tile to the end tile.
     *
     * @param cloudID The ID of the cloud that moved.
     * @param amountFluid The amount of fluid that the cloud moved.
     * @param startTileID The ID of the tile from which the cloud moved.
     * @param endTileID The ID of the tile to which the cloud moved.
     */

    fun logCloudMoved(cloudID: Int, amountFluid: Int, startTileID: Int, endTileID: Int) {
        log(
            LogLevel.INFO,
            "[INFO] Cloud Movement: Cloud $cloudID with $amountFluid" +
                " L water moved from tile $startTileID to tile $endTileID."
        )
    }

    /**
     * Logs the amount of sunlight on the given start tile.
     *
     * @param startTileID The ID of the start tile.
     * @param amountSunlight The amount of sunlight on the start tile.
     */

    fun logCloudMoveSunlight(startTileID: Int, amountSunlight: Int) {
        log(LogLevel.DEBUG, "[DEBUG] Cloud Movement: On tile $startTileID, the amount of sunlight is $amountSunlight.")
    }

    /**
     * Logs that the two clouds in the given pair united to form a new cloud
     * with the given ID, amount of water, duration, and tile ID.
     *
     * @param pair The pair of cloud IDs that united.
     * @param newCloudID The ID of the new cloud formed by the union.
     * @param newAmount The amount of water in the new cloud.
     * @param newDuration The duration of the new cloud.
     * @param tileID The ID of the tile on which the new cloud is located.
     */

    fun logCloudUnion(
        pair: Pair<Int, Int>,
        newCloudID: Int,
        newAmount: Int,
        newDuration: Int,
        tileID: Int
    ) {
        val (first, second) = if (pair.first <= pair.second) {
            pair
        } else {
            Pair(pair.second, pair.first)
        }

        log(
            LogLevel.IMPORTANT,
            "[IMPORTANT] Cloud Union: Clouds $first and $second united to cloud " +
                "$newCloudID with $newAmount L water and duration $newDuration on tile $tileID."
        )
    }

    /**
     * Logs that the given cloud got stuck on the given tile.
     *
     * @param cloudID The ID of the cloud that got stuck.
     * @param tileID The ID of the tile on which the cloud got stuck.
     */

    fun logCloudGotStuck(cloudID: Int, tileID: Int) {
        log(LogLevel.INFO, "[INFO] Cloud Dissipation: Cloud $cloudID got stuck on tile $tileID.")
    }

    /**
     * Logs that the given cloud dissipated on the given tile.
     *
     * @param cloudID The ID of the cloud that dissipated.
     * @param tileID The ID of the tile on which the cloud dissipated.
     */

    fun logCloudDestroyed(cloudID: Int, tileID: Int) {
        log(LogLevel.INFO, "[INFO] Cloud Dissipation: Cloud $cloudID dissipates on tile $tileID.")
    }

    /**
     * Logs the position of the given cloud on the given tile,
     * along with the amount of sunlight on that tile.
     *
     * @param cloudID The ID of the cloud.
     * @param tileID The ID of the tile on which the cloud is located.
     * @param amountSunlight The amount of sunlight on the tile.
     */

    fun logCloudPosition(cloudID: Int, tileID: Int, amountSunlight: Int) {
        log(
            LogLevel.DEBUG,
            "[DEBUG] Cloud Position: Cloud $cloudID is on tile $tileID," +
                " where the amount of sunlight is $amountSunlight."
        )
    }

    /**
     * Logs that the given farm has started its actions.
     *
     * @param farmID The ID of the farm that has started its actions.
     */

    fun logFarmStart(farmID: Int) {
        log(LogLevel.IMPORTANT, "[IMPORTANT] Farm: Farm $farmID starts its actions.")
    }

    /**
     * Logs the active sowing plans of the given farm that it intends to pursue in this tick.
     *
     * @param farmID The ID of the farm.
     * @param sowingPlanIDs The list of active sowing plan IDs that the farm intends to pursue.
     */

    fun logFarmSowingPlans(farmID: Int, sowingPlanIDs: List<Int>) {
        val sortedIds = sowingPlanIDs.sorted()
        log(
            LogLevel.DEBUG,
            "[DEBUG] Farm: Farm $farmID has the" +
                " following active sowing plans it intends to pursue in this tick: ${sortedIds.joinToString(",")}."
        )
    }

    /**
     * Logs that the given farm has hired the given machine for the given duration.
     * @param machineID The ID of the machine that was hired.
     * @param action The action that the machine is performing.
     * @param tileID The ID of the tile on which the machine is operating.
     * @param duration The duration for which the machine was hired.
     */

    fun logFarmAction(machineID: Int, action: ActionType, tileID: Int, duration: Int) {
        log(
            LogLevel.IMPORTANT,
            "[IMPORTANT] Farm Action: Machine " +
                "$machineID performs $action on tile $tileID for $duration days."
        )
    }

    /** Logs that the given farm has hired the given machine for the given duration.
     * @param machineID The ID of the machine that was hired.
     * @param type The type of plant that was sown.
     * @param sowingPlanID The ID of the sowing plan according to which the machine sowed.
     */

    fun logFarmSowing(machineID: Int, type: PlantType, sowingPlanID: Int) {
        log(
            LogLevel.IMPORTANT,
            "[IMPORTANT] Farm Sowing: Machine $machineID has " +
                "sowed $type according to sowing plan $sowingPlanID."
        )
    }

    /**
     * Logs that the given farm has hired the given machine for the given duration.
     * @param machineID The ID of the machine that was hired.
     * @param amount The amount of harvest that was collected.
     * @param plantType The type of plant that was harvested.
     */

    fun logFarmHarvest(machineID: Int, amount: Int, plantType: PlantType) {
        log(
            LogLevel.IMPORTANT,
            "[IMPORTANT] Farm Harvest: Machine $machineID has collected $amount g of $plantType harvest."
        )
    }

    /**
     * Logs that the given farm machine has finished its work and is returning to the shed at the given tile ID.
     *
     * @param machineID The ID of the farm machine that is returning.
     * @param tileID The ID of the tile where the shed is located.
     */

    fun logFarmMachineReturned(machineID: Int, tileID: Int) {
        log(
            LogLevel.IMPORTANT,
            "[IMPORTANT] Farm Machine: Machine $machineID is finished and returns to the shed at $tileID."
        )
    }

    /**
     * Logs that the given farm machine has finished its work but failed to return.
     *
     * @param machineID The ID of the farm machine that failed to return.
     */

    fun logFarmMachineDidNotReturn(machineID: Int) {
        log(LogLevel.IMPORTANT, "[IMPORTANT] Farm Machine: Machine $machineID is finished but failed to return.")
    }

    /**
     * Logs that the given farm machine has unloaded the given amount of harvest of the given type in the shed.
     *
     * @param machineID The ID of the farm machine that unloaded the harvest.
     * @param amount The amount of harvest that was unloaded.
     * @param type The type of plant that was harvested.
     */

    fun logMachineHarvested(machineID: Int, amount: Int, type: PlantType) {
        log(
            LogLevel.IMPORTANT,
            "[IMPORTANT] Farm Machine: Machine $machineID unloads $amount g of $type harvest in the shed."
        )
    }

    /**
     * Logs that the given farm has finished its actions.
     *
     * @param farmID The ID of the farm that has finished its actions.
     */

    fun logFarmFinished(farmID: Int) {
        log(LogLevel.IMPORTANT, "[IMPORTANT] Farm: Farm $farmID finished its actions.")
    }

    /**
     * Logs that an incident of the given type has happened with the given ID and affected the given tiles.
     *
     * @param incidentID The ID of the incident.
     * @param incidentType The type of the incident.
     * @param tileIDs The list of tile IDs that were affected by the incident.
     */

    fun logIncident(incidentID: Int, incidentType: String, tileIDs: List<Int>) {
        val sortedIds = tileIDs.sorted()
        log(
            LogLevel.IMPORTANT,
            "[IMPORTANT] Incident: Incident $incidentID of type" +
                " $incidentType happened and affected tiles ${sortedIds.joinToString(",")}."
        )
    }

    /**
     * Logs that the harvest estimate on the given tile is below the threshold.
     *
     * @param tileID The ID of the tile.
     */

    fun logActionNotPerformed(tileID: Int, actions: List<ActionType>) {
        log(
            LogLevel.DEBUG,
            "[DEBUG] Harvest Estimate: Required actions on tile $tileID were" +
                " not performed: ${actions.joinToString(",")}."
        )
    }

    /**
     * Logs that the harvest estimate on the given tile has changed to the given amount of the given plant type.
     *
     * @param tileID The ID of the tile.
     * @param amount The new harvest estimate amount.
     * @param plantType The type of plant for which the harvest estimate has changed.
     */

    fun logHarvestEstimateChanged(tileID: Int, amount: Int, plantType: PlantType) {
        log(
            LogLevel.INFO,
            "[INFO] Harvest Estimate: Harvest estimate on tile $tileID changed to $amount g of $plantType."
        )
    }

    /**
     * Logs that the simulation statistics have been calculated.
     */

    fun logStatisticsCalculated() {
        log(LogLevel.IMPORTANT, "[IMPORTANT] Simulation Info: Simulation statistics are calculated.")
    }

    /**
     * Logs the amount of harvest collected by the given farm.
     *
     * @param farmID The ID of the farm.
     * @param amount The amount of harvest collected by the farm.
     */

    fun logStatisticsForEachFarm(farmID: Int, amount: Int) {
        log(LogLevel.IMPORTANT, "[IMPORTANT] Simulation Statistics: Farm $farmID collected $amount g of harvest.")
    }

    /**
     * Logs the total amount of harvest collected for each plant type.
     *
     * @param plantType The type of plant.
     * @param amount The total amount of harvest collected for the plant type.
     */

    fun logStatisticsTotalHarvestedAmountForEachPlantType(plantType: PlantType, amount: Int) {
        log(LogLevel.IMPORTANT, "[IMPORTANT] Simulation Statistics: Total amount of $plantType harvested: $amount g.")
    }

    /**
     * Logs the total harvest estimate still in fields and plantations.
     *
     * @param amount The total harvest estimate still in fields and plantations.
     */

    fun logStatisticsTotalHarvestEstimateInMap(amount: Int) {
        log(
            LogLevel.IMPORTANT,
            "[IMPORTANT] Simulation Statistics: Total harvest estimate" +
                " still in fields and plantations: $amount g."
        )
    }
}
