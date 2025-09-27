package de.unisaarland.cs.se.selab
import de.unisaarland.cs.se.selab.map.Plantable
import de.unisaarland.cs.se.selab.map.PlantableState
import de.unisaarland.cs.se.selab.map.Tile
import de.unisaarland.cs.se.selab.map.TileMap
import de.unisaarland.cs.se.selab.map.TileType

const val REDUCE_100 = 100
const val REDUCE_70 = 70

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

    /** Reduces the soil moisture of all FIELD and PLANTATION tiles by a certain amount. */
    fun reduceSoilMoisture() {
        var amountField = 0
        var amountPlantation = 0

        tileMap.idToTile.values.forEach { tile ->
            val p = tile as? Plantable ?: return@forEach
            if (p.type != TileType.FIELD && p.type != TileType.PLANTATION) return@forEach

            val reduction = whatToReduce(p)
            adjustMoistureBy(p, -reduction)

            val belowMin = p.plant?.let { p.moisture < it.plantType.minMoisture } == true
            if (!belowMin) return@forEach

            if (p.type == TileType.FIELD) amountField++ else amountPlantation++
        }
        Logger.logInfoSoilMoisture(amountField, amountPlantation)
    }

    /** Decides what amount should be reduced */
    private fun whatToReduce(tile: Tile): Int {
        val p = tile as? Plantable ?: return 0
        if (p.type != TileType.FIELD && p.type != TileType.PLANTATION) return 0

        return if (p.plant == null || p.state == PlantableState.DEAD) REDUCE_70 else REDUCE_100
    }

    private fun adjustMoistureBy(tile: Tile, amount: Int) {
        (tile as Plantable).moisture = (tile.moisture + amount).coerceAtLeast(0)
    }
}
