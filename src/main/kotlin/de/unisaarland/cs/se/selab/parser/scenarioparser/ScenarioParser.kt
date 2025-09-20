package de.unisaarland.cs.se.selab.parser.scenarioparser

import kotlinx.serialization.json.Json
import de.unisaarland.cs.se.selab.map.Tile
import de.unisaarland.cs.se.selab.map.TileMap
import de.unisaarland.cs.se.selab.map.TileType
import de.unisaarland.cs.se.selab.Cloud
import de.unisaarland.cs.se.selab.CloudHandler
import de.unisaarland.cs.se.selab.farm.Farm

import de.unisaarland.cs.se.selab.incidents.CloudCreationIncident
import de.unisaarland.cs.se.selab.incidents.AnimalAttackIncident
import de.unisaarland.cs.se.selab.incidents.BeeHappyIncident
import de.unisaarland.cs.se.selab.incidents.DroughtIncident
import de.unisaarland.cs.se.selab.incidents.BrokenMachineIncident
import de.unisaarland.cs.se.selab.incidents.CityExpansionIncident
import de.unisaarland.cs.se.selab.incidents.Incident


/**
 * * ScenarioParser is responsible for parsing scenario JSON files to create Cloud and Incident objects.
 */
class ScenarioParser {

        /**
         * Contains companion object constants and default values used throughout the class.
         */
        companion object {
            private const val DEFAULT_TILE_TRAVERSAL = 10
        }

        /**
         * Parses the scenario JSON file and creates CloudHandler and Incident objects.
         * @param filePath The path to the scenario JSON file
         * @param tilemap The TileMap object representing the  map
         * @param farms The list of Farm objects
         * @return A Pair containing the list of Incident objects and the CloudHandler
         */
        fun parse(filePath: String, tilemap:TileMap, farms: List<Farm>): Pair<List<Incident>, CloudHandler> {
        val json = Json { ignoreUnknownKeys = true }
        val jsonString = java.io.File(filePath).readText()
        val scenario = json.decodeFromString<Scenario>(jsonString)

            require(validateJsonData(scenario)) { "Invalid JSON data structure" }
        val clouds = parseClouds(scenario.clouds, tilemap)
        val cloudHandler = createCloudHandler(clouds, tilemap)
        val incidents = parseIncidents(scenario.incidents, tilemap, farms,  cloudHandler)

            return Pair(incidents, cloudHandler)

    }

    //// missing fields or wrong data types validation method
    private fun validateJsonData(scenario: Scenario): Boolean {
        return validateCloudsData(scenario.clouds) && validateIncidentsData(scenario.incidents)
    }
    private fun validateCloudsData(clouds: List<CloudJson>): Boolean {
        return clouds.all { cloud ->
            cloud.id >= 0 &&
                    cloud.location >= 0 &&
                    (cloud.duration > 0 || cloud.duration == -1) &&
                    cloud.amount > 0
        }
    }

