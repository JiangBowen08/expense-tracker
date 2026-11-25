package com.nuist.expense.model

import java.time.Instant

/**
 * A single recorded expense.
 *
 * The model is immutable; every edit produces a new copy so that the
 * repository can replace the stored instance atomically. All monetary and
 * calendar values use dedicated value types instead of raw primitives.
 */
data class Expense(
    val id: Long,
    val description: String,
    val amount: Money,
    val category: Category,
    val date: ExpenseDate,
    val note: String = "",
    val createdAt: Instant,
) {
    companion object {
        const val MAX_DESCRIPTION_LENGTH = 80
        const val MAX_NOTE_LENGTH = 200
    }
}
