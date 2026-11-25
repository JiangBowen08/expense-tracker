package com.nuist.expense.model

import com.nuist.expense.error.ValidationException
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource

class MoneyTest {

    @Test
    fun `parses a positive amount and normalises scale`() {
        val money = Money.parse("12.5")
        assertEquals("12.50", money.display())
    }

    @Test
    fun `adds two amounts exactly`() {
        val sum = Money.parse("10.10") + Money.parse("20.20")
        assertEquals("30.30", sum.display())
    }

    @Test
    fun `compares amounts`() {
        assertTrue(Money.parse("5") < Money.parse("6"))
        assertFalse(Money.parse("6") < Money.parse("6"))
    }

    @ParameterizedTest
    @ValueSource(strings = ["0", "-1", "-0.01", "abc", "12.345", "1,000"])
    fun `rejects invalid input`(raw: String) {
        assertThrows(ValidationException::class.java) { Money.parse(raw) }
    }
}
