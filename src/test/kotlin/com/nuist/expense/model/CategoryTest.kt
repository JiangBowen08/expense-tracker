package com.nuist.expense.model

import com.nuist.expense.error.ValidationException
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test

class CategoryTest {

    @Test
    fun `resolves enum name case-insensitively`() {
        assertEquals(Category.FOOD, Category.resolve("food"))
    }

    @Test
    fun `resolves display name with spaces`() {
        assertEquals(Category.OTHER, Category.resolve("other"))
    }

    @Test
    fun `throws on unknown category`() {
        assertThrows(ValidationException::class.java) { Category.resolve("rockets") }
    }
}
