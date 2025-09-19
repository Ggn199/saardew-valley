package de.unisaarland.cs.se.selab.incidents
import de.unisaarland.cs.se.selab.map.TileMap
import de.unisaarland.cs.se.selab.farm.Machine

/** An incident representing the broken machine */
class BrokenMachineIncident(
    override val id: Int,
    override val tick: Int,
    val machine: Machine,
    val duration: Int
) : Incident() {
    /** Execute the incident on the given TileMap */
    override fun execute(map: TileMap) {
        // Implementation of drought incident effect on the map
    }
}