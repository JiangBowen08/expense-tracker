package com.nuist.expense.service

import com.nuist.expense.error.NotFoundException
import com.nuist.expense.error.ValidationException
import com.nuist.expense.model.Category
import com.nuist.expense.persistence.InMemoryExpenseRepository
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.time.Clock
import java.time.Instant
import java.time.ZoneId

class ExpenseServiceTest {

    private val clock = Clock.fixed(Instant.parse("2026-11-30T10:00:00Z"), ZoneId.of("UTC"))
    private lateinit var service: ExpenseService

    @BeforeEach
    fun setUp() {
        service = ExpenseService(InMemoryExpenseRepository(), clock)
    }

    @Test
    fun `adds an expense and assigns an id`() {
        val expense = service.addExpense(
            AddExpenseCommand("Lunch", "12.50", "food", "2026-11-30"),
        )
        assertEquals(1, expense.id)
        assertEquals(Category.FOOD, expense.category)
        assertEquals("12.50", expense.amount.display())
    }

    @Test
    fun `rejects empty description`() {
        val error = assertThrows(ValidationException::class.java) {
            service.addExpense(AddExpenseCommand("   ", "10", "food"))
        }
        assertEquals("description", error.field)
    }

    @Test
    fun `rejects invalid amount`() {
        assertThrows(ValidationException::class.java) {
            service.addExpense(AddExpenseCommand("Lunch", "-5", "food"))
        }
    }

    @Test
    fun `updates a single field while keeping the rest`() {
        val created = service.addExpense(AddExpenseCommand("Lunch", "12", "food"))
        val updated = service.updateExpense(created.id, UpdateExpenseCommand(amount = "15"))
        assertEquals("15.00", updated.amount.display())
        assertEquals("Lunch", updated.description)
    }

    @Test
    fun `throws when updating missing id`() {
        assertThrows(NotFoundException::class.java) {
            service.updateExpense(99, UpdateExpenseCommand(amount = "1"))
        }
    }

    @Test
    fun `deletes an expense`() {
        val created = service.addExpense(AddExpenseCommand("Lunch", "12", "food"))
        service.deleteExpense(created.id)
        assertThrows(NotFoundException::class.java) { service.getExpense(created.id) }
    }

    @Test
    fun `filters by category and month`() {
        service.addExpense(AddExpenseCommand("Lunch", "12", "food", "2026-11-01"))
        service.addExpense(AddExpenseCommand("Bus", "3", "transport", "2026-11-02"))
        service.addExpense(AddExpenseCommand("Dinner", "20", "food", "2026-10-01"))

        val foodInNovember = service.listExpenses(ExpenseFilter(category = "food", month = "2026-11"))
        assertEquals(1, foodInNovember.size)
        assertEquals("Lunch", foodInNovember.single().description)
    }

    @Test
    fun `builds report aggregating categories and grand total`() {
        service.addExpense(AddExpenseCommand("Lunch", "12", "food"))
        service.addExpense(AddExpenseCommand("Dinner", "8", "food"))
        service.addExpense(AddExpenseCommand("Bus", "3", "transport"))

        val report = service.buildReport()
        assertEquals(3, report.expenseCount)
        assertEquals("23.00", report.grandTotal.display())
        assertEquals(2, report.categoryTotals[Category.FOOD]?.count)
        assertEquals("20.00", report.categoryTotals[Category.FOOD]?.total?.display())
    }

    @Test
    fun `flags over-budget category`() {
        service.addExpense(AddExpenseCommand("Rent", "2500", "housing"))
        val report = service.buildReport()
        val housing = report.categoryTotals.getValue(Category.HOUSING)
        assertTrue(housing.overBudget)
        assertTrue(housing.remaining.display().startsWith("-"))
    }
}
