package com.nuist.expense.cli

import com.nuist.expense.error.CliException
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ArgumentParserTest {

    @Test
    fun `parses key value pairs and positional args`() {
        val parsed = ArgumentParser.parse(arrayOf("add", "--amount", "12", "--description", "Lunch"))
        assertEquals(listOf("add"), parsed.positional)
        assertEquals("12", parsed.options["amount"])
        assertEquals("Lunch", parsed.options["description"])
    }

    @Test
    fun `parses equals syntax`() {
        val parsed = ArgumentParser.parse(arrayOf("list", "--month=2026-11"))
        assertEquals("2026-11", parsed.options["month"])
    }

    @Test
    fun `treats trailing option as boolean flag`() {
        val parsed = ArgumentParser.parse(arrayOf("list", "--verbose"))
        assertTrue(parsed.flags.contains("verbose"))
    }

    @Test
    fun `required option throws when missing`() {
        val parsed = ArgumentParser.parse(arrayOf("add"))
        assertThrows(CliException::class.java) { parsed.requiredOption("amount") }
    }
}
