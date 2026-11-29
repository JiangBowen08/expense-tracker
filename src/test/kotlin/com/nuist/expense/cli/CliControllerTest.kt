package com.nuist.expense.cli

import com.nuist.expense.persistence.InMemoryExpenseRepository
import com.nuist.expense.service.ExpenseService
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class CliControllerTest {

    private val output = mutableListOf<String>()
    private val errors = mutableListOf<String>()
    private val controller = CliController(
        service = ExpenseService(InMemoryExpenseRepository()),
        out = Printer { output.add(it) },
        err = Printer { errors.add(it) },
    )

    @Test
    fun `add then list returns success and prints the expense`() {
        val addCode = controller.run(
            arrayOf("add", "--description", "Lunch", "--amount", "12", "--category", "food"),
        )
        assertEquals(CliController.EXIT_OK, addCode)
        assertTrue(output.first().startsWith("Added expense #1"))

        val listCode = controller.run(arrayOf("list"))
        assertEquals(CliController.EXIT_OK, listCode)
        assertTrue(output.any { it.contains("Lunch") })
    }

    @Test
    fun `unknown command returns usage exit code`() {
        val code = controller.run(arrayOf("explode"))
        assertEquals(CliController.EXIT_USAGE, code)
        assertTrue(errors.single().contains("unknown command"))
    }

    @Test
    fun `validation failure returns failure exit code`() {
        val code = controller.run(
            arrayOf("add", "--description", "Lunch", "--amount", "-1", "--category", "food"),
        )
        assertEquals(CliController.EXIT_FAILURE, code)
    }

    @Test
    fun `summary prints grand total`() {
        controller.run(arrayOf("add", "--description", "Lunch", "--amount", "10", "--category", "food"))
        controller.run(arrayOf("summary"))
        assertTrue(output.any { it.contains("Grand total: 10.00") })
    }

    @Test
    fun `help lists available commands`() {
        val code = controller.run(arrayOf("help"))
        assertEquals(CliController.EXIT_OK, code)
        assertTrue(output.any { it.contains("expense-tracker summary") })
    }
}
