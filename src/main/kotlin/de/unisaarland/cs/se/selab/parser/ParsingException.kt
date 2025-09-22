package de.unisaarland.cs.se.selab.parser

/**
 * Thrown when a json file is invalid while parsing.
 */
class ParsingException : Exception {
    constructor(message: String) : super(message)
}
