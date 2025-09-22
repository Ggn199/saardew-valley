package de.unisaarland.cs.se.selab.incidents
import de.unisaarland.cs.se.selab.map.TileMap

/** An abstract class representing an incident */
abstract class Incident {
    abstract val id : Int
    abstract val tick : Int

    /** Execute the incident on the given TileMap */
    abstract fun execute(map : TileMap)
}
