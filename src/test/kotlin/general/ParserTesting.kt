package general
//import de.unisaarland.cs.se.selab.Logger
//import de.unisaarland.cs.se.selab.map.TileMap
//import de.unisaarland.cs.se.selab.parser.FarmParser
//import de.unisaarland.cs.se.selab.parser.MapParser
import de.unisaarland.cs.se.selab.parser.Parser
//import java.nio.file.Paths
import kotlin.test.Test
//import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class ParserTesting {
    @Test
    fun testParseMapWithExampleMap() {
        val mapJsonPath = "src/systemtest/resources/example/map.json"
        val farmJsonPath = "src/systemtest/resources/example/farm.json"
        val scenarioJsonPath = "src/systemtest/resources/example/scenario.json"

        val parser = Parser()
        val result = parser.parse(mapJsonPath, farmJsonPath, scenarioJsonPath)
        assertTrue(result.isSuccess, "Parsing failed: ${result.exceptionOrNull()?.message}")

    }


}
