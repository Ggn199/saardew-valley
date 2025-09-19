package scenarioparser

import kotlinx.serialization.*
import kotlinx.serialization.json.*

@Serializable
data class Scenario(
    val clouds: List<CloudJson>,
    val incidents: List<IncidentJson>
)

@Serializable
data class CloudJson(
    val id: Int = -1,    // >= 0
    val location: Int = -1 , // >= 0, the id of tile where the cloud is located
    val duration: Int? = null, // > 0 || == -1,  -1 means infinite duration
    val amount: Int = -1 // > 0, the initial amount of water in the cloud
)

@Serializable
@JsonClassDiscriminator("type")
sealed interface IncidentJson {
    val id: Int
    val tick: Int
}

@Serializable
@SerialName("CLOUD_CREATION")
data class CloudCreation(
    override val id: Int = -1,
    override val tick: Int = -1,
    val location: Int = -1,
    val radius: Int = -1,
    val duration: Int? = null,
    val amount: Int = -1
) : IncidentJson

@Serializable
@SerialName("ANIMAL_ATTACK")
data class AnimalAttack(
    override val id: Int = -1,
    override val tick: Int = -1,
    val location: Int = -1,
    val radius: Int = -1
) : IncidentJson

// ... Define other incident types similarly (BEE_HAPPY, DROUGHT, BROKEN_MACHINE, CITY_EXPANSION)

@Serializable
@SerialName("BEE_HAPPY")
data class BeeHappy(
    override val id: Int = -1,
    override val tick: Int = -1,
    val location: Int = -1,
    val radius: Int = -1,
    val effect: Int = -1
) : IncidentJson

@Serializable
@SerialName("DROUGHT")
data class Drought (
    override val id: Int = -1,
    override val tick: Int = -1,
    val location: Int = -1,
    val radius: Int = -1
) : IncidentJson

@Serializable
@SerialName("BROKEN_MACHINE")
data class BrokenMachine(
    override val id: Int = -1,
    override val tick: Int = -1,
    val machineid : Int = -1,
    val duration: Int? = null
) : IncidentJson

@Serializable
@SerialName("CITY_EXPANSION")
data class CityExpansion(
    override val id: Int = -1,
    override val tick: Int = -1,
    val location: Int = -1
) : IncidentJson

