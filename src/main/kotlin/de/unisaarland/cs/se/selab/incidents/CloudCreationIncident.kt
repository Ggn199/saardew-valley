package de.unisaarland.cs.se.selab.incidents
import de.unisaarland.cs.se.selab.CloudHandler
import de.unisaarland.cs.se.selab.map.TileMap

/** An incident representing the cloud creation */
class CloudCreationIncident(
    override val id: Int,
    override val tick: Int,
    val cloudHandler: CloudHandler,
    val tileIdsInRadius: List<Int>,
    val amount: Int,
    val duration: Int
) : Incident() {
    /** Execute the incident on the given TileMap */
    override fun execute(map: TileMap) {
        // Implementation of drought incident effect on the map
    }
}