package scenarioparser
import kotlinx.serialization.*
import kotlinx.serialization.json.*

class ScenarioParser {

        fun parse(filePath: String, tilemap:TileMap, farms: List<Farm>): Pair<List<Incident>, CloudHandler> {
        val json = Json { ignoreUnknownKeys = true } // havent been checked
        val jsonString = java.io.File(filePath).readText()
        val scenario = json.decodeFromString<Scenario>(jsonString)

        if (!validateJsonData(scenario)) {
            throw IllegalArgumentException("Invalid JSON data structure")
        }
        val clouds = parseClouds(scenario.clouds, tilemap)
        val cloudHandler = createCloudHandler(clouds, tilemap)
        val incidents = parseIncidents(scenario.incidents, tilemap, farms,  cloudHandler)

            return Pair<List<Incident>, CloudHandler>(incidents, cloudHandler)

    }

    //// missing fields or wrong data types validation method
    private fun validateJsonData(scenario: Scenario): Boolean {
        return validateCloudsData(scenario.clouds) && validateIncidentsData(scenario.incidents)
    }
    private fun validateCloudsData(clouds: List<CloudJson>): Boolean {
        for (cloud in clouds) {
            if (!validateCloudData(cloud)) {
                return false
            }
        }
        return true
    }
    private fun validateCloudData(cloud: CloudJson): Boolean {
        return cloud.id >= 0 &&
               cloud.location >= 0 &&
               (cloud.duration != null && cloud.duration > 0 || cloud.duration == -1) &&
               cloud.amount > 0
    }

    private fun validateIncidentsData(incidents: List<IncidentJson>): Boolean {
        for (incident in incidents) {
            if (!validateIncidentData(incident)) {
                return false
            }
        }
        return true
    }

    private fun validateIncidentData(incident: IncidentJson): Boolean {
        return incident.id >= 0 &&
               incident.tick >= 0 &&
               when (incident) {
                   is CloudCreation -> validateIncidentCloudCreationData(incident)
                   is AnimalAttack -> validateIncidentAnimalAttackData(incident)
                   is BeeHappy -> validateIncidentBeeHappyData(incident)
                   is Drought -> validateIncidentDroughtData(incident)
                   is BrokenMachine -> validateIncidentBrokenMachineData(incident)
                   is CityExpansion -> validateIncidentCityExpansionData(incident)
               }
    }

    private fun validateIncidentCloudCreationData(incident: CloudCreation): Boolean {
        return incident.location >= 0 &&
               incident.radius >= 0 &&
               (incident.duration != null && incident.duration > 0 || incident.duration == -1) &&
               incident.amount > 0
    }
    private fun validateIncidentAnimalAttackData(incident: AnimalAttack): Boolean {
        return incident.location >= 0 &&
               incident.radius >= 0
    }
    private fun validateIncidentBeeHappyData(incident: BeeHappy): Boolean {
        return incident.location >= 0 &&
               incident.radius >= 0 &&
               incident.effect > 0
    }
    private fun validateIncidentDroughtData(incident: Drought): Boolean {
        return incident.location >= 0 &&
               incident.radius >= 0
    }
    private fun validateIncidentBrokenMachineData(incident: BrokenMachine): Boolean {
        return incident.machineid >= 0 &&
                (incident.duration != null && incident.duration > 0 || incident.duration == -1)
    }
    private fun validateIncidentCityExpansionData(incident: CityExpansion): Boolean {
        return incident.location >= 0
    }


