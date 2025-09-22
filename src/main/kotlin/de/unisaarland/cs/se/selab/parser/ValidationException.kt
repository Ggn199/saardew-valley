package de.unisaarland.cs.se.selab.parser

/**
 * Thrown when an object couldn't be validated while parsing.
 */
class ValidationException : Exception {
    constructor(message: String) : super(message)
}
