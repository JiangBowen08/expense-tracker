package com.nuist.expense.persistence

import com.nuist.expense.error.PersistenceException
import com.nuist.expense.model.Category
import com.nuist.expense.model.Expense
import com.nuist.expense.model.ExpenseDate
import com.nuist.expense.model.Money
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate

/**
 * Persistence boundary for expenses.
 *
 * Depending on the implementation, data can live on disk or in memory, which
 * keeps the service layer testable without touching the file system.
 */
interface ExpenseRepository {
    fun findAll(): List<Expense>
    fun findById(id: Long): Expense?
    fun add(expense: Expense): Expense
    fun update(expense: Expense): Expense
    fun delete(id: Long): Boolean
}

/**
 * Repository backed by a [JsonStore].
 *
 * Expenses are indexed in a [LinkedHashMap] keyed by id, giving constant-time
 * lookup while preserving insertion order. The map is the first non-trivial
 * data structure used for a real purpose.
 */
class FileExpenseRepository(private val store: JsonStore) : ExpenseRepository {

    private val index = LinkedHashMap<Long, Expense>()
    private var nextId: Long = 1

    init {
        val dataFile = store.load()
        nextId = dataFile.nextId
        dataFile.expenses.forEach { entity -> index[entity.id] = toDomain(entity) }
    }

    override fun findAll(): List<Expense> = index.values.toList()

    override fun findById(id: Long): Expense? = index[id]

    @Synchronized
    override fun add(expense: Expense): Expense {
        val id = nextId++
        val stored = expense.copy(id = id)
        index[id] = stored
        flush()
        return stored
    }

    @Synchronized
    override fun update(expense: Expense): Expense {
        check(index.containsKey(expense.id)) { "cannot update missing expense ${expense.id}" }
        index[expense.id] = expense
        flush()
        return expense
    }

    @Synchronized
    override fun delete(id: Long): Boolean {
        val removed = index.remove(id) != null
        if (removed) flush()
        return removed
    }

    private fun flush() {
        val dataFile = DataFile(
            nextId = nextId,
            expenses = index.values.map(::toEntity),
        )
        store.save(dataFile)
    }

    private fun toEntity(expense: Expense): ExpenseEntity = ExpenseEntity(
        id = expense.id,
        description = expense.description,
        amount = expense.amount.value.toPlainString(),
        category = expense.category.name,
        date = expense.date.display(),
        note = expense.note,
        createdAt = expense.createdAt.toString(),
    )

    private fun toDomain(entity: ExpenseEntity): Expense = Expense(
        id = entity.id,
        description = entity.description,
        amount = Money.of(BigDecimal(entity.amount)),
        category = runCatching { Category.valueOf(entity.category) }.getOrElse {
            throw PersistenceException("data file contains unknown category '${entity.category}'")
        },
        date = ExpenseDate(LocalDate.parse(entity.date)),
        note = entity.note,
        createdAt = Instant.parse(entity.createdAt),
    )
}

/** Simple in-memory repository used by unit tests. */
class InMemoryExpenseRepository : ExpenseRepository {
    private val index = LinkedHashMap<Long, Expense>()
    private var nextId: Long = 1

    override fun findAll(): List<Expense> = index.values.toList()
    override fun findById(id: Long): Expense? = index[id]

    override fun add(expense: Expense): Expense {
        val id = nextId++
        return expense.copy(id = id).also { index[id] = it }
    }

    override fun update(expense: Expense): Expense =
        expense.also { require(index.containsKey(it.id)); index[it.id] = it }

    override fun delete(id: Long): Boolean = index.remove(id) != null
}
