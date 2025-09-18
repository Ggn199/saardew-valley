package de.unisaarland.cs.se.selab.classes

public final data class Tile(
  public final  val id: Int,
  public final  val type: TileType,
  public final  val coordinates: Coordinate,
  public final  val direction: Direction? = null,
  public final  val airflow: Boolean = false,
  public final  val ownerId: Int? = null,
  public final  val shed: Boolean = false
)
