package de.unisaarland.cs.se.selab.incidents
import de.unisaarland.cs.se.selab.map.TileMap

/** An abstract class representing an incident */
interface Incident {
    val id: Int
    val tick: Int

    /** Execute the incident on the given TileMap */
    fun execute(map: TileMap, yearTick: Int = 0)
}
