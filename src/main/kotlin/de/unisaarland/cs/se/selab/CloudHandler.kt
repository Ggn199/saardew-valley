package de.unisaarland.cs.se.selab


import de.unisaarland.cs.se.selab.map.TileMap
import de.unisaarland.cs.se.selab.map.TileType
import de.unisaarland.cs.se.selab.map.Plantable

/**
 * Handles all cloud related operations
 * @param tilemap the tilemap of the game
 * @param clouds the list of clouds in the game
 */
class CloudHandler(
    private val tilemap: TileMap,
    private val clouds: MutableList<Cloud>
) {

    /** Constants used in cloud operations */
    companion object {
        private const val MINIMUM_WATER_FOR_RAIN = 5000
        private const val SUNLIGHT_REDUCTION_ON_MOVE = 3
        private const val SUNLIGHT_REDUCTION_AT_END = 50
        private const val MAX_TILE_TRAVERSALS = 10
    }

    /**
     * Moves clouds according to their rules, handles raining, merging, and destruction.
     */
    fun moveClouds() {
        // tracking moving cloud
        var movingId: Int? = null
        while (existsCloudCanMove()) {
            // get the moveable cloud with the lowest id
            val cloudToMove = clouds
                .filter { canMoveCloud(it) }
                .minBy { it.id }

            if (cloudToMove.id != movingId) {
                val previousCloud = movingId?.let { id -> clouds.find { it.id == id } }
                movingId = cloudToMove.id
                if (previousCloud?.duration == 1) Logger.logCloudDestroyed(previousCloud.id, previousCloud.location)
            }
            // Rain
            if (canRain5000L(cloudToMove)) {
                rain(cloudToMove)
            }
            // Incase after raining, the cloud is destroyed
            if (!clouds.contains(cloudToMove)) { // Only cloudToMove have the reference to the cloud
                continue
            }
            // Get the tile in the direction of the cloud
            val tile = tilemap.idToTile[cloudToMove.location]
            val targetTileId = tilemap.getTileIdInDirection(cloudToMove.location, tile!!.direction!!)
            moveCloudTo(cloudToMove, targetTileId!!)  // Merging can happen here
        }
        resetAllClouds()
        reduceSunlightAtTheEnd()
    }

    private fun rain(cloud: Cloud) { // Caling this, we ensure that the cloud has >= 5000L
        val tile = tilemap.idToTile[cloud.location]

        if (tile?.type == TileType.FIELD || tile?.type == TileType.PLANTATION) {
            val plantableTile = tile as Plantable
            if (canRainSoilMoistureBelowCapacity(plantableTile)) {
                val difference = plantableTile.moistureCapacity - plantableTile.moisture
                cloud.amount -= difference
                plantableTile.moisture = plantableTile.moistureCapacity
                Logger.logRain(cloud.id, cloud.location, difference)
            }
            if (canRainBigDifferenceMoisture(cloud, plantableTile)) {
                plantableTile.moisture = plantableTile.moistureCapacity
                Logger.logRain(cloud.id, cloud.location, cloud.amount)
                // Set the cloud amount to 0
                cloud.amount = 0
                Logger.logCloudDestroyed(cloud.id, cloud.location)
            }
        }
        // Rain down all the water for normal tiles
        Logger.logRain(cloud.id, cloud.location, cloud.amount)
        cloud.amount = 0
        Logger.logCloudDestroyed(cloud.id, cloud.location)
    }

    private fun canRainSoilMoistureBelowCapacity(tile: Plantable): Boolean {
        return tile.moisture < tile.moistureCapacity
    }

    private fun canRain5000L(cloud: Cloud): Boolean {
        return cloud.amount >= MINIMUM_WATER_FOR_RAIN
    }

    private fun canRainBigDifferenceMoisture(cloud: Cloud, tile: Plantable): Boolean {
        return tile.moistureCapacity - tile.moisture > cloud.amount
    }

    private fun existsCloudCanMove(): Boolean {
        for (cloud in clouds) {
            if (canMoveCloud(cloud)) return true
        }
        return false
    }

    private fun moveCloudTo(cloud: Cloud, targetTileId: Int) {
        val oldTile = tilemap.idToTile[cloud.location]
        val targetTile = tilemap.idToTile[targetTileId]
        Logger.logCloudMoved(cloud.id, cloud.amount, cloud.location, targetTileId)
        if (oldTile?.type == TileType.FIELD || oldTile?.type == TileType.PLANTATION) {
            val plantableTile = oldTile as Plantable
            Logger.logCloudMoveSunlight(oldTile.id, plantableTile.sunlight!!)
            if (plantableTile.sunlight != null) {
                plantableTile.sunlight = maxOf(plantableTile.sunlight!! - SUNLIGHT_REDUCTION_ON_MOVE, 0)
            }
        }
        //Find if there is a cloud on the target tile
        val mergingCloud = shouldMerge(cloud)
        if (mergingCloud != null) {
            mergeClouds(cloud, mergingCloud)
            return
        }
        cloud.location = targetTileId
        cloud.tileTraversalsLeft -= 1

        if (targetTile!!.type == TileType.VILLAGE) {
            Logger.logCloudGotStuck(cloud.id, cloud.location)
        }
    }

    private fun canMoveCloud(cloud: Cloud): Boolean {
        var ret = true  // default return value
        if (cloud.tileTraversalsLeft == 0) ret = false
        val tile = tilemap.idToTile[cloud.location] ?: return false
        if (tile.type == TileType.VILLAGE) ret = false  // Cloud get stuck here and destroyed in the end of the tick
        if (!tile.airflow) ret = false
        if (tile.direction == null) ret = false
        if (tilemap.getTileIdInDirection(cloud.location, tile.direction!!) == null) ret = false

        return ret
    }

    private fun shouldMerge(cloud1: Cloud): Cloud? {
        val tile = tilemap.idToTile[cloud1.location]
        val cloud2TileId = tilemap.getTileIdInDirection(tile!!.id, tile.direction!!)
        for (cloud2 in clouds) {
            if (cloud1.id != cloud2.id && cloud2.location == cloud2TileId) {
                return cloud2
            }
        }
        return null
    }

    private fun mergeClouds(cloud1: Cloud, cloud2: Cloud) {
        val newAmount = cloud1.amount + cloud2.amount
        val newDuration = minOf(cloud1.duration, cloud2.duration)
        val newLocation = cloud1.location
        val newTileTraversalsLeft = maxOf(cloud1.tileTraversalsLeft, cloud2.tileTraversalsLeft)
        //update maxCloudId for all clouds
        Cloud.maxCloudId += 1
        val newCloud = Cloud(Cloud.maxCloudId, newLocation, newAmount, newDuration, newTileTraversalsLeft)
        //add newCloud to clouds
        Logger.logCloudUnion(
            Pair(cloud1.id, cloud2.id), newCloud.id, newCloud.amount,
            newCloud.duration, newCloud.location
        )
        val targetTile = tilemap.idToTile[newCloud.location]
        if (targetTile!!.type == TileType.VILLAGE) {
            Logger.logCloudGotStuck(newCloud.id, newCloud.location)
        }
        destroyCloud(cloud1)
        destroyCloud(cloud2)
        clouds.add(newCloud)
    }

    private fun resetAllClouds() {
        //reduce duration by 1
        for (cloud in clouds) {
            if (cloud.duration == -1) continue
            cloud.duration -= 1
        }
        for (cloud in clouds) {
            cloud.tileTraversalsLeft = MAX_TILE_TRAVERSALS
        }
        val cloudsToDestroy = mutableListOf<Cloud>()
        for (cloud in clouds) {
            if (canDestroyCloudRain(cloud)) {
                cloudsToDestroy.add(cloud)
            }
            if (canDestroyCloudDuration(cloud)) {
                cloudsToDestroy.add(cloud)
                Logger.logCloudDestroyed(cloud.id, cloud.location)
            }
            if (canDestroyCloudStuck(cloud)) {
                cloudsToDestroy.add(cloud)
            }

        }
        for (cloud in cloudsToDestroy) {
            destroyCloud(cloud)
        }
    }

    private fun reduceSunlightAtTheEnd() {
        //Sort clouds by location
        clouds.sortBy { it.location }
        for (cloud in clouds) {
            val tile = tilemap.idToTile[cloud.location]
            if (tile?.type == TileType.FIELD || tile?.type == TileType.PLANTATION) {
                val plantableTile = tile as Plantable
                if (plantableTile.sunlight != null) {
                    plantableTile.sunlight = maxOf(0, plantableTile.sunlight!! - SUNLIGHT_REDUCTION_AT_END)
                }
                Logger.logCloudPosition(cloud.id, cloud.location, plantableTile.sunlight!!)
            }
        }

    }

    private fun destroyCloud(cloud: Cloud) {
        clouds.remove(cloud)
    }

    private fun canDestroyCloudStuck(cloud: Cloud): Boolean { // later, change this to respective destroy to log
        //get tile
        val tile = tilemap.idToTile[cloud.location]
        return tile?.type == TileType.VILLAGE
    }

    /* Cloud is destroyed if it has no water left */
    private fun canDestroyCloudRain(cloud: Cloud): Boolean {
        return cloud.amount == 0
    }

    /* Cloud is destroyed if its duration has expired */
    private fun canDestroyCloudDuration(cloud: Cloud): Boolean {
        return cloud.duration == 0
    }

    /**
     * Get the cloud located on a specific tile.
     * @param tileId The ID of the tile to check for a cloud.
     * @return The cloud on the specified tile, or null if no cloud is present.
     */
    fun getCloudOnTile(tileId: Int): Cloud? {
        return clouds.firstOrNull { it.location == tileId }
    }

    /**
     * Adds a new cloud to the cloud handler.
     * @param cloud The cloud to be added.
     */
    fun addCloud(cloud: Cloud) {
        clouds.add(cloud)
    }

    /**
     * Removes a cloud from the cloud handler.
     * @param cloud The cloud to be removed.
     */
    fun removeCloud(cloud: Cloud) {
        clouds.remove(cloud)
    }

    /**
     * Synchronizes the maximum cloud ID with the current clouds in the handler.
     * This ensures that new clouds receive unique IDs.
     */
    fun syncMaxCloudId() {
        val currentMax = clouds.maxOfOrNull { it.id } ?: 0
        if (currentMax > Cloud.maxCloudId) {
            Cloud.maxCloudId = currentMax
        }
    }

}


