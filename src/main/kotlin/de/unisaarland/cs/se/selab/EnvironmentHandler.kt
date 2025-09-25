package de.unisaarland.cs.se.selab
import de.unisaarland.cs.se.selab.map.Plantable
import de.unisaarland.cs.se.selab.map.Tile
import de.unisaarland.cs.se.selab.map.TileMap
import de.unisaarland.cs.se.selab.map.TileType

const val REDUCE_100 = 1000
const val REDUCE_70 = 0

/**
 * Handles all environment related tasks, such as sunlight and soil moisture.
 */
class EnvironmentHandler(tilemap: TileMap) {
    var tileMap: TileMap = tilemap

    /** The tilemap representing the farm area. */
    fun setSunlightForTick(yearTick: Int) {
        val sunlight = SunlightValues.sunlightPerTick[yearTick] ?: 0
        for (tile in tileMap.idToTile.values) {
            if (tile.type == TileType.FIELD || tile.type == TileType.PLANTATION) {
                val plantableTile = tile as? Plantable
                plantableTile?.sunlight = sunlight
            }
        }
    }

    /** The tilemap representing the farm area. */
    fun reduceSoilMoisture() {
        var amountField = 0
        var amountPlantation = 0

        tileMap.idToTile.values.forEach { tile ->
            val p = tile as? Plantable ?: return@forEach
            if (p.type != TileType.FIELD && p.type != TileType.PLANTATION) return@forEach

            val reduction = if (p.plant != null) REDUCE_100 else REDUCE_70
            adjustMoistureBy(p, -reduction)

            val belowMin = p.plant?.let { p.moisture < it.plantType.minMoisture } == true
            if (!belowMin) return@forEach

            if (p.type == TileType.FIELD) amountField++ else amountPlantation++
        }

        Logger.logInfoSoilMoisture(amountField, amountPlantation)
    }

    /** The tilemap representing the farm area. */
    private fun adjustMoistureBy(tile: Tile, amount: Int) {
        (tile as Plantable).moisture = (tile.moisture + amount).coerceAtLeast(0)
    }
}
