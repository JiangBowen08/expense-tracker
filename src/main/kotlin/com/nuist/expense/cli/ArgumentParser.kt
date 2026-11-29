package com.nuist.expense.cli

import com.nuist.expense.error.CliException

/**
 * Result of tokenising a raw command line.
 *
 * @property positional values without a leading option name
 * @property options long options mapped to their value
 * @property flags boolean options present without a value
 */
data class ParsedArguments(
    val positional: List<String>,
    val options: Map<String, String>,
    val flags: Set<String>,
) {
    fun requiredOption(name: String): String =
        options[name] ?: throw CliException("missing required option --$name")

    fun optionalOption(name: String): String? = options[name]
}

/**
 * Parses command-line tokens into a [ParsedArguments].
 *
 * Supported shapes are `--key value`, `--key=value`, boolean flags and bare
 * positional values. Everything is handled without a third-party CLI library
 * so the parsing rules stay explicit and testable.
 */
object ArgumentParser {

    private const val OPTION_PREFIX = "--"

    fun parse(args: Array<String>): ParsedArguments {
        val positional = mutableListOf<String>()
        val options = LinkedHashMap<String, String>()
        val flags = mutableSetOf<String>()
        var index = 0
        while (index < args.size) {
            val token = args[index]
            if (token.startsWith(OPTION_PREFIX)) {
                val body = token.removePrefix(OPTION_PREFIX)
                if (body.isBlank()) throw CliException("option name must not be empty")
                if (body.contains('=')) {
                    val (key, value) = body.split('=', limit = 2)
                    if (key.isBlank()) throw CliException("option name must not be empty")
                    options[key] = value
                } else {
                    val next = args.getOrNull(index + 1)
                    if (next == null || next.startsWith(OPTION_PREFIX)) {
                        flags += body
                    } else {
                        options[body] = next
                        index++
                    }
                }
            } else {
                positional += token
            }
            index++
        }
        return ParsedArguments(positional, options, flags)
    }
}
