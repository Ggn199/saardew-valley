package de.unisaarland.cs.se.selab

import de.unisaarland.cs.se.selab.map.Plantable
import de.unisaarland.cs.se.selab.map.TileMap
import de.unisaarland.cs.se.selab.map.TileType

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
        var MAX_CLOUD_ID = -1
    }

    /**
     * Moves clouds according to their rules, handles raining, merging, and destruction.
     */
    fun moveClouds() {
        var previousCloudId = -1

        while (clouds.any { it.id > previousCloudId }) {
            val currentCloud = getNextCloudToProcess(previousCloudId)
            previousCloudId = processCloud(currentCloud)
        }

        resetAllClouds()
        reduceSunlightAtTheEnd()
    }

    private fun getNextCloudToProcess(previousCloudId: Int): Cloud {
        return clouds
            .filter { it.id > previousCloudId }
            .minBy { it.id }
    }

    private fun processCloud(cloud: Cloud): Int {
        if (!canMoveCloud(cloud)) {
            handleStationaryCloud(cloud)
            return cloud.id
        }

        moveCloudUntilStopped(cloud)
        handleEndOfMovement(cloud)
        return cloud.id
    }

    private fun handleStationaryCloud(cloud: Cloud) {
        val tile = tilemap.idToTile[cloud.location]
        if (tile?.type == TileType.VILLAGE) {
            Logger.logCloudGotStuck(cloud.id, cloud.location)
            destroyCloud(cloud)
        }
        if (canRain5000L(cloud) && clouds.contains(cloud)) {
            rain(cloud)
        }
        if (cloud.duration == 1 && clouds.contains(cloud)) {
            Logger.logCloudDestroyed(cloud.id, cloud.location)
            destroyCloud(cloud)
        }
    }

    private fun moveCloudUntilStopped(cloud: Cloud) {
        while (canMoveCloud(cloud)) {
            if (canRain5000L(cloud) && clouds.contains(cloud)) {
                rain(cloud)
            }
            if (!clouds.contains(cloud)) {
                break
            }
            val tile = tilemap.idToTile[cloud.location]
            val direction = tile?.direction ?: return
            val targetTileId = tilemap.getTileIdInDirection(cloud.location, direction) ?: return
            moveCloudTo(cloud, targetTileId)
            if (!clouds.contains(cloud)) { break }
        }
    }

    private fun handleEndOfMovement(cloud: Cloud) {
        if (canRain5000L(cloud) && clouds.contains(cloud)) {
            rain(cloud)
        }

        if (cloud.duration == 1 && clouds.contains(cloud)) {
            Logger.logCloudDestroyed(cloud.id, cloud.location)
            destroyCloud(cloud)
        }
    }

    private fun rain(cloud: Cloud) { // cloud.amount >= 5000L
        val tile = tilemap.idToTile[cloud.location]

        if (tile?.type == TileType.FIELD || tile?.type == TileType.PLANTATION) {
            val plantableTile = tile as? Plantable ?: return

            if (canRainSoilMoistureBelowCapacity(plantableTile)) {
                val difference = plantableTile.moistureCapacity - plantableTile.moisture

                if (cloud.amount <= difference) {
                    Logger.logRain(cloud.id, cloud.location, cloud.amount)
                    plantableTile.moisture += cloud.amount
                    Logger.logCloudDestroyed(cloud.id, cloud.location)
                    destroyCloud(cloud)
                } else {
                    Logger.logRain(cloud.id, cloud.location, difference)
                    plantableTile.moisture = plantableTile.moistureCapacity
                    cloud.amount -= difference
                }
                return
            }

            return
        }

        // Non-plantable: always rain all and dissipate
        Logger.logRain(cloud.id, cloud.location, cloud.amount)
        Logger.logCloudDestroyed(cloud.id, cloud.location)
        destroyCloud(cloud)
    }

    private fun canRainSoilMoistureBelowCapacity(tile: Plantable): Boolean {
        return tile.moisture < tile.moistureCapacity
    }