    // Cloud related methods
    private fun parseClouds(clouds: List<CloudJson>, tilemap: TileMap): List<Cloud> {
        val cloudList = mutableListOf<Cloud>()
        var maxId: Int = -1
        for (cloudJs in clouds) {
            if (cloudJs.id > maxId) {
                maxId = cloudJs.id
            }
            val cloud = validateAndCreateCloud(cloudJs,maxId, tilemap)
            cloudList.add(cloud)

        }
        if (!validateCloudPlacement(cloudList, tilemap) || !validateUniqueCloudIds(cloudList)) {
            throw IllegalArgumentException("Invalid cloud placement // Single Cloud per tile// No cloud on village tile")
        }
        return cloudList
    }
    private fun validateAndCreateCloud(cloud: CloudJson, maxId: Int, tilemap: TileMap): Cloud {
        if (!validateParametersCloud(cloud, tilemap)) {
            throw IllegalArgumentException("Invalid cloud parameters for cloud id: ${cloud.id}")
        }
        val tileTraversalLeft = 10
        return Cloud(
            id = cloud.id,
            location = cloud.location,
            duration = cloud.duration,
            amount = cloud.amount,
            initialAmount = cloud.amount,
            tileTraversalLeft,
            maxId = maxId
        )
    }
    private fun validateParametersCloud(cloud: CloudJson, tilemap: TileMap): Boolean {
        //Does the tile exist in the map
        return tilemap.getTileById(cloud.location) != null

    }
    private fun validateCloudPlacement(clouds: List<Cloud>, tilemap: TileMap): Boolean {
        // No two clouds on the same tile and no cloud on village tile
        val occupiedTiles = mutableSetOf<Int>()
        for (cloud in clouds) {
            val tile = tilemap.getTileById(cloud.location)
            if (tile == null || tile.type == TileType.VILLAGE || occupiedTiles.contains(cloud.location)) {
                return false
            }
        }
        return true
    }
    private fun validateUniqueCloudIds(clouds: List<Cloud>): Boolean {
        val ids = mutableSetOf<Int>()
        for (cloud in clouds) {
            if (ids.contains(cloud.id)) {
                return false
            }
            ids.add(cloud.id)
        }
        return true
    }
    private fun createCloudHandler(clouds: List<Cloud>, map: TileMap): CloudHandler {
        return CloudHandler(clouds, map)
    }

    // Incident related methods
    private fun parseIncidents(scenario: List<IncidentJson>, tilemap: TileMap, farms: List<Farm>, cloudhandler: CloudHandler ): List<Incident>{
        val incidentList = mutableListOf<Incident>()
        for (incidentJs in scenario) {
            val incident = validateAndCreateIncident(incidentJs, tilemap, farms, cloudhandler)
            incidentList.add(incident)
        }

        if (!validateUniqueIncidentIds(incidentList) || !validateNotTwoCloudsCreationAtSameTickAndTile(incidentList)) {
            throw IllegalArgumentException("Invalid incident configuration: Duplicate IDs or conflicting CloudCreations")
        }
        return incidentList
    }

    /* Validation parameters for each incident type
    private fun validateParametersIncident(incident: IncidentJson): Boolean {}
    private fun validateParametersCloudCreation(incident: CloudCreation): Boolean {}
    private fun validateParametersAnimalAttack(incident: AnimalAttack): Boolean {}
    private fun validateParametersBeeHappy(incident: BeeHappy): Boolean {}
    private fun validateParametersDrought(incident: Drought): Boolean {}
    private fun validateParametersBrokenMachine(incident: BrokenMachine): Boolean {}
    private fun validateParametersCityExpansion(incident: CityExpansion): Boolean {}
    */

    // Factory method to validate and create specific incident types
    private fun validateAndCreateIncident(incident: IncidentJson, tilemap: TileMap, farms: List<Farm>, cloudhandler: CloudHandler): Incident {
        return when (incident) {
            is CloudCreation -> validateAndCreateCloudCreation(incident, tilemap, cloudhandler)
            is AnimalAttack -> validateAndCreateAnimalAttack(incident, tilemap)
            is BeeHappy -> validateAndCreateBeeHappy(incident, tilemap)
            is Drought -> validateAndCreateDrought(incident, tilemap)
            is BrokenMachine -> validateAndCreateBrokenMachine(incident, farms)
            is CityExpansion -> validateAndCreateCityExpansion(incident, tilemap)
        }
    }

