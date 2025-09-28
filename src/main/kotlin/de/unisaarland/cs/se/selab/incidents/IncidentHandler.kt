package de.unisaarland.cs.se.selab.incidents

import de.unisaarland.cs.se.selab.map.TileMap

/**
 * Handles the execution of incidents on a TileMap.
 *
 * @property tileMap The TileMap on which incidents will be executed.
 * @property incidents The list of incidents to be managed.
 */
class IncidentHandler(
    private var tileMap: TileMap,
    private var incidents: MutableList<Incident>,
) {
    /**
     * Execute all incidents scheduled for the given tick.
     *
     * @param tick The current game tick.
     */
    fun handleIncidents(tick: Int, yearTick: Int) {
        incidents.filter { it.tick == tick }.sortedBy { it.id }.forEach { it.execute(tileMap, yearTick) }
    }
}
