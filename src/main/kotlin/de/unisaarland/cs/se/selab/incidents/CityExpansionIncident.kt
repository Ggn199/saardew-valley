package de.unisaarland.cs.se.selab.incidents
import de.unisaarland.cs.se.selab.map.TileMap
import de.unisaarland.cs.se.selab.map.Tile
import de.unisaarland.cs.se.selab.Logger
import de.unisaarland.cs.se.selab.map.TileType
//import de.unisaarland.cs.se.selab.map.Coordinate

/** An incident representing the city expansion */
class CityExpansionIncident(
    override val id: Int,
    override val tick: Int,
    val location : Int
) : Incident() {
    /** Execute the incident on the given TileMap */
    override fun execute(map: TileMap) {
        val oldTile = map.getTileById(location) ?: return

        // Replace with a plain VILLAGE tile. All non-required props are ignored.
        val newVillageTile = Tile(
            id = oldTile.id,
            coordinates = oldTile.coordinates,
            type = TileType.VILLAGE,
            ownerId = null,            // villages have no farm owner in this model
            airflow = false,           // villages do not have airflow
            direction = null,          // no airflow direction
            shed = false               // no shed on a village tile
        )

        // Update both indices in TileMap
        map.idToTile[newVillageTile.id] = newVillageTile
        map.coordinateToTile[newVillageTile.coordinates] = newVillageTile

        // Log the incident
        Logger.logIncident(id, "CITY_EXPANSION", listOf(location))
    }
}
