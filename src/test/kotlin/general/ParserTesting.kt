package general

import de.unisaarland.cs.se.selab.parser.Parser
import kotlin.test.Test
import kotlin.test.assertTrue

class ParserTesting {
    @Test
    fun testParseMapWithExampleMap() {
        val mapJsonPath = "src/systemtest/resources/example/map.json"
        val farmJsonPath = "src/systemtest/resources/example/farms.json"
        val scenarioJsonPath = "src/systemtest/resources/example/scenario.json"

        val parser = Parser()
        val result = parser.parse(mapJsonPath, farmJsonPath, scenarioJsonPath)
        assertTrue(result.isSuccess, "Parsing failed: ${result.exceptionOrNull()?.message ?: "unknown error"}")
    }

    @Test
    fun testParseMapWithInvalidFarm() {
        val mapJsonPath = "src/systemtest/resources/example/map.json"
        val farmJsonPath1 = "src/systemtest/resources/example/invalid_farm_jsons/invalid_farms_1.json"
        val farmJsonPath2 = "src/systemtest/resources/example/invalid_farm_jsons/invalid_farms_2.json"
        // val farmJsonPath3 = "src/systemtest/resources/example/invalid_farm_json/invalid_farms_3.json"
        // machines without actions
        val farmJsonPath4 = "src/systemtest/resources/example/invalid_farm_jsons/invalid_farms_4.json"
        val farmJsonPath5 = "src/systemtest/resources/example/invalid_farm_jsons/invalid_farms_5.json"
        val farmJsonPath6 = "src/systemtest/resources/example/invalid_farm_jsons/invalid_farms_6.json"

        val scenarioJsonPath = "src/systemtest/resources/example/scenario.json"

        val parser = Parser()
        val result1 = parser.parse(mapJsonPath, farmJsonPath1, scenarioJsonPath)
        assertTrue(result1.isFailure, "Parsing should have failed but succeeded")

        val result2 = parser.parse(mapJsonPath, farmJsonPath2, scenarioJsonPath)
        assertTrue(result2.isFailure, "Parsing should have failed but succeeded")

        // val result3 = parser.parse(mapJsonPath, farmJsonPath3, scenarioJsonPath)
        // assertTrue(result3.isFailure, "Parsing should have failed but succeeded")

        val result4 = parser.parse(mapJsonPath, farmJsonPath4, scenarioJsonPath)
        assertTrue(result4.isFailure, "Parsing should have failed but succeeded")

        val result5 = parser.parse(mapJsonPath, farmJsonPath5, scenarioJsonPath)
        assertTrue(result5.isFailure, "Parsing should have failed but succeeded")

        val result6 = parser.parse(mapJsonPath, farmJsonPath6, scenarioJsonPath)
        assertTrue(result6.isFailure, "Parsing should have failed but succeeded")
    }

    @Test
    fun testParseMapWithInvalidMap() {
        val mapJsonPath1 = "src/systemtest/resources/example/invalid_map_jsons/invalid_map_1.json"
        val mapJsonPath2 = "src/systemtest/resources/example/invalid_map_jsons/invalid_map_2.json"
        val mapJsonPath3 = "src/systemtest/resources/example/invalid_map_jsons/invalid_map_3.json"
        val mapJsonPath4 = "src/systemtest/resources/example/invalid_map_jsons/invalid_map_4.json"
        val mapJsonPath5 = "src/systemtest/resources/example/invalid_map_jsons/invalid_map_5.json"
        val mapJsonPath6 = "src/systemtest/resources/example/invalid_map_jsons/invalid_map_6.json"

        val farmJsonPath = "src/systemtest/resources/example/farms.json"
        val scenarioJsonPath = "src/systemtest/resources/example/scenario.json"

        val parser = Parser()
        val result1 = parser.parse(mapJsonPath1, farmJsonPath, scenarioJsonPath)
        assertTrue(result1.isFailure, "Parsing should have failed but succeeded")

        val result2 = parser.parse(mapJsonPath2, farmJsonPath, scenarioJsonPath)
        assertTrue(result2.isFailure, "Parsing should have failed but succeeded")

        val result3 = parser.parse(mapJsonPath3, farmJsonPath, scenarioJsonPath)
        assertTrue(result3.isFailure, "Parsing should have failed but succeeded")

        val result4 = parser.parse(mapJsonPath4, farmJsonPath, scenarioJsonPath)
        assertTrue(result4.isFailure, "Parsing should have failed but succeeded")

        val result5 = parser.parse(mapJsonPath5, farmJsonPath, scenarioJsonPath)
        assertTrue(result5.isFailure, "Parsing should have failed but succeeded")

        val result6 = parser.parse(mapJsonPath6, farmJsonPath, scenarioJsonPath)
        assertTrue(result6.isFailure, "Parsing should have failed but succeeded")
    }

    @Test
    fun testParseMapWithInvalidScenario() {
        val mapJsonPath = "src/systemtest/resources/example/map.json"
        val farmJsonPath = "src/systemtest/resources/example/farms.json"
        val scenarioJsonPath1 = "src/systemtest/resources/example/invalid_scenario_jsons/invalid_scenario_1.json"
        val scenarioJsonPath2 = "src/systemtest/resources/example/invalid_scenario_jsons/invalid_scenario_2.json"
        val scenarioJsonPath3 = "src/systemtest/resources/example/invalid_scenario_jsons/invalid_scenario_3.json"
        // two clouds sharing an id
        val scenarioJsonPath4 = "src/systemtest/resources/example/invalid_scenario_jsons/invalid_scenario_4.json"
        val scenarioJsonPath5 = "src/systemtest/resources/example/invalid_scenario_jsons/invalid_scenario_5.json"
        val scenarioJsonPath6 = "src/systemtest/resources/example/invalid_scenario_jsons/invalid_scenario_6.json"
        // CityExpansionWithoutVillageAdjacency

        val parser = Parser()

        val result6 = parser.parse(mapJsonPath, farmJsonPath, scenarioJsonPath6)
        assertTrue(result6.isFailure, "6 - Parsing should have failed but succeeded")

        val result1 = parser.parse(mapJsonPath, farmJsonPath, scenarioJsonPath1)
        assertTrue(result1.isFailure, "1 - Parsing should have failed but succeeded")

        val result2 = parser.parse(mapJsonPath, farmJsonPath, scenarioJsonPath2)
        assertTrue(result2.isFailure, "2 - Parsing should have failed but succeeded")

        val result3 = parser.parse(mapJsonPath, farmJsonPath, scenarioJsonPath3)
        assertTrue(result3.isFailure, "3 - Parsing should have failed but succeeded")

        val result4 = parser.parse(mapJsonPath, farmJsonPath, scenarioJsonPath4)
        assertTrue(result4.isFailure, "4 - Parsing should have failed but succeeded")

        val result5 = parser.parse(mapJsonPath, farmJsonPath, scenarioJsonPath5)
        assertTrue(result5.isFailure, "5 - Parsing should have failed but succeeded")
    }
}
