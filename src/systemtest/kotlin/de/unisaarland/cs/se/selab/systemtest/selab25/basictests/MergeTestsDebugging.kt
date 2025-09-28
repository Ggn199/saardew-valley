package de.unisaarland.cs.se.selab.systemtest.selab25.basictests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * Example system test
 */
class InitAndTick0StartTest : ExampleSystemTestExtension() {
    override val name = "InitAndTick0StartTest"
    override val description = "Validates init logs and the start of simulation/tick 0"

    override val farms = FARMPATH
    override val scenario = SCENARIOPATH
    override val map = MAPPATH

    override val logLevel = LOGLEVEL
    override val maxTicks = 1
    override val startYearTick = 16

    override suspend fun run() {
        assertNextLine("[INFO] Initialization Info: map2_cloud.json successfully parsed and validated.")
        assertNextLine("[INFO] Initialization Info: farms2_cloud.json successfully parsed and validated.")
        assertNextLine("[INFO] Initialization Info: scenario2_cloud.json successfully parsed and validated.")
        assertNextLine("[INFO] Simulation Info: Simulation started at tick 16 within the year.")
        assertNextLine("[INFO] Simulation Info: Tick 0 started at tick 16 within the year.")
        assertNextLine("[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles.")
    }
}

/**
 * Should clouds merge in the correct order (ID based) and keep the correct amount of water.
 */
class Tick0Cloud1UnionOrderTest : ExampleSystemTestExtension() {
    override val name = "Tick0Cloud1UnionOrderTest"
    override val description = "Cloud 1 moves 10→11, then union: 4 and 1 → 5 on tile 11"

    override val farms = FARMPATH
    override val scenario = SCENARIOPATH
    override val map = MAPPATH

    override val logLevel = LOGLEVEL
    override val maxTicks = 1
    override val startYearTick = 16

    override suspend fun run() {
        val move = "[INFO] Cloud Movement: Cloud 1 with 1000 L water moved from tile 10 to tile 11."
        skipUntilString(move)
        assertNextLine(
            "[IMPORTANT] Cloud Union: Clouds 4 and 1" +
                " united to cloud 5 with 2000 L water and duration 1 on tile 11."
        )
    }
}

/**
 * Should a merged cloud keep moving after union if that is the only cloud left.
 */
class Tick0Cloud2PathTest : ExampleSystemTestExtension() {
    override val name = "Tick0Cloud2PathTest"
    override val description = "Cloud 2 marches 20→30 across tiles, then dissipates on 30"

    override val farms = FARMPATH
    override val scenario = SCENARIOPATH
    override val map = MAPPATH

    override val logLevel = LOGLEVEL
    override val maxTicks = 1
    override val startYearTick = 16

    override suspend fun run() {
        skipUntilString("[INFO] Cloud Movement: Cloud 2 with 1000 L water moved from tile 20 to tile 21.")
        assertNextLine("[INFO] Cloud Movement: Cloud 2 with 1000 L water moved from tile 21 to tile 22.")
        assertNextLine("[INFO] Cloud Movement: Cloud 2 with 1000 L water moved from tile 22 to tile 23.")
        assertNextLine("[INFO] Cloud Movement: Cloud 2 with 1000 L water moved from tile 23 to tile 24.")
        assertNextLine("[INFO] Cloud Movement: Cloud 2 with 1000 L water moved from tile 24 to tile 25.")
        assertNextLine("[INFO] Cloud Movement: Cloud 2 with 1000 L water moved from tile 25 to tile 26.")
        assertNextLine("[INFO] Cloud Movement: Cloud 2 with 1000 L water moved from tile 26 to tile 27.")
        assertNextLine("[INFO] Cloud Movement: Cloud 2 with 1000 L water moved from tile 27 to tile 28.")
        assertNextLine("[INFO] Cloud Movement: Cloud 2 with 1000 L water moved from tile 28 to tile 29.")
        assertNextLine("[INFO] Cloud Movement: Cloud 2 with 1000 L water moved from tile 29 to tile 30.")
        assertNextLine("[INFO] Cloud Dissipation: Cloud 2 dissipates on tile 30.")
    }
}

