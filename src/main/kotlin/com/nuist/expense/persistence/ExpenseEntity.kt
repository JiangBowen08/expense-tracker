package com.nuist.expense.persistence

import kotlinx.serialization.Serializable

/**
 * Storage representation of an expense.
 *
 * The entity uses only primitive, JSON-friendly types so the on-disk format
 * stays stable even if the domain value types evolve. Money is kept as its
 * canonical text form to avoid floating-point drift, and timestamps use ISO
 * strings.
 */
@Serializable
data class ExpenseEntity(
    val id: Long,
    val description: String,
    val amount: String,
    val category: String,
    val date: String,
    val note: String,
    val createdAt: String,
)

/**
 * Root object written to the data file.
 */
@Serializable
data class DataFile(
    val schemaVersion: Int = CURRENT_SCHEMA_VERSION,
    val nextId: Long,
    val expenses: List<ExpenseEntity>,
) {
    companion object {
        const val CURRENT_SCHEMA_VERSION: Int = 1
    }
}
