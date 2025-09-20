package de.unisaarland.cs.se.selab.parser

/**
 * Thrown when an object couldn't be validated while parsing.
 */
class ValidationException : Exception {
    var filePath: String? = null
    constructor(cause: Throwable, filePath: String) : super(cause) {
        this.filePath = filePath
    }
    constructor(cause: Throwable) : super(cause)
    constructor(message: String) : super(message)
    constructor() : super()
}
