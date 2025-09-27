package de.unisaarland.cs.se.selab.incidents

import de.unisaarland.cs.se.selab.Cloud
import de.unisaarland.cs.se.selab.CloudHandler
import de.unisaarland.cs.se.selab.Logger
import de.unisaarland.cs.se.selab.map.TileMap
import de.unisaarland.cs.se.selab.map.TileType

/** An incident representing the cloud creation */
class CloudCreationIncident(
    override val id: Int,
    override val tick: Int,
    val cloudHandler: CloudHandler,
    val tileIdsInRadius: List<Int>,
    val amount: Int,
    val duration: Int
) : Incident {

    /** Data class to log cloud unions */
    private
    data class UnionLog(
        val fromId: Int, // existing cloud on the tile
        val movingId: Int, // the would-be ID for the created cloud this tick
        val newId: Int, // the merged cloud's new ID
        val amount: Int,
        val duration: Int,
        val tileId: Int
    )

    /** Execute the incident on the given TileMap */
    override fun execute(map: TileMap) {
        val sortedTiles = tileIdsInRadius.sorted()
        val affected = mutableListOf<Int>()
        val unionsToLog = mutableListOf<UnionLog>()

        for (tileId in sortedTiles) {
            val tile = map.getTileById(tileId) ?: continue
            if (tile.type == TileType.VILLAGE) continue // cannot create on village tiles

            val existing = cloudHandler.getCloudOnTile(tileId)
            if (existing != null) {
                handleCloudMerging(existing, tileId, affected, unionsToLog)
            } else {
                handleCloudCreation(tileId, affected)
            }
        }

        cloudHandler.syncMaxCloudId()
        logResults(affected, unionsToLog)
    }

    private fun handleCloudMerging(
        existing: Cloud,
        tileId: Int,
        affected: MutableList<Int>,
        unionsToLog: MutableList<UnionLog>
    ) {
        // Merge immediately upon creation → new cloud with new id
        val mergedAmount = existing.amount + amount
        val mergedDuration = mergeDuration(existing.duration, duration)

        val movingIdCloud = Cloud.maxCloudId + 1
        val newId = Cloud.maxCloudId + 2

        // Replace the existing cloud instance (id is val, so we create a new one)
        cloudHandler.removeCloud(existing)
        val mergedCloud = Cloud(
            id = newId,
            location = tileId,
            amount = mergedAmount,
            duration = mergedDuration
        )
        cloudHandler.addCloud(mergedCloud)
        Cloud.maxCloudId = newId
        affected.add(tileId)
        unionsToLog += UnionLog(
            fromId = existing.id,
            movingId = movingIdCloud,
            newId = newId,
            amount = mergedAmount,
            duration = mergedDuration,
            tileId = tileId
        )
    }

    private fun handleCloudCreation(tileId: Int, affected: MutableList<Int>) {
        // Create a brand-new cloud with next ID
        val newId = calculateNewCloudId()

        val newCloud = Cloud(
            id = newId,
            location = tileId,
            amount = amount,
            duration = duration
        )
        cloudHandler.addCloud(newCloud)
        Cloud.maxCloudId = newId
        affected.add(tileId)
    }

    private fun calculateNewCloudId(): Int {
        return if (cloudHandler.cloudNumber() != 0) {
            Cloud.maxCloudId + 1
        } else {
            // First cloud in the game, reset to ID 0
            Cloud.maxCloudId = 0
            0
        }
    }

    private fun logResults(affected: List<Int>, unionsToLog: List<UnionLog>) {
        if (affected.isNotEmpty()) {
            Logger.logIncident(id, "CLOUD_CREATION", affected)

            for (u in unionsToLog) {
                Logger.logCloudUnion(
                    pair = Pair(u.fromId, u.movingId),
                    newCloudID = u.newId,
                    newAmount = u.amount,
                    newDuration = u.duration,
                    tileID = u.tileId
                )
            }
        }
    }

    private fun mergeDuration(existing: Int, incoming: Int): Int {
        return if (existing == -1) {
            incoming
        } else if (incoming == -1) {
            existing
        } else {
            minOf(existing, incoming)
        }
    }
}
