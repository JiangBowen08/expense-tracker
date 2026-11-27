package com.nuist.expense.persistence

import com.nuist.expense.error.PersistenceException
import com.nuist.expense.model.Category
import com.nuist.expense.service.AddExpenseCommand
import com.nuist.expense.service.ExpenseService
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Files
import java.nio.file.Path

class FileExpenseRepositoryTest {

    @Test
    fun `persists and reloads expenses across instances`(@TempDir dir: Path) {
        val file = dir.resolve("data.json")
        val first = ExpenseService(FileExpenseRepository(JsonStore(file)))
        first.addExpense(AddExpenseCommand("Lunch", "12.50", "food", "2026-11-30"))

        val second = FileExpenseRepository(JsonStore(file))
        val reloaded = second.findAll()
        assertEquals(1, reloaded.size)
        assertEquals(Category.FOOD, reloaded.single().category)
        assertEquals("12.50", reloaded.single().amount.display())
    }

    @Test
    fun `missing file behaves as empty repository`(@TempDir dir: Path) {
        val repository = FileExpenseRepository(JsonStore(dir.resolve("new.json")))
        assertEquals(emptyList<String>(), repository.findAll().map { it.description })
    }

    @Test
    fun `corrupted file raises persistence exception`(@TempDir dir: Path) {
        val file = dir.resolve("broken.json")
        Files.writeString(file, "{ this is not valid json")
        assertThrows(PersistenceException::class.java) {
            FileExpenseRepository(JsonStore(file))
        }
    }
}
