package de.unisaarland.cs.se.selab.systemtest.selab25.basictests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * Test for a machine that cannot return while carrying harvest
 */
class MachineBack : ExampleSystemTestExtension() {
    override val name = "MachineBack"
    override val description = "Machine cant come back while carrying harvest"

    override val farms = "example/incident_phase_jsons/machineStuck_farm.json"
    override val scenario = "example/incident_phase_jsons/MachineStuck_scenario.json"
    override val map = "example/incident_phase_jsons/machineStuck_map.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 20
    override val startYearTick = 19

    override suspend fun run() {
        skipUntilString("[INFO] Simulation Info: Tick 0 started at tick 19 within the year.")
        skipUntilString(
            "[DEBUG] Farm: Farm 1 has the following active sowing plans it intends to pursue in this tick: 2."
        )
        assertNextLine("[IMPORTANT] Farm Action: Machine 0 performs SOWING on tile 50 for 1 days.")
        assertNextLine("[IMPORTANT] Farm Sowing: Machine 0 has sowed WHEAT according to sowing plan 2.")
        skipUntilString("[INFO] Simulation Info: Tick 1 started at tick 20 within the year.")
        skipUntilString(
            "[DEBUG] Farm: Farm 1 has the following active sowing plans it intends to pursue in this tick: ."
        )
        assertNextLine("[IMPORTANT] Farm Action: Machine 0 performs HARVESTING on tile 40 for 1 days.")
        assertNextLine("[IMPORTANT] Farm Harvest: Machine 0 has collected 720000 g of ALMOND harvest.")
        skipUntilString("[IMPORTANT] Farm Action: Machine 0 performs HARVESTING on tile 43 for 1 days.")
        skipUntilString("[IMPORTANT] Farm Harvest: Machine 0 has collected 720000 g of ALMOND harvest.")
        assertNextLine("[IMPORTANT] Farm Machine: Machine 0 is finished but failed to return.")
        assertNextLine("[IMPORTANT] Farm: Farm 1 finished its actions.")
    }
}
