package de.unisaarland.cs.se.selab.incidents
import de.unisaarland.cs.se.selab.CloudHandler
import de.unisaarland.cs.se.selab.map.TileMap
import de.unisaarland.cs.se.selab.Logger
import de.unisaarland.cs.se.selab.Cloud
import de.unisaarland.cs.se.selab.map.TileType

/** An incident representing the cloud creation */
class CloudCreationIncident(
    override val id: Int,
    override val tick: Int,
    val cloudHandler: CloudHandler,
    val tileIdsInRadius: List<Int>,
    val amount: Int,
    val duration: Int
) : Incident() {
    /** Execute the incident on the given TileMap */
    override fun execute(map: TileMap) {
        val sortedTiles = tileIdsInRadius.sorted()
        val affected = mutableListOf<Int>()

        // Collecting data for logging merged clouds (if any)
        data class UnionLog(
            val fromId: Int,           // existing cloud on the tile
            val movingId: Int,         // the would-be ID for the created cloud this tick
            val newId: Int,            // the merged cloud's new ID
            val amount: Int,
            val duration: Int,
            val tileId: Int
        )

        val unionsToLog = mutableListOf<UnionLog>()

        for (tileId in sortedTiles) {
            val tile = map.getTileById(tileId) ?: continue
            if (tile.type == TileType.VILLAGE) continue // cannot create on village tiles

            val existing = cloudHandler.getCloudOnTile(tileId)
            if (existing != null) {
                // Merge immediately upon creation → new cloud with new id
                val mergedAmount = existing.amount + amount
                val mergedDuration = mergeDuration(existing.duration, duration)

                val movingIdCloud = Cloud.maxCloudId + 1 //
                val newId = Cloud.maxCloudId + 1

                // Replace the existing cloud instance (id is val, so we create a new one)
                cloudHandler.removeCloud(existing)
                val mergedCloud = Cloud(
                    id = newId,
                    location = tileId,
                    amount = mergedAmount,
                    duration = mergedDuration
                )
                cloudHandler.addCloud(mergedCloud)

                // Advance the global max id after creating the merged cloud
                Cloud.maxCloudId = newId
                affected.add(tileId)

                // Defer union logging until after the incident summary
                unionsToLog += UnionLog(
                    fromId = existing.id,
                    movingId = movingIdCloud,
                    newId = newId,
                    amount = mergedAmount,
                    duration = mergedDuration,
                    tileId = tileId
                )
            } else {
                // Create a brand-new cloud with next ID
                val newId = Cloud.maxCloudId + 1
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
        }

        // Ensure the static maxCloudId matches the highest existing cloud id
        cloudHandler.syncMaxCloudId()

        if (affected.isNotEmpty()) {
            // 1) Log the incident summary FIRST
            Logger.logIncident(id, "CLOUD_CREATION", affected)

            // 2) Then log each union using the existing Logger API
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
        return if (existing == -1 || incoming == -1) -1 else maxOf(existing, incoming)
    }
}
