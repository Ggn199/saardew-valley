package de.unisaarland.cs.se.selab.incidents
import de.unisaarland.cs.se.selab.map.TileMap

/** An incident representing the bee happy */
class BeeHappyIncident(
    override val id: Int,
    override val tick: Int,
    val tileIdsInRadius: List<Int>,
    val effect: Int
) : Incident() {
    /** Execute the incident on the given TileMap */
    override fun execute(map: TileMap) {
        // Implementation of drought incident effect on the map
    }
}