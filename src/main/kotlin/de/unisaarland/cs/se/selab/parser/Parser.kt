package de.unisaarland.cs.se.selab.parser

import de.unisaarland.cs.se.selab.CloudHandler
import de.unisaarland.cs.se.selab.Logger
import de.unisaarland.cs.se.selab.SimulationData
import de.unisaarland.cs.se.selab.farm.Farm
import de.unisaarland.cs.se.selab.incidents.CityExpansionIncident
import de.unisaarland.cs.se.selab.incidents.CloudCreationIncident
import de.unisaarland.cs.se.selab.incidents.DroughtIncident
import de.unisaarland.cs.se.selab.incidents.Incident
import de.unisaarland.cs.se.selab.map.Tile
import de.unisaarland.cs.se.selab.map.TileMap
import de.unisaarland.cs.se.selab.map.TileType
import java.io.File

/** A parser to parse the JSON files and create the simulation objects */
class Parser {
    /**
     * Parses the given JSON files and creates the simulation objects.
     *
     * @param mapJsonFilePath The path to the map JSON file.
     * @param farmJsonFilePath The path to the farm JSON file.
     * @param scenarioJsonFilePath The path to the scenario JSON file.
     */
    fun parse(
        mapJsonFilePath: String,
        farmJsonFilePath: String,
        scenarioJsonFilePath: String
    ): Result<SimulationData> {
        val mapJsonFile = File(mapJsonFilePath).readText()
        val farmJsonFile = File(farmJsonFilePath).readText()
        val scenarioJsonFile = File(scenarioJsonFilePath).readText()

        val tileMap = parseMap(mapJsonFile).getOrElse { e ->
            Logger.logInvalidFile(File(mapJsonFilePath).name)
            return Result.failure(e)
        }
        Logger.logParsedAndValidated(File(mapJsonFilePath).name)

        val farms = parseFarm(tileMap, farmJsonFile).getOrElse { e ->
            Logger.logInvalidFile(File(farmJsonFilePath).name + e)
            return Result.failure(e)
        }
        Logger.logParsedAndValidated(File(farmJsonFilePath).name)

        val (incidents, chandler) = parseScenario(scenarioJsonFile, tileMap, farms).getOrElse { e ->
            Logger.logInvalidFile(File(scenarioJsonFilePath).name)
            return Result.failure(e)
        }
        Logger.logParsedAndValidated(File(scenarioJsonFilePath).name)

        val simData = SimulationData(tileMap, farms, incidents, chandler)

        return Result.success(simData)
    }

    /**
     * Parses the map JSON file and creates the TileMap object.
     */
    private fun parseMap(mapJsonFile: String): Result<TileMap> {
        val mapParser = MapParser()
        val tileMap = mapParser.parseMap(mapJsonFile).getOrElse { e ->
            return Result.failure(e)
        }
        crossValidateMap(tileMap).onFailure { e ->
            return Result.failure(e)
        }
        return Result.success(tileMap)
    }

    /**
     * Parses the farm JSON file and creates the list of Farm objects.
     */
    private fun parseFarm(tileMap: TileMap, farmJsonFile: String): Result<MutableList<Farm>> {
        val farmParser = FarmParser()
        val farms = farmParser.parseFarms(farmJsonFile, tileMap).getOrElse { e ->
            return Result.failure(e)
        }
        crossValidateFarms(tileMap, farms).onFailure { e ->
            return Result.failure(e)
        }
        return Result.success(farms)
    }

    /**
     * Parses the scenario JSON file and creates the list of Incident objects and CloudHandler.
     */
    private fun parseScenario(
        scenarioJsonFile: String,
        tileMap: TileMap,
        farms: MutableList<Farm>
    ): Result<Pair<MutableList<Incident>, CloudHandler>> {
        val scenarioParser = ScenarioParser()
        val (incidents, chandler) = scenarioParser.parseScenario(scenarioJsonFile, tileMap, farms).getOrElse { e ->
            return Result.failure(e)
        }
        crossValidateScenario(tileMap, farms, incidents).onFailure { e ->
            return Result.failure(e)
        }
        return Result.success(Pair(incidents, chandler))
    }

    /** Cross Validation functions **/

