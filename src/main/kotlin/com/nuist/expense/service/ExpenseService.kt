package com.nuist.expense.service

import com.nuist.expense.error.NotFoundException
import com.nuist.expense.error.ValidationException
import com.nuist.expense.model.Category
import com.nuist.expense.model.CategorySummary
import com.nuist.expense.model.Expense
import com.nuist.expense.model.ExpenseDate
import com.nuist.expense.model.Money
import com.nuist.expense.model.MonthlyReport
import com.nuist.expense.persistence.ExpenseRepository
import java.time.Clock
import java.time.Instant

/**
 * Application service holding all business rules.
 *
 * The service owns validation, id resolution and report aggregation while the
 * repository stays focused on storage. A [Clock] is injected so time-based
 * behaviour stays deterministic in tests.
 */
class ExpenseService(
    private val repository: ExpenseRepository,
    private val clock: Clock = Clock.systemDefaultZone(),
) {

    fun addExpense(command: AddExpenseCommand): Expense {
        val expense = Expense(
            id = 0,
            description = validateDescription(command.description),
            amount = Money.parse(command.amount),
            category = Category.resolve(command.category),
            date = ExpenseDate.parse(command.date, clock.instant().atZone(clock.zone).toLocalDate()),
            note = validateNote(command.note),
            createdAt = Instant.now(clock),
        )
        return repository.add(expense)
    }

    fun updateExpense(id: Long, command: UpdateExpenseCommand): Expense {
        val existing = repository.findById(id)
            ?: throw NotFoundException("no expense found with id $id")
        val updated = existing.copy(
            description = command.description?.let(::validateDescription) ?: existing.description,
            amount = command.amount?.let(Money::parse) ?: existing.amount,
            category = command.category?.let(Category::resolve) ?: existing.category,
            date = command.date?.let {
                ExpenseDate.parse(it, clock.instant().atZone(clock.zone).toLocalDate())
            } ?: existing.date,
            note = command.note?.let(::validateNote) ?: existing.note,
        )
        return repository.update(updated)
    }

    fun deleteExpense(id: Long) {
        val removed = repository.delete(id)
        if (!removed) throw NotFoundException("no expense found with id $id")
    }

    fun getExpense(id: Long): Expense =
        repository.findById(id) ?: throw NotFoundException("no expense found with id $id")

    fun listExpenses(filter: ExpenseFilter = ExpenseFilter()): List<Expense> {
        val category = filter.category?.let(Category::resolve)
        validateMonth(filter.month)
        var expenses = repository.findAll().filter { expense ->
            (category == null || expense.category == category) &&
                (filter.month == null || expense.date.monthKey() == filter.month)
        }
        expenses = when (filter.sort) {
            ExpenseFilter.SortOrder.AMOUNT -> expenses.sortedBy { it.amount }
            ExpenseFilter.SortOrder.DATE -> expenses.sortedWith(
                compareBy<Expense> { it.date }.thenBy { it.id },
            )
        }
        return expenses
    }

    /**
     * Builds a report by folding expenses into a map keyed by category.
     */
    fun buildReport(month: String? = null): MonthlyReport {
        validateMonth(month)
        val expenses = repository.findAll()
            .filter { month == null || it.date.monthKey() == month }
        val totals = LinkedHashMap<Category, CategorySummary>()
        for (expense in expenses) {
            val current = totals[expense.category]
            val summary = if (current == null) {
                CategorySummary(
                    category = expense.category,
                    total = expense.amount,
                    count = 1,
                    budget = expense.category.monthlyBudget,
                )
            } else {
                current.copy(total = current.total + expense.amount, count = current.count + 1)
            }
            totals[expense.category] = summary
        }
        val grandTotal = expenses.fold(Money.ZERO) { acc, expense -> acc + expense.amount }
        return MonthlyReport(
            monthKey = month,
            categoryTotals = totals,
            grandTotal = grandTotal,
            expenseCount = expenses.size,
        )
    }

    private fun validateDescription(raw: String): String {
        val description = raw.trim()
        if (description.isEmpty()) {
            throw ValidationException("description must not be empty", "description")
        }
        if (description.length > Expense.MAX_DESCRIPTION_LENGTH) {
            throw ValidationException(
                "description must be at most ${Expense.MAX_DESCRIPTION_LENGTH} characters",
                "description",
            )
        }
        return description
    }

    private fun validateNote(raw: String?): String {
        val note = raw?.trim().orEmpty()
        if (note.length > Expense.MAX_NOTE_LENGTH) {
            throw ValidationException(
                "note must be at most ${Expense.MAX_NOTE_LENGTH} characters",
                "note",
            )
        }
        return note
    }

    private fun validateMonth(month: String?) {
        if (month == null) return
        if (!MONTH_PATTERN.matches(month)) {
            throw ValidationException("month must use yyyy-MM format, got '$month'", "month")
        }
    }

    private companion object {
        val MONTH_PATTERN = Regex("""\d{4}-\d{2}""")
    }
}
