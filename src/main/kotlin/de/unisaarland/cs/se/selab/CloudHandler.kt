package de.unisaarland.cs.se.selab

import de.unisaarland.cs.se.selab.Cloud
import de.unisaarland.cs.se.selab.map.TileMap

class CloudHandler(
    private val tilemap: TileMap,
    private val clouds: MutableList<Cloud>
) {
    fun moveClouds() {
        TODO()
    }
    fun getCloudOnTile(tileId: Int): Cloud? {
        return clouds.firstOrNull { it.location == tileId }
    }
    fun addCloud(cloud: Cloud) {
        clouds.add(cloud)
    }
    fun removeCloud(cloud: Cloud) {
        clouds.remove(cloud)
    }
    fun syncMaxCloudId() {
        val currentMax = clouds.maxOfOrNull { it.id } ?: 0
        if (currentMax > Cloud.maxCloudId) {
            Cloud.maxCloudId = currentMax
        }
    }

}



