package de.unisaarland.cs.se.selab.incidents
import de.unisaarland.cs.se.selab.map.TileMap

/** An incident representing the animal attack */
class AnimalAttackIncident(
    override val id: Int,
    override val tick: Int,
    val tileIdsInRadius: List<Int>
) : Incident() {
    /** Execute the incident on the given TileMap */
    override fun execute(map: TileMap) {
        // Implementation of drought incident effect on the map
    }
}