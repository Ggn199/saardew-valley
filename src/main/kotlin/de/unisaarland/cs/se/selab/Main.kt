package de.unisaarland.cs.se.selab

import de.unisaarland.cs.se.selab.parser.Parser
import java.io.File

const val ZERO = 0
const val FIRST = 1
const val SECOND = 2
const val THIRD = 3
const val FOURTH = 4
const val FIFTH = 5
const val SIXTH = 6
const val STDOUT = "stdout"
const val MIN_YEAR_TICKS = 1
const val MAX_YEAR_TICKS = 24
const val UPPER_BOUND = 1000
const val MAP = "--map"
const val FARMS = "--farms"
const val SCENARIO = "--scenario"
const val MAX_TICKS = "--max_ticks"
const val START_YEAR_TICK = "--start_year_tick"
const val LOG_LEVEL = "--log_level"
const val OUT = "--out"
const val HELP = "--help"

private val VALID_FLAGS = setOf(MAP, FARMS, SCENARIO, START_YEAR_TICK, MAX_TICKS, LOG_LEVEL, OUT, HELP)
private val REQUIRED_FLAGS = listOf(MAP, FARMS, SCENARIO, MAX_TICKS, LOG_LEVEL)
private val LOG_LEVELS = setOf("DEBUG", "INFO", "IMPORTANT")

/**
Main Function
 **/
fun main(args: Array<String>) {
    if (!validateArgs(args)) {
        println("Arguments are invalid.")
        return
    }

    createLogger(args[FIFTH], args.getOrElse(SIXTH) { STDOUT })
    val (simData, chandler) = startParsing(args[ZERO], args[FIRST], args[SECOND]).getOrElse { _ ->
        return
    }
    // create the simulation
    val simulation = Simulation(simData, args[FOURTH].toInt(), args.getOrElse(THIRD) { "1" }.toInt())
    simulation.run()
}

private fun createLogger(logLevelStr: String, out: String) {
    val level = when (logLevelStr.uppercase()) {
        "DEBUG" -> LogLevel.DEBUG
        "INFO" -> LogLevel.INFO
        "IMPORTANT" -> LogLevel.IMPORTANT
        else -> error("Invalid --log_level: $logLevelStr")
    }
    Logger.configure(level, out) // out is "stdout" or a file path
}

private fun startParsing(
    mapJsonFile: String,
    farmJsonFile: String,
    scenarioJsonFile: String
): Result<Pair<SimulationData, CloudHandler>> {
    val parser = Parser()
    return parser.parse(mapJsonFile, farmJsonFile, scenarioJsonFile)
}

/** Validation **/
private fun validateArgs(args: Array<String>): Boolean {
    val parse = parseArgs(args)
    if (parse.helpRequested) {
        printUsage()
        return false // early exit allowed
    }

    val errors = mutableListOf<String>()
    errors += parse.errors
    val m = parse.map

    errors += checkRequired(m)
    errors += checkMaxTicks(m)
    errors += checkStartYearTick(m)
    errors += checkLogLevel(m)
    errors += checkInputFiles(m)
    errors += checkOutPath(m)

    if (errors.isNotEmpty()) {
        errors.forEach { println("[IMPORTANT] Initialization Info: $it") }
        return false
    }
    return true
}

/** Helpers **/

private data class ParseResult(
    val map: Map<String, String>,
    val errors: List<String>,
    val helpRequested: Boolean
)

private fun parseArgs(args: Array<String>): ParseResult {
    val map = mutableMapOf<String, String>()
    val errors = mutableListOf<String>()
    var i = 0
    var help = false

    while (i < args.size) {
        val flag = args[i]

        when {
            flag == HELP -> {
                help = true
                i++
            }

            flag !in VALID_FLAGS -> {
                errors += "Unknown flag $flag"
                i++
            }

            i + 1 >= args.size -> {
                errors += "Missing value for $flag"
                i = args.size
            }

            else -> {
                map[flag] = args[i + 1]
                i += 2
            }
        }
    }

    return ParseResult(map, errors, help)
}

private fun checkRequired(m: Map<String, String>): List<String> {
    val errs = mutableListOf<String>()
    REQUIRED_FLAGS.forEach { if (it !in m) errs += "Missing required argument $it" }
    return errs
}

private fun checkMaxTicks(m: Map<String, String>): List<String> {
    val v = m[MAX_TICKS]?.toIntOrNull()
    return if (v == null || v !in 1..UPPER_BOUND) listOf("max_ticks is invalid.") else emptyList()
}

private fun checkStartYearTick(m: Map<String, String>): List<String> {
    val v = m[START_YEAR_TICK]?.toIntOrNull() ?: 1
    return if (v !in MIN_YEAR_TICKS..MAX_YEAR_TICKS) listOf("start_year_tick is invalid.") else emptyList()
}

private fun checkLogLevel(m: Map<String, String>): List<String> {
    val level = m[LOG_LEVEL]?.uppercase()
    return if (level !in LOG_LEVELS) listOf("log_level is invalid.") else emptyList()
}

private fun checkInputFiles(m: Map<String, String>): List<String> {
    val errs = mutableListOf<String>()
    listOf(MAP, FARMS, SCENARIO).forEach { flag ->
        m[flag]?.let { path ->
            val f = File(path)
            if (!f.exists() || !f.isFile || !f.canRead()) errs += "$path is invalid."
        }
    }
    return errs
}

private fun checkOutPath(m: Map<String, String>): List<String> {
    val outPath = m[OUT] ?: STDOUT
    if (outPath == STDOUT) return emptyList()

    return try {
        val f = File(outPath)
        f.parentFile?.mkdirs()
        if (!f.exists()) f.createNewFile()
        if (!f.canWrite()) listOf("output path $outPath is invalid.") else emptyList()
    } catch (_: Exception) {
        listOf("output path $outPath is invalid.")
    }
}

private fun printUsage() {
    println(
        """
        Usage:
          $MAP <path>           Path to map JSON (required)
          $FARMS <path>         Path to farms JSON (required)
          $SCENARIO <path>      Path to scenario JSON (required)
          $MAX_TICKS <int>      Maximum ticks (1–$UPPER_BOUND, required)
          $LOG_LEVEL <level>    DEBUG | INFO | IMPORTANT (required)
          $START_YEAR_TICK <1–24> Start tick within year (default 1)
          $OUT <path|stdout>    Output file path (default stdout)
          $HELP                 Show this help
        """.trimIndent()
    )
}
