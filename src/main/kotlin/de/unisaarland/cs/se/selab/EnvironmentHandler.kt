package de.unisaarland.cs.se.selab
import de.unisaarland.cs.se.selab.map.Plantable
import de.unisaarland.cs.se.selab.map.Tile
import de.unisaarland.cs.se.selab.map.TileMap
import de.unisaarland.cs.se.selab.map.TileType

/**
 * Handles all environment related tasks, such as sunlight and soil moisture.
 */
class EnvironmentHandler(tilemap : TileMap) {
    var tileMap: TileMap = tilemap
    /** The tilemap representing the farm area. */
    fun setSunlightForTick(yearTick: Int) {
        val sunlight = SunlightValues.sunlightPerTick[yearTick] ?: 0
        for (tile in tileMap.idToTile.values) {
            if (tile.type == TileType.FIELD || tile.type == TileType.PLANTATION) {
                (tile as Plantable).sunlight = sunlight
            }
        }
    }


    /** The tilemap representing the farm area. */
    fun reduceSoilMoisture() {
        var amountField = 0
        var amountPlantation = 0
        for (tile in tileMap.idToTile.values) {
            if (tile.type == TileType.FIELD || tile.type == TileType.PLANTATION) {
                val reduction = if ((tile as Plantable).plant != null) 100 else 70
                adjustMoistureBy(tile, -reduction)
                if (tile.plant != null) {
                    if (tile.moisture < tile.plant!!.plantType.minMoisture) {
                        if (tile.type == TileType.FIELD) {
                            amountField += 1
                        } else {
                            amountPlantation += 1
                        }
                    }
                }
                Logger.logInfoSoilMoisture(amountField, amountPlantation)
            }
        }
    }

    /** The tilemap representing the farm area. */
    private fun adjustMoistureBy(tile: Tile, amount: Int) {
        (tile as Plantable).moisture = (tile.moisture + amount).coerceAtLeast(0)
    }
}