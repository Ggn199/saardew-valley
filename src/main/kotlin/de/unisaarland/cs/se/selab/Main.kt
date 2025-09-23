package de.unisaarland.cs.se.selab

import de.unisaarland.cs.se.selab.parser.Parser
import java.io.File

const val FALSE = false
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

/** Main **/
fun main(args: Array<String>) {
    // You said these are already separated:
    val flags: Array<String> = args.filter { it.startsWith("--") }.toTypedArray()
    val values: Array<String> = args.filterNot { it.startsWith("--") }.toTypedArray()

    val parsed = parseArgsSeparated(flags, values)
    if (!validateArgs(parsed)) {
        return
    }

    val m = parsed.map

    createLogger(m.getValue(LOG_LEVEL), m[OUT] ?: STDOUT)

    val (simData, ch) = startParsing(
        m.getValue(MAP),
        m.getValue(FARMS),
        m.getValue(SCENARIO)
    ).getOrElse { return }

    val maxTicks = m.getValue(MAX_TICKS).toInt()
    val startYearTick = m[START_YEAR_TICK]?.toIntOrNull() ?: 1

    // If Simulation needs CloudHandler, pass `ch`; otherwise discard it.
    val simulation = Simulation(simData, maxTicks, startYearTick /*, ch */)
    simulation.run()
}

/** Logger **/
private fun createLogger(logLevelStr: String, out: String) {
    val level = when (logLevelStr.uppercase()) {
        "DEBUG" -> LogLevel.DEBUG
        "INFO" -> LogLevel.INFO
        "IMPORTANT" -> LogLevel.IMPORTANT
        else -> error("Invalid --log_level: $logLevelStr")
    }
    Logger.configure(level, out)
}

/** Parsing entrypoint **/
private fun startParsing(
    mapJsonFile: String,
    farmJsonFile: String,
    scenarioJsonFile: String
): Result<Pair<SimulationData, CloudHandler>> {
    val parser = Parser()
    return parser.parse(mapJsonFile, farmJsonFile, scenarioJsonFile)
}

/** ---------- Validation & Parsing ---------- **/

private data class ParseResult(
    val map: Map<String, String>,
    val errors: List<String>,
    val helpRequested: Boolean
)

/**
 * Build a flag->value map from two arrays:
 *  - flags: ["--map","--farms","--help","--max_ticks",...]
 *  - values: ["/path/map.json","/path/farms.json","15",...]
 *
 * Notes:
 *  - --help consumes NO value.
 *  - Unknown/duplicate flags recorded as errors.
 *  - If a value is missing for a non-help flag, it's an error.
 *  - If leftover values remain, it's an error.
 */
private fun parseArgsSeparated(flags: Array<String>, values: Array<String>): ParseResult {
    val map = mutableMapOf<String, String>()
    val errors = mutableListOf<String>()
    var help = false
    var vi = 0

    for (flag in flags) {
        when {
            flag == HELP -> {
                help = true
                // no value consumed
            }
            flag !in VALID_FLAGS -> {
                errors += "Unknown flag $flag"
            }
            map.containsKey(flag) -> {
                errors += "Duplicate flag $flag"
            }
            else -> {
                if (vi >= values.size) {
                    errors += "Missing value for $flag"
                } else {
                    map[flag] = values[vi]
                    vi += 1
                }
            }
        }
    }
    // Any extra values with no matching flag?
    if (vi < values.size) {
        errors += "Unexpected extra value(s): ${values.drop(vi).joinToString(" ")}"
    }

    return ParseResult(map, errors, help)
}

private fun validateArgs(parse: ParseResult): Boolean {
    if (parse.helpRequested) {
        return printUsage()
    }

    val m = parse.map
    val errors = mutableListOf<String>()
    errors += parse.errors
    errors += checkRequired(m)
    errors += checkMaxTicks(m)
    errors += checkStartYearTick(m)
    errors += checkLogLevel(m)
    errors += checkInputFiles(m)
    errors += checkOutPath(m)

    if (errors.isNotEmpty()) {
        // You can route these through Logger if desired
        errors.forEach { Logger.logInvalidFile(it) }
        return false
    }
    return true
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
        } ?: run {
            errs += "Missing required argument $flag"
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

private fun printUsage(): Boolean {
    // Print usage if you like; returning FALSE keeps current behavior.
    return FALSE
}
