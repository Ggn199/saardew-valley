package de.unisaarland.cs.se.selab.parser.scenarioparser

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonClassDiscriminator

@Serializable
data class Scenario(
    val clouds: List<CloudJson>,
    val incidents: List<IncidentJson>
)

@Serializable
data class CloudJson(
    val id: Int = DEFAULT_ID,    // >= 0
    val location: Int = DEFAULT_LOCATION, // >= 0, the id of tile where the cloud is located
        val duration: Int = DEFAULT_DURATION, // > 0 || == -1,  -1 means infinite duration
        val amount: Int = DEFAULT_AMOUNT // > 0, the initial amount of water in the cloud
        ) {
            companion object {
                const val DEFAULT_ID = -1
                const val DEFAULT_LOCATION = -1
        const val DEFAULT_DURATION = -2
        const val DEFAULT_AMOUNT = -1

    }
}
@OptIn(ExperimentalSerializationApi::class)
@Serializable
@JsonClassDiscriminator("type")
sealed interface IncidentJson {
    val id: Int
    val tick: Int
}

@Serializable
@SerialName("CLOUD_CREATION")
data class CloudCreation(
    override val id: Int = DEFAULT_ID,
    override val tick: Int = DEFAULT_TICK,
    val location: Int = DEFAULT_LOCATION,
    val radius: Int = DEFAULT_RADIUS,
    val duration: Int = DEFAULT_DURATION,
    val amount: Int = DEFAULT_AMOUNT
) : IncidentJson {
    companion object {
        const val DEFAULT_ID = -1
        const val DEFAULT_TICK = -1
        const val DEFAULT_LOCATION = -1
        const val DEFAULT_RADIUS = -1
        const val DEFAULT_DURATION = -2
        const val DEFAULT_AMOUNT = -1
    }
}

@Serializable
@SerialName("ANIMAL_ATTACK")
data class AnimalAttack(
    override val id: Int = DEFAULT_ID,
    override val tick: Int = DEFAULT_TICK,
    val location: Int = DEFAULT_LOCATION,
    val radius: Int = DEFAULT_RADIUS
) : IncidentJson {
    companion object {
        const val DEFAULT_ID = -1
        const val DEFAULT_TICK = -1
        const val DEFAULT_LOCATION = -1
        const val DEFAULT_RADIUS = -1
    }
}

// ... Define other incident types similarly (BEE_HAPPY, DROUGHT, BROKEN_MACHINE, CITY_EXPANSION)

@Serializable
@SerialName("BEE_HAPPY")
data class BeeHappy(
    override val id: Int = DEFAULT_ID,
    override val tick: Int = DEFAULT_TICK,
    val location: Int = DEFAULT_LOCATION,
    val radius: Int = DEFAULT_RADIUS,
    val effect: Int = DEFAULT_EFFECT
) : IncidentJson {
    companion object {
        const val DEFAULT_ID = -1
        const val DEFAULT_TICK = -1
        const val DEFAULT_LOCATION = -1
        const val DEFAULT_RADIUS = -1
        const val DEFAULT_EFFECT = -1
    }
}

@Serializable
@SerialName("DROUGHT")
data class Drought(
    override val id: Int = DEFAULT_ID,
    override val tick: Int = DEFAULT_TICK,
    val location: Int = DEFAULT_LOCATION,
    val radius: Int = DEFAULT_RADIUS
) : IncidentJson {
    companion object {
        const val DEFAULT_ID = -1
        const val DEFAULT_TICK = -1
        const val DEFAULT_LOCATION = -1
        const val DEFAULT_RADIUS = -1
    }
}

@Serializable
@SerialName("BROKEN_MACHINE")
data class BrokenMachine(
    override val id: Int = DEFAULT_ID,
    override val tick: Int = DEFAULT_TICK,
    val machineid: Int = DEFAULT_MACHINE_ID,
    val duration: Int = DEFAULT_DURATION
) : IncidentJson {
    companion object {
        const val DEFAULT_ID = -1
        const val DEFAULT_TICK = -1
        const val DEFAULT_MACHINE_ID = -1
        const val DEFAULT_DURATION = -2
    }
}

@Serializable
@SerialName("CITY_EXPANSION")
data class CityExpansion(
    override val id: Int = DEFAULT_ID,
    override val tick: Int = DEFAULT_TICK,
    val location: Int = DEFAULT_LOCATION
) : IncidentJson {
    companion object {
        const val DEFAULT_ID = -1
        const val DEFAULT_TICK = -1
        const val DEFAULT_LOCATION = -1
    }
}