//    private fun canRainBigDifferenceMoisture(cloud: Cloud, tile: Plantable): Boolean {
    //       return tile.moistureCapacity - tile.moisture > cloud.amount
    //   }

    private fun canRain5000L(cloud: Cloud): Boolean {
        return cloud.amount >= MINIMUM_WATER_FOR_RAIN
    }

    private fun moveCloudTo(cloud: Cloud, targetTileId: Int) {
        val oldTile = tilemap.idToTile[cloud.location]
        val targetTile = tilemap.idToTile[targetTileId]
        Logger.logCloudMoved(cloud.id, cloud.amount, cloud.location, targetTileId)
        if (oldTile?.type == TileType.FIELD || oldTile?.type == TileType.PLANTATION) {
            val plantableTile = oldTile as Plantable
            var sunlight = plantableTile.sunlight
            if (sunlight != null) {
                plantableTile.sunlight = maxOf(sunlight - SUNLIGHT_REDUCTION_ON_MOVE, 0)
                sunlight = maxOf(sunlight - SUNLIGHT_REDUCTION_ON_MOVE, 0)
                Logger.logCloudMoveSunlight(oldTile.id, sunlight)
            }
        }
        cloud.tileTraversalsLeft -= 1
        // Find if there is a cloud on the target tile
        val mergingCloud = shouldMerge(cloud)
        if (mergingCloud != null) {
            mergeClouds(cloud, mergingCloud)
            return
        }
        cloud.location = targetTileId

        if (targetTile?.type == TileType.VILLAGE) {
            Logger.logCloudGotStuck(cloud.id, cloud.location)
            destroyCloud(cloud)
        }
    }

    private fun canMoveCloud(cloud: Cloud): Boolean {
        var ret = true // default return value
        if (cloud.tileTraversalsLeft == 0) ret = false
        val tile = tilemap.idToTile[cloud.location] ?: return false
        if (tile.type == TileType.VILLAGE) ret = false // Cloud get stuck here and destroyed in the end of the tick
        if (tile.direction == null) ret = false
        if (tile.direction != null && tilemap.getTileIdInDirection(cloud.location, tile.direction) == null) ret = false

        return ret
    }

    private fun shouldMerge(cloud1: Cloud): Cloud? {
        val tile = tilemap.idToTile[cloud1.location]
        if (tile != null && tile.direction != null) {
            val direction = tile.direction
            val cloud2Location = tilemap.getTileIdInDirection(tile.id, direction)
            val cloudIds = clouds.map { it.id }
            for (cloud2Id in cloudIds) {
                val cloud2 = clouds.firstOrNull { it.id == cloud2Id }
                if (cloud1.id != cloud2Id && cloud2?.location == cloud2Location) {
                    return cloud2
                }
            }
        }
        return null
    }

    /**
     * Merges two clouds into a new cloud with combined properties.
     * The new cloud's ID is incremented from the maximum existing cloud ID.
     * The new cloud's amount is the sum of both clouds' amounts.
     * The new cloud's duration is the minimum of both clouds' durations, unless one is -1 (infinite).
     * The new cloud's location is the location of the second cloud.
     * The new cloud's tile traversals left is the maximum of both clouds' tile traversals left.
     * Both original clouds are destroyed after merging.
     * @param cloud1 The first cloud to merge.
     * @param cloud2 The second cloud to merge.
     */
    fun mergeClouds(cloud1: Cloud, cloud2: Cloud) {
        val newAmount = cloud1.amount + cloud2.amount
        val newDuration: Int = if (cloud1.duration == -1) {
            cloud2.duration
        } else if (cloud2.duration == -1) {
            cloud1.duration
        } else {
            minOf(cloud1.duration, cloud2.duration)
        }
        val newLocation = cloud2.location
        val newTileTraversalsLeft = maxOf(cloud1.tileTraversalsLeft, cloud2.tileTraversalsLeft)
        // update maxCloudId for all clouds
        MAX_CLOUD_ID += 1
        val maxId = MAX_CLOUD_ID
        val newCloud = Cloud(maxId, newLocation, newAmount, newDuration, newTileTraversalsLeft)
        // add newCloud to clouds
        Logger.logCloudUnion(
            Pair(cloud1.id, cloud2.id),
            newCloud.id,
            newCloud.amount,
            newCloud.duration,
            newCloud.location
        )
        destroyCloud(cloud1)
        destroyCloud(cloud2)
        clouds.add(newCloud)
    }

    private fun resetAllClouds() {
        // reduce duration by 1
        var i = 0
        while (i < clouds.size) {
            if (clouds[i].duration == -1) continue
            clouds[i].duration -= 1
            i += 1
        }
        i = 0
        while (i < clouds.size) {
            clouds[i].tileTraversalsLeft = MAX_TILE_TRAVERSALS
            i += 1
        }
    }

    private fun reduceSunlightAtTheEnd() {
        // Sort clouds by location
        clouds.sortBy { it.location }
        for (cloudId in clouds.map { it.id }) {
            val cloud = clouds.firstOrNull { it.id == cloudId } ?: continue
            val tile = tilemap.idToTile[cloud.location]
            if (tile?.type == TileType.FIELD || tile?.type == TileType.PLANTATION) {
                val plantableTile = tile as Plantable
                val currentSunLight = plantableTile.sunlight
                if (currentSunLight != null) {
                    val newSunlight = maxOf(0, currentSunLight - SUNLIGHT_REDUCTION_AT_END)
                    plantableTile.sunlight = newSunlight
                    Logger.logCloudPosition(cloud.id, cloud.location, newSunlight)
                }
            }
        }
    }

    private fun destroyCloud(cloud: Cloud) {
        clouds.remove(cloud)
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
     * Checks if there are no clouds in the cloud handler.
     * @return True if there are no clouds, false otherwise.
     */
    fun isEmpty(): Boolean {
        return clouds.isEmpty()
    }

    /**
     * Checks if any cloud is currently located in a village tile.
     * If a cloud is found in a village, it is destroyed and logged.
     */
    fun isCloudInVillage() {
        for (cloud in clouds) {
            val tile = tilemap.idToTile[cloud.location]
            if (tile?.type == TileType.VILLAGE) {
                Logger.logCloudGotStuck(cloud.id, cloud.location)
                destroyCloud(cloud)
            }
        }
    }
}