/**
 * Cloud 3 moves 40→41 then gets stuck on 41
 */
class Tick0Cloud3StuckTest : ExampleSystemTestExtension() {
    override val name = "Tick0Cloud3StuckTest"
    override val description = "Cloud 3 moves 40→41 then gets stuck on 41"

    override val farms = FARMPATH
    override val scenario = SCENARIOPATH
    override val map = MAPPATH

    override val logLevel = LOGLEVEL
    override val maxTicks = 1
    override val startYearTick = 16

    override suspend fun run() {
        skipUntilString("[INFO] Cloud Movement: Cloud 3 with 1000 L water moved from tile 40 to tile 41.")
        assertNextLine("[INFO] Cloud Dissipation: Cloud 3 got stuck on tile 41.")
    }
}

/**
 * After union, cloud 5 moves 11→12 and dissipates
 */
class Tick0Cloud5LifecycleTest : ExampleSystemTestExtension() {
    override val name = "Tick0Cloud5LifecycleTest"
    override val description = "After union, cloud 5 moves 11→12 and dissipates"

    override val farms = FARMPATH
    override val scenario = SCENARIOPATH
    override val map = MAPPATH

    override val logLevel = LOGLEVEL
    override val maxTicks = 1
    override val startYearTick = 16

    override suspend fun run() {
        skipUntilString("[INFO] Cloud Movement: Cloud 5 with 2000 L water moved from tile 11 to tile 12.")
        assertNextLine("[INFO] Cloud Dissipation: Cloud 5 dissipates on tile 12.")
    }
}

/**
 * Farm 1 does nothing (no sowing plans) and three CLOUD_CREATION incidents happen
 */
class Tick0FarmAndIncidentsTest : ExampleSystemTestExtension() {
    override val name = "Tick0FarmAndIncidentsTest"
    override val description = "Farm 1 logs (empty sowing plans) and three CLOUD_CREATION incidents"

    override val farms = FARMPATH
    override val scenario = SCENARIOPATH
    override val map = MAPPATH

    override val logLevel = LOGLEVEL
    override val maxTicks = 1
    override val startYearTick = 16

    override suspend fun run() {
        skipUntilString("[IMPORTANT] Farm: Farm 1 starts its actions.")
        assertNextLine(
            "[DEBUG] Farm: Farm 1 has the following active sowing plans it intends to pursue in this tick: ."
        )
        assertNextLine("[IMPORTANT] Farm: Farm 1 finished its actions.")
        assertNextLine("[IMPORTANT] Incident: Incident 1 of type CLOUD_CREATION happened and affected tiles 21.")
        assertNextLine("[IMPORTANT] Incident: Incident 2 of type CLOUD_CREATION happened and affected tiles 27.")
        assertNextLine("[IMPORTANT] Incident: Incident 3 of type CLOUD_CREATION happened and affected tiles 25.")
    }
}

/**
 * Cloud 0 marches 21→25, then unions with 2 → 3 at tile 25
 */
class Tick1Cloud0UnionTest : ExampleSystemTestExtension() {
    override val name = "Tick1Cloud0UnionTest"
    override val description = "Tick 1: Cloud 0 marches 21→25, then unions with 2 → 3 at tile 25"

    override val farms = FARMPATH
    override val scenario = SCENARIOPATH
    override val map = MAPPATH

    override val logLevel = LOGLEVEL
    override val maxTicks = 2
    override val startYearTick = 16

    override suspend fun run() {
        skipUntilString("[INFO] Simulation Info: Tick 1 started at tick 17 within the year.")
        assertNextLine("[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles.")
        assertNextLine("[INFO] Cloud Movement: Cloud 0 with 1000 L water moved from tile 21 to tile 22.")
        assertNextLine("[INFO] Cloud Movement: Cloud 0 with 1000 L water moved from tile 22 to tile 23.")
        assertNextLine("[INFO] Cloud Movement: Cloud 0 with 1000 L water moved from tile 23 to tile 24.")
        assertNextLine("[INFO] Cloud Movement: Cloud 0 with 1000 L water moved from tile 24 to tile 25.")
        assertNextLine(
            "[IMPORTANT] Cloud Union: Clouds 2 and 0 united to cloud 3 with 2000 L water and duration 1 on tile 25."
        )
    }
}