    /**
     * Validates the map structure and tile adjacency rules.
     */
    fun crossValidateMap(tileMap: TileMap): Result<Boolean> {
        crossValidationOnTiles(tileMap).onFailure { return Result.failure(it) }
        return Result.success(true)
    }

    /**
     * Validates farmsteads ownership and their references to farms.
     */
    fun crossValidateFarms(tileMap: TileMap, farms: List<Farm>): Result<Boolean> {
        val farmsteads = tileMap.idToTile.values.filter { it.type == TileType.FARMSTEAD }
        checkOwner(farmsteads, farms).onFailure { return Result.failure(it) }
        val fields = tileMap.idToTile.values.filter { it.type == TileType.FIELD }
        checkOwner(fields, farms).onFailure { return Result.failure(it) }
        val plantations = tileMap.idToTile.values.filter { it.type == TileType.PLANTATION }
        checkOwner(plantations, farms).onFailure { return Result.failure(it) }
        return Result.success(true)
    }

    private fun checkOwner(ownedTiles: List<Tile>, farms: List<Farm>): Result<Unit> {
        for (tile in ownedTiles) {
            ValidationException("Tile ${tile.id} does not exist in the map.")
            val ownerId = tile.ownerId ?: return Result.failure(
                ValidationException("Tile ${tile.id} of type ${tile.type} has no owner.")
            )
            val farm = farms.firstOrNull() { it.id == ownerId }
            if (farm == null) {
                return Result.failure(ValidationException("Tile ${tile.id} has invalid owner ID $ownerId."))
            } else {
                val ownedTilesFarm = when (tile.type) {
                    TileType.FARMSTEAD -> {
                        farm.farmsteads
                    }
                    TileType.FIELD -> {
                        farm.fields
                    }
                    else -> {
                        farm.plantations
                    }
                }
                if (ownedTilesFarm.none { it == tile.id }) {
                    return Result.failure(
                        ValidationException("${tile.type} tile ${tile.id} not listed in owner's ${tile.type} tiles")
                    )
                }
            }
        }
        return Result.success(Unit)
    }

    /**
     * Validates scenario, their uniqueness, and their references to map and farms.
     */
    fun crossValidateScenario(tileMap: TileMap, farms: List<Farm>, incidents: List<Incident>): Result<Boolean> {
        val cityExpTickLocationResult = crossValidationCityExpMap(incidents, tileMap).onFailure {
            return Result.failure(it)
        }
        val cityExpTickLocation = cityExpTickLocationResult.getOrNull()?.toMutableMap() ?: return Result.failure(
            ValidationException("Unexpected error in crossValidationCityExpMap.")
        )
        crossValidateCityExpIncidents(cityExpTickLocation, incidents).onFailure { return Result.failure(it) }
        val cityExpansionTileIds = incidents.filterIsInstance<CityExpansionIncident>().map { it.location }.toSet()
        crossValidateCityExpSowingPlans(cityExpansionTileIds, farms).onFailure { return Result.failure(it) }
        return Result.success(true)
    }

    /**
     * Validates adjacency rules for villages and farmsteads.
     */
    fun crossValidationOnTiles(tileMap: TileMap): Result<Boolean> {
        for (tile in tileMap.idToTile.values) {
            if (tile.type == TileType.VILLAGE) {
                val adjacentTiles = tileMap.getAdjacentTiles(tile)
                if (adjacentTiles.any { it.type == TileType.FOREST }) {
                    return Result.failure(
                        ValidationException
                        ("Tile ${tile.id} of type ${tile.type} has invalid adjacent tile type.")
                    )
                }
            } else if (tile.type == TileType.FARMSTEAD) {
                val adjacentTiles = tileMap.getAdjacentTiles(tile)
                if (adjacentTiles.any {
                        (it.type == TileType.FIELD || it.type == TileType.PLANTATION) &&
                            it.ownerId != tile.ownerId
                    }
                ) {
                    return Result.failure(
                        ValidationException("Farmsteads must not be adjacent to tiles owned by another farm.")
                    )
                }
            }
        }
        return Result.success(true)
    }

