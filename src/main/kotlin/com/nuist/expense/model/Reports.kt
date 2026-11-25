package com.nuist.expense.model

/**
 * Aggregated spending for one category inside a reporting period.
 */
data class CategorySummary(
    val category: Category,
    val total: Money,
    val count: Int,
    val budget: Money,
) {
    val overBudget: Boolean get() = total > budget

    val remaining: Money get() = budget - total
}

/**
 * The full report for one month (or every recorded expense when no month is
 * selected). Category totals are kept in a map keyed by [Category], which is
 * one of the non-trivial data structures used for a real purpose.
 */
data class MonthlyReport(
    val monthKey: String?,
    val categoryTotals: Map<Category, CategorySummary>,
    val grandTotal: Money,
    val expenseCount: Int,
) {
    fun sortedSummaries(): List<CategorySummary> =
        categoryTotals.values.sortedByDescending { it.total }
}
