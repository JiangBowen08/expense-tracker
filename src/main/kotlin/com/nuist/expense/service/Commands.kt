package com.nuist.expense.service

/**
 * Raw, already-tokenised input for creating an expense.
 *
 * Values remain strings at this boundary; the service converts and validates
 * them into the domain value types.
 */
data class AddExpenseCommand(
    val description: String,
    val amount: String,
    val category: String,
    val date: String? = null,
    val note: String? = null,
)

/**
 * Partial update; every null field leaves the existing value untouched.
 */
data class UpdateExpenseCommand(
    val description: String? = null,
    val amount: String? = null,
    val category: String? = null,
    val date: String? = null,
    val note: String? = null,
)

/**
 * Filtering and ordering options for the list command.
 */
data class ExpenseFilter(
    val category: String? = null,
    val month: String? = null,
    val sort: SortOrder = SortOrder.DATE,
) {
    enum class SortOrder { DATE, AMOUNT }
}
