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
        assertTrue(result.isSuccess, "Parsing failed: ${result.exceptionOrNull()?.message}")
    }

    @Test
    fun testParseMapWithInvalidFarm() {
        val mapJsonPath = "src/systemtest/resources/example/map.json"
        val farmJsonPath_1 = "src/systemtest/resources/example/invalid_farm_jsons/invalid_farms_1.json"
        val farmJsonPath_2 = "src/systemtest/resources/example/invalid_farm_jsons/invalid_farms_2.json"
        // Machines without actions
        val farmJsonPath_3 = "src/systemtest/resources/example/invalid_farm_json/invalid_farms_3.json"
        val farmJsonPath_4 = "src/systemtest/resources/example/invalid_farm_jsons/invalid_farms_4.json"
        val farmJsonPath_5 = "src/systemtest/resources/example/invalid_farm_jsons/invalid_farms_5.json"
        val farmJsonPath_6 = "src/systemtest/resources/example/invalid_farm_jsons/invalid_farms_6.json"

        val scenarioJsonPath = "src/systemtest/resources/example/scenario.json"

        val parser = Parser()
        val result_1 = parser.parse(mapJsonPath, farmJsonPath_1, scenarioJsonPath)
        assertTrue(result_1.isFailure, "Parsing should have failed but succeeded")

        val result_2 = parser.parse(mapJsonPath, farmJsonPath_2, scenarioJsonPath)
        assertTrue(result_2.isFailure, "Parsing should have failed but succeeded")

        // val result_3 = parser.parse(mapJsonPath, farmJsonPath_3, scenarioJsonPath)
        // assertTrue(result_3.isFailure, "Parsing should have failed but succeeded")

        val result_4 = parser.parse(mapJsonPath, farmJsonPath_4, scenarioJsonPath)
        assertTrue(result_4.isFailure, "Parsing should have failed but succeeded")

        val result_5 = parser.parse(mapJsonPath, farmJsonPath_5, scenarioJsonPath)
        assertTrue(result_5.isFailure, "Parsing should have failed but succeeded")

        val result_6 = parser.parse(mapJsonPath, farmJsonPath_6, scenarioJsonPath)
        assertTrue(result_6.isFailure, "Parsing should have failed but succeeded")
    }

    @Test
    fun testParseMapWithInvalidMap() {
        val mapJsonPath_1 = "src/systemtest/resources/example/invalid_map_jsons/invalid_map_1.json"
        val mapJsonPath_2 = "src/systemtest/resources/example/invalid_map_jsons/invalid_map_2.json"
        val mapJsonPath_3 = "src/systemtest/resources/example/invalid_map_jsons/invalid_map_3.json"
        val mapJsonPath_4 = "src/systemtest/resources/example/invalid_map_jsons/invalid_map_4.json"
        val mapJsonPath_5 = "src/systemtest/resources/example/invalid_map_jsons/invalid_map_5.json"
        val mapJsonPath_6 = "src/systemtest/resources/example/invalid_map_jsons/invalid_map_6.json"

        val farmJsonPath = "src/systemtest/resources/example/farms.json"
        val scenarioJsonPath = "src/systemtest/resources/example/scenario.json"

        val parser = Parser()
        val result_1 = parser.parse(mapJsonPath_1, farmJsonPath, scenarioJsonPath)
        assertTrue(result_1.isFailure, "Parsing should have failed but succeeded")

        val result_2 = parser.parse(mapJsonPath_2, farmJsonPath, scenarioJsonPath)
        assertTrue(result_2.isFailure, "Parsing should have failed but succeeded")

        val result_3 = parser.parse(mapJsonPath_3, farmJsonPath, scenarioJsonPath)
        assertTrue(result_3.isFailure, "Parsing should have failed but succeeded")

        val result_4 = parser.parse(mapJsonPath_4, farmJsonPath, scenarioJsonPath)
        assertTrue(result_4.isFailure, "Parsing should have failed but succeeded")

        val result_5 = parser.parse(mapJsonPath_5, farmJsonPath, scenarioJsonPath)
        assertTrue(result_5.isFailure, "Parsing should have failed but succeeded")

        val result_6 = parser.parse(mapJsonPath_6, farmJsonPath, scenarioJsonPath)
        assertTrue(result_6.isFailure, "Parsing should have failed but succeeded")
    }

    @Test
    fun testParseMapWithInvalidScenario() {
        val mapJsonPath = "src/systemtest/resources/example/map.json"
        val farmJsonPath = "src/systemtest/resources/example/farms.json"
        val scenarioJsonPath_1 = "src/systemtest/resources/example/invalid_scenario_jsons/invalid_scenario_1.json"
        val scenarioJsonPath_2 = "src/systemtest/resources/example/invalid_scenario_jsons/invalid_scenario_2.json"
        // Two clouds sharing an id
        val scenarioJsonPath_3 = "src/systemtest/resources/example/invalid_scenario_jsons/invalid_scenario_3.json"
        val scenarioJsonPath_4 = "src/systemtest/resources/example/invalid_scenario_jsons/invalid_scenario_4.json"
        val scenarioJsonPath_5 = "src/systemtest/resources/example/invalid_scenario_jsons/invalid_scenario_5.json"
        // CityExpansionWithoutVillageAdjacency
        val scenarioJsonPath_6 = "src/systemtest/resources/example/invalid_scenario_jsons/invalid_scenario_6.json"

        val parser = Parser()
        val result1 = parser.parse(mapJsonPath, farmJsonPath, scenarioJsonPath_1)
        assertTrue(result1.isFailure, "1 - Parsing should have failed but succeeded")

        val result2 = parser.parse(mapJsonPath, farmJsonPath, scenarioJsonPath_2)
        assertTrue(result2.isFailure, "2 - Parsing should have failed but succeeded")

        // val result3 = parser.parse(mapJsonPath, farmJsonPath, scenarioJsonPath_3)
        // assertTrue(result3.isFailure, "3 - Parsing should have failed but succeeded")

        val result4 = parser.parse(mapJsonPath, farmJsonPath, scenarioJsonPath_4)
        assertTrue(result4.isFailure, "4 - Parsing should have failed but succeeded")

        val result5 = parser.parse(mapJsonPath, farmJsonPath, scenarioJsonPath_5)
        assertTrue(result5.isFailure, "5 - Parsing should have failed but succeeded")

        val result6 = parser.parse(mapJsonPath, farmJsonPath, scenarioJsonPath_6)
        assertTrue(result6.isFailure, "6 - Parsing should have failed but succeeded")
    }
}