    private fun validateIncidentsData(incidents: List<IncidentJson>): Boolean {
        return incidents.all { incident ->
            incident.id >= 0 &&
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
    }

    private fun validateIncidentCloudCreationData(incident: CloudCreation): Boolean {
        return incident.location >= 0 &&
               incident.radius >= 0 &&
               ( incident.duration > 0 || incident.duration == -1) &&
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
                ( incident.duration > 0 || incident.duration == -1)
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
        require(validateCloudPlacement(cloudList, tilemap) && validateUniqueCloudIds(cloudList))
        { "Invalid cloud placement: Single Cloud per tile and no cloud on village tile required" }
        return cloudList
    }

    private fun validateAndCreateCloud(cloud: CloudJson, maxId: Int, tilemap: TileMap): Cloud {
        require(tilemap.getTileById(cloud.location) != null) {
            "Invalid cloud parameters: Tile with id ${cloud.location} does not exist in tilemap"
        }

        val tileTraversalLeft = DEFAULT_TILE_TRAVERSAL
        return Cloud(
            cloud.id,
            cloud.location,
            cloud.amount,
            cloud.duration,
            tileTraversalLeft,
            maxId
        )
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
        return CloudHandler(map, clouds)
    }

    // Incident related methods
    private fun parseIncidents(scenario: List<IncidentJson>, tilemap: TileMap, farms: List<Farm>,
                               cloudhandler: CloudHandler ): List<Incident>{
        val incidentList = mutableListOf<Incident>()
        for (incidentJs in scenario) {
            val incident = validateAndCreateIncident(incidentJs, tilemap, farms, cloudhandler)
            incidentList.add(incident)
        }


        require(validateUniqueIncidentIds(incidentList)
                && validateNotTwoCloudsCreationAtSameTickAndTile(incidentList))
        { "Invalid incident configuration: Duplicate IDs or conflicting CloudCreations" }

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
    private fun validateAndCreateIncident(incident: IncidentJson, tilemap: TileMap, farms: List<Farm>,
                                          cloudhandler: CloudHandler): Incident {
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
    private fun validateAndCreateCloudCreation(incident: CloudCreation,
                                               tilemap: TileMap, cloudhandler: CloudHandler): CloudCreationIncident {

        require(validateAtLeastOneTileNotVillage(incident, tilemap))
        { "CloudCreation incident id: ${incident.id} has no valid tiles to create cloud" }
        //Get a list of tiles in the radius
        val tilesInRadius: List<Int> = tilemap.getTileIdsInRadius(incident.location, incident.radius)
        return CloudCreationIncident(
            incident.id,
            incident.tick,
            cloudhandler,
            tilesInRadius,
            incident.amount,
            incident.duration
        )
    }
    private fun validateAtLeastOneTileNotVillage(incident: CloudCreation, tilemap: TileMap): Boolean {
        val tilesInRadius: List<Int> = tilemap.getTileIdsInRadius(incident.location, incident.radius)
        for (id in tilesInRadius) {
            if (tilemap.getTileById(id)?.type != TileType.VILLAGE) {
                return true
            }
        }
        return false
    }

    //Animal Attack
    private fun validateAndCreateAnimalAttack(incident: AnimalAttack,
                                              tilemap: TileMap): AnimalAttackIncident {

        require (validateForestTileConstraint(incident, tilemap))
        { "AnimalAttack incident id: ${incident.id} has no forest tiles in radius" }
        // At least one of the impacted tiles must be a forest tile (include center tile)
        val tilesInRadius: List<Int> = tilemap.getTileIdsInRadius(incident.location, incident.radius)
        return AnimalAttackIncident(
            incident.id,
            incident.tick,
             tilesInRadius,
        )
    }
    private fun validateForestTileConstraint(incident: AnimalAttack, tilemap: TileMap): Boolean {
        val tilesInRadius: List<Int> = tilemap.getTileIdsInRadius(incident.location, incident.radius)
        for (id in tilesInRadius) {
            if (tilemap.getTileById(id)?.type == TileType.FOREST) {
                return true
            }
        }
        return false
    }

    // Bee Happy
    private fun validateAndCreateBeeHappy(incident: BeeHappy, tilemap: TileMap ): BeeHappyIncident {

        require(validateMeadowTileConstraint(incident, tilemap))
        { "BeeHappy incident id: ${incident.id} has no meadow tiles in radius" }
        // At least one of the impacted tiles must be a meadow tile (include center tile)
        val tilesInRadius: List<Int> = tilemap.getTileIdsInRadius(incident.location, incident.radius)
        return BeeHappyIncident(
            incident.id,
            incident.tick,
            tilesInRadius,
            incident.effect
        )
    }
    private fun validateMeadowTileConstraint(incident: BeeHappy, tilemap: TileMap): Boolean {
        val tilesInRadius: List<Int> = tilemap.getTileIdsInRadius(incident.location, incident.radius)
        for (id in tilesInRadius) {
            if (tilemap.getTileById(id)?.type == TileType.MEADOW) {
                return true
            }
        }
        return false
    }

    // Drought
    private fun validateAndCreateDrought(incident: Drought, tilemap: TileMap ): DroughtIncident {

        require(validateFieldPlantationTileConstraint(incident, tilemap))
        { "Drought incident id: ${incident.id} has no field or plantation tiles in radius" }
        // At least one of the impacted tiles must be a field or plantation tile (include center tile)
        val tilesInRadius: List<Int> = tilemap.getTileIdsInRadius(incident.location, incident.radius)
        return DroughtIncident(
            incident.id,
            incident.tick,
            tilesInRadius,
            incident.location
        )
    }
    private fun validateFieldPlantationTileConstraint(incident: Drought, tilemap: TileMap): Boolean {
        val tilesInRadius: List<Int> = tilemap.getTileIdsInRadius(incident.location, incident.radius)
        for (id in tilesInRadius) {
            val type = tilemap.getTileById(id)?.type
            if (type == TileType.FIELD || type == TileType.PLANTATION) {
                return true
            }
        }
        return false
    }

    // Broken Machine
    private fun validateAndCreateBrokenMachine(incident: BrokenMachine, farms: List<Farm>): BrokenMachineIncident {
        require(validateMachineIdExists(incident, farms))
        { "BrokenMachine incident id: ${incident.id} references non-existent machine id: ${incident.machineid}" }

        // Find the machine object from farms
        val machinee = farms.flatMap { it.machines }
            .first { it.id == incident.machineid }

        return BrokenMachineIncident(
            incident.id,
            incident.tick,
            machinee,
            incident.duration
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

        require(validateAdjacencyConstraint(incident, tilemap))
        { "CityExpansion incident id: ${incident.id} has no adjacent city tiles" }

        require(validateTileTypeConstraint(incident, tilemap))
        { "CityExpansion incident id: ${incident.id} is not expanding into a valid tile type" }
        return CityExpansionIncident(
            incident.id,
            incident.tick,
            incident.location
        )
    }
    private fun validateAdjacencyConstraint(incident: CityExpansion, tilemap: TileMap): Boolean {
        // At least one of the adjacent tiles must be a village tile
        val adjacentTiles: List<Int> = tilemap.getTileIdsInRadius(incident.location, 1)
        for (id in adjacentTiles) {
            val tile: Tile = tilemap.getTileById(id) ?: continue
            if (tile.type == TileType.VILLAGE) {
                return true
            }
        }
        return false
    }
    private fun validateTileTypeConstraint(incident: CityExpansion, tilemap: TileMap): Boolean {
        //Target tile can only be ROAD or FIELD
        val tile: Tile? = tilemap.getTileById(incident.location)
        return tile?.type == TileType.ROAD || tile?.type == TileType.FIELD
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

        return incidents
            .filterIsInstance<CloudCreationIncident>()
            .all { incident ->
                incident.tileIdsInRadius.all { tileId ->
                    val key = Pair(incident.tick, tileId)
                    if (cloudCreationMap.containsKey(key)) {
                        false //stops the validation and indicates invalid data
                    } else {
                        cloudCreationMap[key] = incident.id
                        true // allows the validation to continue checking other tiles

                    }
                }
            }
    }
}