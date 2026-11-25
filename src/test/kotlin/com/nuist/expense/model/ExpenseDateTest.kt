package com.nuist.expense.model

import com.nuist.expense.error.ValidationException
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import java.time.LocalDate

class ExpenseDateTest {

    private val today = LocalDate.of(2026, 11, 30)

    @Test
    fun `parses valid date and derives month key`() {
        val date = ExpenseDate.parse("2026-03-08", today)
        assertEquals("2026-03", date.monthKey())
    }

    @Test
    fun `defaults to today when blank`() {
        assertEquals(today, ExpenseDate.parse(null, today).value)
    }

    @Test
    fun `rejects malformed format`() {
        assertThrows(ValidationException::class.java) {
            ExpenseDate.parse("30-11-2026", today)
        }
    }

    @Test
    fun `rejects future date`() {
        assertThrows(ValidationException::class.java) {
            ExpenseDate.parse("2026-12-01", today)
        }
    }
}
