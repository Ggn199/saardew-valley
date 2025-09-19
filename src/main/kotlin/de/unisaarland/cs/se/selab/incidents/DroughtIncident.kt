package de.unisaarland.cs.se.selab.incidents
import de.unisaarland.cs.se.selab.map.TileMap

/** An incident representing the drought */
class DroughtIncident(
    override val id: Int,
    override val tick: Int,
    val tileIdsInRadius: List<Int>,
    val location: Int
) : Incident() {
    /** Execute the incident on the given TileMap */
    override fun execute(map: TileMap) {
        // Implementation of drought incident effect on the map
    }
}
