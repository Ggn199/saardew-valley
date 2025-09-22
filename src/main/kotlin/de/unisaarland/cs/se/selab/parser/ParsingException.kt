package de.unisaarland.cs.se.selab.parser

/**
 * Thrown when a json file is invalid while parsing.
 */
class ParsingException : Exception {
    var filePath: String? = null
    constructor(cause: Throwable, filePath: String) : super(cause) {
        this.filePath = filePath
    }
    constructor(cause: Throwable) : super(cause)
    constructor(message: String) : super(message)
    constructor() : super()
}
