package de.unisaarland.cs.se.selab.parser

@Serializable
data class TileDTO(
    val id: Int,
    val coordinates: CoordinateDTO,
    val category: String,
    val farm: Int? = null,
    val airflow: Boolean = false,
    val direction: String? = null,
    val capacity: Int? = null,
    val plant : String? = null,
    val possiblePlants: List<String>? = null,
    val shed: Boolean? = null,
) {
    init {
        require(id >= 0) { "Tile id must be >= 0, got $id" }
        farm?.let { require(it >= 0) { "farm must be >= 0, got $it" } }
        capacity?.let { require(it > 0) { "capacity must be > 0, got $it" } }
    }
}

@Serializable
data class CoordinateDTO(val x: Int, val y: Int)

