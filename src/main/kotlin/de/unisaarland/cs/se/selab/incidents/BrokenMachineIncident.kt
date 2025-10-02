package de.unisaarland.cs.se.selab.incidents
import de.unisaarland.cs.se.selab.Logger
import de.unisaarland.cs.se.selab.farm.Machine
import de.unisaarland.cs.se.selab.map.TileMap

/** An incident representing the broken machine */
class BrokenMachineIncident(
    override val id: Int,
    override val tick: Int,
    val machine: Machine,
    val duration: Int
) : Incident {
    /** Execute the incident on the given TileMap */
    override fun execute(map: TileMap, yearTick: Int) {
        if (duration == -1) {
            machine.brokenTicksLeft = -1 // Permanently broken
        } else {
            machine.brokenTicksLeft = duration + 1
        }

        val affectedTiles = listOf(machine.locatedTileId)
        Logger.logIncident(id, "BROKEN_MACHINE", affectedTiles)
    }
}
