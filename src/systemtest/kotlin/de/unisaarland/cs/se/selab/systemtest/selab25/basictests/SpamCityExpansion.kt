package de.unisaarland.cs.se.selab.systemtest.selab25.basictests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * tests spam city expansion incident.
 *
 */
class SpamCityExpansion : ExampleSystemTestExtension() {
    override val name = "SpamCityExpansion"
    override val description = "Ensure the interaction between city expansion and cloud incident"

    override val farms = "example/incident_phase_jsons/city_farm.json"
    override val scenario = "example/incident_phase_jsons/city_scenario.json"
    override val map = "example/incident_phase_jsons/city_map.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 2
    override val startYearTick = 7

    override suspend fun run() {
        skipUntilString("[IMPORTANT] Incident: Incident 5 of type CITY_EXPANSION happened and affected tiles 13.")
        assertNextLine("[INFO] Cloud Dissipation: Cloud 3 got stuck on tile 13.")
        assertNextLine("[IMPORTANT] Incident: Incident 6 of type CITY_EXPANSION happened and affected tiles 12.")
        assertNextLine("[INFO] Cloud Dissipation: Cloud 2 got stuck on tile 12.")
        assertNextLine("[IMPORTANT] Incident: Incident 7 of type CITY_EXPANSION happened and affected tiles 11.")
        assertNextLine("[INFO] Cloud Dissipation: Cloud 1 got stuck on tile 11.")
        assertNextLine("[IMPORTANT] Incident: Incident 8 of type CITY_EXPANSION happened and affected tiles 10.")
        assertNextLine("[INFO] Cloud Dissipation: Cloud 0 got stuck on tile 10.")
    }
}
