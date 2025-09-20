package de.unisaarland.cs.se.selab.incidents
import de.unisaarland.cs.se.selab.map.TileMap
import de.unisaarland.cs.se.selab.farm.Machine
import de.unisaarland.cs.se.selab.Logger

/** An incident representing the broken machine */
class BrokenMachineIncident(
    override val id: Int,
    override val tick: Int,
    val machine: Machine,
    val duration: Int
) : Incident() {
    /** Execute the incident on the given TileMap */
    override fun execute(map: TileMap) {

        if (duration == -1) {
            machine.brokenTicksLeft = -1  // Permanently broken
        } else {
            machine.brokenTicksLeft = duration
        }

        val affectedTiles = listOf(machine.locatedTileId)

        Logger.logIncident(
            id,
            "BROKEN_MACHINE", // String type as required by your function
            affectedTiles
        )


            }
        }


