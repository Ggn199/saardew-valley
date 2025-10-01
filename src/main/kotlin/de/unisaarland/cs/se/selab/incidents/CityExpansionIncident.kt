package de.unisaarland.cs.se.selab.incidents
import de.unisaarland.cs.se.selab.CloudHandler
import de.unisaarland.cs.se.selab.Logger
import de.unisaarland.cs.se.selab.map.Tile
import de.unisaarland.cs.se.selab.map.TileMap
import de.unisaarland.cs.se.selab.map.TileType

/** An incident representing the city expansion */
class CityExpansionIncident(
    override val id: Int,
    override val tick: Int,
    val location: Int,
    val cloudHandler: CloudHandler
) : Incident {
    /** Execute the incident on the given TileMap */
    override fun execute(map: TileMap, yearTick: Int) {
        val oldTile = map.getTileById(location) ?: return

        // Replace with a plain VILLAGE tile. All non-required props are ignored.
        val newVillageTile = Tile(
            id = oldTile.id,
            coordinates = oldTile.coordinates,
            type = TileType.VILLAGE,
            ownerId = null, // villages have no farm owner in this model
            direction = null, // no airflow direction
            shed = false // no shed on a village tile
        )
        // Update both indices in TileMap
        map.idToTile[newVillageTile.id] = newVillageTile
        map.coordinateToTile[newVillageTile.coordinates] = newVillageTile
        // Log the incident
        Logger.logIncident(id, "CITY_EXPANSION", listOf(location))
        cloudHandler.isCloudInVillage() // Destroy cloud if it is on a village tile
    }
}
