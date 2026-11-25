package com.nuist.expense.model

import com.nuist.expense.error.ValidationException
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

/**
 * A calendar date on which an expense happened.
 *
 * The wrapper enforces the ISO yyyy-MM-dd format and rejects future dates so
 * that invalid values cannot reach the repository. It also provides the
 * year-month key used to group monthly reports.
 */
@JvmInline
value class ExpenseDate(val value: LocalDate) : Comparable<ExpenseDate> {

    fun monthKey(): String = value.format(MONTH_FORMATTER)

    override fun compareTo(other: ExpenseDate): Int = value.compareTo(other.value)

    fun display(): String = value.format(ISO_FORMATTER)

    companion object {
        private val ISO_FORMATTER: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE
        private val MONTH_FORMATTER: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM")

        /** Parses a date, defaulting to today when the user supplies no value. */
        fun parse(raw: String?, today: LocalDate = LocalDate.now()): ExpenseDate {
            if (raw.isNullOrBlank()) return ExpenseDate(today)
            val date = try {
                LocalDate.parse(raw.trim(), ISO_FORMATTER)
            } catch (e: DateTimeParseException) {
                throw ValidationException("date must use yyyy-MM-dd format, got '$raw'", "date")
            }
            if (date.isAfter(today)) {
                throw ValidationException("date cannot be in the future, got '$raw'", "date")
            }
            return ExpenseDate(date)
        }
    }
}
