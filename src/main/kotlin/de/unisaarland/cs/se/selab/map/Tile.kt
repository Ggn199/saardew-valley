package de.unisaarland.cs.se.selab.map

/**
 * Tile represents a tile on the game map.
 */
open class Tile(
  val id: Int,
  val coordinates: Coordinate,
  val type: TileType,
  val ownerId: Int? = null,
  val airflow: Boolean = false,
  val direction: Direction? = null,
  val shed: Boolean = false
)