    /**
     * Validates that each CityExpansionIncident is adjacent to at least one village
     * or a previously expanded city tile.
     * Also builds a map of tick to location for further validations.
     */
    fun crossValidationCityExpMap(
        incidents: List<Incident>,
        tileMap: TileMap
    ): Result<MutableMap<Int, MutableList<Pair<Int, Int>>>> {
        val cityExps = incidents.filterIsInstance<CityExpansionIncident>().sortedWith(
            compareBy<CityExpansionIncident> { it.tick }.thenBy { it.id }
        )
        val tickIdLocation = mutableMapOf<Int, MutableList<Pair<Int, Int>>>()

        for (cityExp in cityExps) {
            val tick = cityExp.tick
            val tile = tileMap.getTileById(cityExp.location) ?: return Result.failure(
                ValidationException("CityExpansionIncident ${cityExp.id} references invalid tile ID.")
            )
            if (cityExp.location in tickIdLocation.values.flatten().map { it.second }) {
                return Result.failure(
                    ValidationException("Multiple CityExpansionIncidents expand to the same tile ${cityExp.location}.")
                )
            }
            // Check that expanding to VILLAGE won't violate adjacency rules
            val neighbourTiles = tileMap.getAdjacentTiles(tile)
            if (neighbourTiles.any { it.type == TileType.FOREST }) {
                return Result.failure(
                    ValidationException(
                        "CityExpansionIncident ${cityExp.id}" +
                            " would create a VILLAGE adjacent to " +
                            "FOREST," + " violating adjacency rules."
                    )
                )
            }

            if (neighbourTiles.none { it.type == TileType.VILLAGE }) {
                val expandedTiles = tickIdLocation.values.flatten().map { it.second }
                if (neighbourTiles.none { it.id in expandedTiles }) {
                    return Result.failure(
                        ValidationException(
                            "CityExpansionIncident ${cityExp.id} is not adjacent to a village or previous expansion."
                        )
                    )
                }
            }
            tickIdLocation.computeIfAbsent(tick) { mutableListOf() }
                .add(Pair(cityExp.id, cityExp.location))
        }
        return Result.success(tickIdLocation)
    }

    /**
     * Validates that at the time of incident not all tiles in a drought
     * or cloud creation incident are affected by city expansion incidents.
     */
    fun crossValidateCityExpIncidents(
        cityExpTickLocation: MutableMap<Int, MutableList<Pair<Int, Int>>>,
        incidents: List<Incident>
    ): Result<Boolean> {
        for (incident in incidents) {
            val incidentTick = incident.tick
            val cityExpLocationsUpToIncident = cityExpTickLocation
                .flatMap { (tick, expansions) ->
                    expansions.filter { (expId, _) ->
                        tick < incidentTick || (tick == incidentTick && expId < incident.id)
                    }
                }
                .map { it.second }
                .toSet()
            if (incident is CloudCreationIncident) {
                if (incident.tileIdsInRadius.all { it in cityExpLocationsUpToIncident }) {
                    return Result.failure(
                        ValidationException(
                            "CloudCreationIncident ${incident.id} at tick $incidentTick " +
                                "is fully affected by CityExpansion."
                        )
                    )
                }
            } else if (incident is DroughtIncident) {
                if (incident.tileIdsInRadius.all { it in cityExpLocationsUpToIncident }) {
                    return Result.failure(
                        ValidationException(
                            "DroughtIncident ${incident.id} at tick $incidentTick is fully affected by CityExpansion."
                        )
                    )
                }
            }
        }
        return Result.success(true)
    }

    /**
     * Validates that incidents referencing sowing plans do so correctly.
     * Fails if a sowing plan's fields are all affected by CityExpansionIncidents.
     */
    fun crossValidateCityExpSowingPlans(cityExpTiles: Set<Int>, farms: List<Farm>): Result<Boolean> {
        for (farm in farms) {
            for (sowingPlan in farm.sowingPlans) {
                if (sowingPlan.fields.all { it in cityExpTiles }) {
                    return Result.failure(
                        ValidationException(
                            "SowingPlan ${sowingPlan.id} in farm ${farm.id} is " +
                                "fully affected by CityExpansion (all its tiles are affected)."
                        )
                    )
                }
            }
        }
        return Result.success(true)
    }
}