    //CloudCreation
    private fun validateAndCreateCloudCreation(incident: CloudCreation, tilemap: TileMap, cloudhandler: CloudHandler): CloudCreationIncident {
        if (!validateAtLeastOneTileNotVillage(incident, tilemap)) {
            throw IllegalArgumentException("CloudCreation incident id: ${incident.id} has no valid tiles to create cloud")
        }
        //Get a list of tiles in the radius
        val tilesInRadius: List<Int> = tilemap.getTileIdsInRadius(incident.location, incident.radius)
        return CloudCreationIncident(
            id = incident.id,
            tick = incident.tick,
            cloudHandler = cloudhandler,
            tilesInRadius = tilesInRadius,
            amount = incident.amount,
            duration = incident.duration
        )
    }
    private fun validateAtLeastOneTileNotVillage(incident: CloudCreation, tilemap: TileMap): Boolean {
        val tilesInRadius: List<Int> = tilemap.getTileIdsInRadius(incident.location, incident.radius)
        for (id in tilesInRadius) {
            if (tilemap.getTileById(id).type != TileType.VILLAGE) {
                return true
            }
        }
        return false
    }

    //Animal Attack
    private fun validateAndCreateAnimalAttack(incident: AnimalAttack, tilemap: TileMap): AnimalAttackIncident {
        if (!validateForestTileConstraint(incident, tilemap)) {
            throw IllegalArgumentException("AnimalAttack incident id: ${incident.id} has no forest tiles in radius")
        }
        // At least one of the impacted tiles must be a forest tile (include center tile)
        val tilesInRadius: List<Int> = tilemap.getTileIdsInRadius(incident.location, incident.radius)
        return AnimalAttackIncident(
            id = incident.id,
            tick = incident.tick,
            tilesInRadius = tilesInRadius,
        )
    }
    private fun validateForestTileConstraint(incident: AnimalAttack, tilemap: TileMap): Boolean {
        val tilesInRadius: List<Int> = tilemap.getTileIdsInRadius(incident.location, incident.radius)
        for (id in tilesInRadius) {
            if (tilemap.getTileById(id).type == TileType.FOREST) {
                return true
            }
        }
        return false
    }

    // Bee Happy
    private fun validateAndCreateBeeHappy(incident: BeeHappy, tilemap: TileMap ): BeeHappyIncident {
        if (!validateMeadowTileConstraint(incident, tilemap )) {
            throw IllegalArgumentException("BeeHappy incident id: ${incident.id} has no meadow tiles in radius")
        }
        // At least one of the impacted tiles must be a meadow tile (include center tile)
        val tilesInRadius: List<Int> = tilemap.getTileIdsInRadius(incident.location, incident.radius)
        return BeeHappyIncident(
            id = incident.id,
            tick = incident.tick,
            tilesInRadius = tilesInRadius,
            effect = incident.effect
        )
    }
    private fun validateMeadowTileConstraint(incident: BeeHappy, tilemap: TileMap): Boolean {
        val tilesInRadius: List<Int> = tilemap.getTileIdsInRadius(incident.location, incident.radius)
        for (id in tilesInRadius) {
            if (tilemap.getTileById(id).type == TileType.MEADOW) {
                return true
            }
        }
        return false
    }