/**
 * Cloud 1 loops to 25, unions with 3 → 4; cloud 4 loops and dissipates on 24; then farm starts
 */
class Tick1Cloud1ThenCloud4LifecycleTest : ExampleSystemTestExtension() {
    override val name = "Tick1Cloud1ThenCloud4LifecycleTest"
    override val description = "Cloud 1 loops to 25, unions with 3 → 4; cloud 4" +
        " loops and dissipates on 24; then farm starts"

    override val farms = FARMPATH
    override val scenario = SCENARIOPATH
    override val map = MAPPATH

    override val logLevel = LOGLEVEL
    override val maxTicks = 2
    override val startYearTick = 16

    override suspend fun run() {
        // Cloud 1 multi-move into 25
        skipUntilString("[INFO] Cloud Movement: Cloud 1 with 1000 L water moved from tile 27 to tile 28.")
        assertNextLine("[INFO] Cloud Movement: Cloud 1 with 1000 L water moved from tile 28 to tile 29.")
        assertNextLine("[INFO] Cloud Movement: Cloud 1 with 1000 L water moved from tile 29 to tile 30.")
        assertNextLine("[INFO] Cloud Movement: Cloud 1 with 1000 L water moved from tile 30 to tile 20.")
        assertNextLine("[INFO] Cloud Movement: Cloud 1 with 1000 L water moved from tile 20 to tile 21.")
        assertNextLine("[INFO] Cloud Movement: Cloud 1 with 1000 L water moved from tile 21 to tile 22.")
        assertNextLine("[INFO] Cloud Movement: Cloud 1 with 1000 L water moved from tile 22 to tile 23.")
        assertNextLine("[INFO] Cloud Movement: Cloud 1 with 1000 L water moved from tile 23 to tile 24.")
        assertNextLine("[INFO] Cloud Movement: Cloud 1 with 1000 L water moved from tile 24 to tile 25.")
        assertNextLine(
            "[IMPORTANT] Cloud Union: Clouds 3 and 1" +
                " united to cloud 4 with 3000 L water and duration 1 on tile 25."
        )
        // Cloud 4 carousel around the ring, then dissipate on 24
        assertNextLine("[INFO] Cloud Movement: Cloud 4 with 3000 L water moved from tile 25 to tile 26.")
        assertNextLine("[INFO] Cloud Movement: Cloud 4 with 3000 L water moved from tile 26 to tile 27.")
        assertNextLine("[INFO] Cloud Movement: Cloud 4 with 3000 L water moved from tile 27 to tile 28.")
        assertNextLine("[INFO] Cloud Movement: Cloud 4 with 3000 L water moved from tile 28 to tile 29.")
        assertNextLine("[INFO] Cloud Movement: Cloud 4 with 3000 L water moved from tile 29 to tile 30.")
        assertNextLine("[INFO] Cloud Movement: Cloud 4 with 3000 L water moved from tile 30 to tile 20.")
        assertNextLine("[INFO] Cloud Movement: Cloud 4 with 3000 L water moved from tile 20 to tile 21.")
        assertNextLine("[INFO] Cloud Movement: Cloud 4 with 3000 L water moved from tile 21 to tile 22.")
        assertNextLine("[INFO] Cloud Movement: Cloud 4 with 3000 L water moved from tile 22 to tile 23.")
        assertNextLine("[INFO] Cloud Movement: Cloud 4 with 3000 L water moved from tile 23 to tile 24.")
        assertNextLine("[INFO] Cloud Dissipation: Cloud 4 dissipates on tile 24.")
        // Farm 1 begins again this tick (end-of-sequence anchor)
        assertNextLine("[IMPORTANT] Farm: Farm 1 starts its actions.")
    }
}
