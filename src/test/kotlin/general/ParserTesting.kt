package general

import de.unisaarland.cs.se.selab.main
import de.unisaarland.cs.se.selab.parser.MapParser
import de.unisaarland.cs.se.selab.parser.Parser
import java.io.File
import kotlin.test.Test
import kotlin.test.assertTrue

class ParserTesting {
    @Test
    fun testParserWithSimpleConfigs() {
        val mapJsonPath = "src/systemtest/resources/example/map.json"
        val farmJsonPath = "src/systemtest/resources/example/farms_simple.json"
        val scenarioJsonPath = "src/systemtest/resources/example/scenario_empty.json"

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
    fun testParseMapWithValidMap() {
        val mapJsonPath = "src/systemtest/resources/example/valid_map_jsons/farmTiles.json"
        val mapJsonFile = File(mapJsonPath).readText()
        val parser = MapParser()

        val result = parser.parseMap(mapJsonFile)
        assertTrue(result.isSuccess, "Parsing should have succeeded")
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

    @Test
    fun testParseMapWithMandatoryInvalidMaps() {
        val mapJsonPath1 = "src/systemtest/resources/example/mandatory_map_jsons/DontGrowOnSquare.json"
        val mapJsonPath2 = "src/systemtest/resources/example/mandatory_map_jsons/NoHomeAdvantage.json"
        val mapJsonPath3 = "src/systemtest/resources/example/mandatory_map_jsons/NotANiceNeighbor.json"
        val mapJsonPath4 = "src/systemtest/resources/example/mandatory_map_jsons/NotMyType.json"
        val mapJsonPath5 = "src/systemtest/resources/example/mandatory_map_jsons/NotOneDirection.json"
        val mapJsonPath6 = "src/systemtest/resources/example/mandatory_map_jsons/NoWildlifeNearMyCity.json"
        val mapJsonPath7 = "src/systemtest/resources/example/mandatory_map_jsons/OneBrainCell.json"
        val mapJsonPath8 = "src/systemtest/resources/example/mandatory_map_jsons/WeDontSpeakNegative.json"
        val mapJsonPath9 = "src/systemtest/resources/example/mandatory_map_jsons/WeHaveCompassAtHome.json"

        val mapJsonFile1 = File(mapJsonPath1).readText()
        val mapJsonFile2 = File(mapJsonPath2).readText()
        val mapJsonFile3 = File(mapJsonPath3).readText()
        val mapJsonFile4 = File(mapJsonPath4).readText()
        val mapJsonFile5 = File(mapJsonPath5).readText()
        val mapJsonFile6 = File(mapJsonPath6).readText()
        val mapJsonFile7 = File(mapJsonPath7).readText()
        val mapJsonFile8 = File(mapJsonPath8).readText()
        val mapJsonFile9 = File(mapJsonPath9).readText()

        val parser = MapParser()
        val result1 = parser.parseMap(mapJsonFile1)
        assertTrue(result1.isFailure, "Parsing should have failed but succeeded")
        val result2 = parser.parseMap(mapJsonFile2)
        assertTrue(result2.isFailure, "Parsing should have failed but succeeded")
        val result3 = parser.parseMap(mapJsonFile3)
        assertTrue(result3.isFailure, "Parsing should have failed but succeeded")
        val result4 = parser.parseMap(mapJsonFile4)
        assertTrue(result4.isFailure, "Parsing should have failed but succeeded")
        val result5 = parser.parseMap(mapJsonFile5)
        assertTrue(result5.isFailure, "Parsing should have failed but succeeded")
        val result6 = parser.parseMap(mapJsonFile6)
        assertTrue(result6.isFailure, "Parsing should have failed but succeeded")
        val result7 = parser.parseMap(mapJsonFile7)
        assertTrue(result7.isFailure, "Parsing should have failed but succeeded")
        val result8 = parser.parseMap(mapJsonFile8)
        assertTrue(result8.isFailure, "Parsing should have failed but succeeded")
        val result9 = parser.parseMap(mapJsonFile9)
        assertTrue(result9.isFailure, "Parsing should have failed but succeeded")
    }

    @Test
    fun testingIfMainWorks() {
        val mapJsonPath2 = "src/systemtest/resources/example/mandatory_map_jsons/NoHomeAdvantage.json"
        val farmJsonPath = "src/systemtest/resources/example/farms.json"
        val scenarioJsonPath = "src/systemtest/resources/example/scenario.json"

        val args = arrayOf(
            "--map", mapJsonPath2,
            "--farms", farmJsonPath,
            "--scenario", scenarioJsonPath,
            "--start_year_tick", "10",
            "--max_ticks", "15",
            "--log_level", "DEBUG",
            "--out", "stdout"
        )

        val oldOut = System.out
        val outBuf = java.io.ByteArrayOutputStream()
        System.setOut(java.io.PrintStream(outBuf))
        try {
            main(args) // should return before Simulation is created
        } finally {
            System.setOut(oldOut)
        }

        val out = outBuf.toString()
        // Adjust to whatever your Logger prints on invalid files:
        assertTrue(out.contains("invalid"), "Expected an 'invalid' log line, got:\n$out")
    }
}