    // Drought
    private fun validateAndCreateDrought(incident: Drought, tilemap: TileMap ): DroughtIncident {
        if (!validateFieldPlantationTileConstraint(incident, tilemap)) {
            throw IllegalArgumentException("Drought incident id: ${incident.id} has no field or plantation tiles in radius")
        }
        // At least one of the impacted tiles must be a field or plantation tile (include center tile)
        val tilesInRadius: List<Int> = tilemap.getTileIdsInRadius(incident.location, incident.radius)
        return DroughtIncident(
            id = incident.id,
            tick = incident.tick,
            tilesInRadius = tilesInRadius,
        )
    }
    private fun validateFieldPlantationTileConstraint(incident: Drought, tilemap: TileMap): Boolean {
        val tilesInRadius: List<Int> = tilemap.getTileIdsInRadius(incident.location, incident.radius)
        for (id in tilesInRadius) {
            val type = tilemap.getTileById(id).type
            if (type == TileType.FIELD || type == TileType.PLANTATION) {
                return true
            }
        }
        return false
    }

    // Broken Machine
    private fun validateAndCreateBrokenMachine(incident: BrokenMachine,  farms: List<Farm>): BrokenMachineIncident {
        if (!validateMachineIdExists(incident, farms)) {
            throw IllegalArgumentException("BrokenMachine incident id: ${incident.id} references non-existent machine id: ${incident.machineid}")
        }
        //get the machine object from farms
        val machines: List<Machine> = farms.machines
        var machinee: Machine? = null
        val id: Int = incident.machineid
        for (machine in machines) {
            if (machine.id == id) {
                machinee = machine
                break
            }
        }

        return BrokenMachineIncident(
            id = incident.id,
            tick = incident.tick,
            machine = machinee,
            duration = incident.duration
        )
    }
    private fun validateMachineIdExists(incident: BrokenMachine, farms: List<Farm>): Boolean {
        for (farm in farms) {
            for (machine in farm.machines) {
                if (machine.id == incident.machineid) {
                    return true
                }
            }
        }
        return false
    }

    // City Expansion
    private fun validateAndCreateCityExpansion(incident: CityExpansion, tilemap: TileMap): CityExpansionIncident {
        if (!validateAdjacencyConstraint(incident, tilemap)) {
            throw IllegalArgumentException("CityExpansion incident id: ${incident.id} has no adjacent city tiles")
        }
        if (!validateTileTypeConstraint(incident, tilemap)) {
            throw IllegalArgumentException("CityExpansion incident id: ${incident.id} is not expanding into a valid tile type")
        }
        return CityExpansionIncident(
            id = incident.id,
            tick = incident.tick,
            location = incident.location
        )
    }
    private fun validateAdjacencyConstraint(incident: CityExpansion, tilemap: TileMap): Boolean {
        // At least one of the adjacent tiles must be a village tile
        val adjacentTiles: List<Tile> = tilemap.getAdjacentTiles(incident.location)
        for (tile in adjacentTiles) {
            if (tile.type == TileType.VILLAGE) {
                return true
            }
        }
        return false
    }
    private fun validateTileTypeConstraint(incident: CityExpansion, tilemap: TileMap): Boolean {
        //Target tile can only be ROAD or FIELD
        val tile: Tile = tilemap.getTileById(incident.location)
        return tile.type == TileType.ROAD || tile.type == TileType.FIELD
    }



    private fun validateUniqueIncidentIds(incidents: List<Incident>): Boolean {
        val ids = mutableSetOf<Int>()
        for (incident in incidents) {
            if (ids.contains(incident.id)) {
                return false
            }
            ids.add(incident.id)
        }
        return true
    }
    private fun validateNotTwoCloudsCreationAtSameTickAndTile(incidents: List<Incident>): Boolean {
        val cloudCreationMap = mutableMapOf<Pair<Int, Int>, Int>() // (tick, tileId) -> incidentId

        for (incident in incidents) {
            if (incident is CloudCreationIncident) {
                // Check each affected tile for this cloud creation
                for (tileId in incident.tilesInRadius) {
                    val key = Pair(incident.tick, tileId)
                    if (cloudCreationMap.containsKey(key)) {
                        // Found another cloud creation affecting the same tile at the same tick
                        return false
                    }
                    cloudCreationMap[key] = incident.id
                }
            }
        }
        return true
    }

}