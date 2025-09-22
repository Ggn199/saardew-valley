package de.unisaarland.cs.se.selab.plant

const val DEFAULT_SUNLIGHT_PENALTY = 0.9
const val DEFAULT_MOISTURE_PENALTY_GRAMS = -50

/**
 * Interface for plant types
 */
interface PlantType {
    val harvestingWindow: List<Int>
    val minMoisture: Int
    val maxSunlight: Int
    val initialHarvestEstimate: Double
    val harvestPenalties: List<Double>
    val sunlightPenalty: Double
        get() = DEFAULT_SUNLIGHT_PENALTY
    val moisturePenaltyInGrams: Int
        get() = DEFAULT_MOISTURE_PENALTY_GRAMS
    val animalAttackPenalty: Double
}
