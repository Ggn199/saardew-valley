package de.unisaarland.cs.se.selab.incidents

import de.unisaarland.cs.se.selab.map.TileMap

class IncidentHandler(
    private var tileMap: TileMap,
    private var incidents: MutableList<Incident>
) {
    /**
     * Execute all incidents scheduled for the given tick.
     *
     * @param tick The current game tick.
     */
    fun handleIncidents(tick: Int) {
        incidents.filter { it.tick == tick }.sortedBy { it.id }.forEach { it.execute(tileMap) }
    }
}