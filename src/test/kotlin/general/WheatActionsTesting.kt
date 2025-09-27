package general


import de.unisaarland.cs.se.selab.ActionType
import de.unisaarland.cs.se.selab.Constants
import de.unisaarland.cs.se.selab.map.Coordinate
import de.unisaarland.cs.se.selab.map.Plantable
import de.unisaarland.cs.se.selab.map.PlantableState
import de.unisaarland.cs.se.selab.map.TileType
import de.unisaarland.cs.se.selab.plant.FieldPlant
import de.unisaarland.cs.se.selab.plant.FieldPlantType
import org.junit.jupiter.api.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class WheatActionsTesting {

    private fun fieldWithWheat(
        id: Int,
        sowedAtTick: Int? = null
    ): Plantable {
        val wheat = sowedAtTick?.let {
            FieldPlant(FieldPlantType.WHEAT, sowedAtTick = it, lastWeededAt = null)
        }
        return Plantable(
            id = id,
            coordinates = Coordinate(0, 0),
            type = TileType.FIELD,
            ownerId = 1,
            direction = null,
            state = if (wheat == null) PlantableState.EMPTY else PlantableState.GROWING,
            possiblePlantTypes = listOf(FieldPlantType.WHEAT),
            moistureCapacity = 8000,
            plant = wheat
        )
    }

    @Test
    fun sowingWheatAllowedInOctober() {
        val field = fieldWithWheat(1, null)
        val actions = field.getRequiredActions(
            currentTick = 0,
            yearTick = Constants.OCTOBER_FIRST_HALF
        )
        assertTrue(actions.contains(ActionType.SOWING))
    }

    @Test
    fun weedingRequiredThreeTicksAfterSowing() {
        val sowTick = Constants.OCTOBER_FIRST_HALF
        val field = fieldWithWheat(1, sowedAtTick = sowTick)
        val actions = field.getRequiredActions(
            currentTick = sowTick + 3,
            yearTick = Constants.NOVEMBER_SECOND_HALF
        )
        assertTrue(actions.contains(ActionType.WEEDING))
    }

    @Test
    fun weedingRequiredNineTicksAfterSowing() {
        val sowTick = 19
        val field = fieldWithWheat(1, sowedAtTick = sowTick)
        val actions = field.getRequiredActions(
            currentTick = 3,
            yearTick = 4
        )
        assertTrue(actions.contains(ActionType.WEEDING))
    }
}
