package de.unisaarland.cs.se.selab
import de.unisaarland.cs.se.selab.map.Tile
import de.unisaarland.cs.se.selab.map.TileMap

/**
 * Handles all environment related tasks, such as sunlight and soil moisture.
 */
class EnvironmentHandler(tilemap : TileMap) {

    /** The tilemap representing the farm area. */
    fun setSunlightForTick(tick: Int) {
        // get it from the object
    }

    /** The tilemap representing the farm area. */
    fun reduceSoilMoisture() {
        // reduce soil moisture for all tiles
    }

    /** The tilemap representing the farm area. */
    private fun adjustMoistureBy(plantable: Tile, amount: Int) {
        // adjust soil moisture by amount for all tiles
    }
}