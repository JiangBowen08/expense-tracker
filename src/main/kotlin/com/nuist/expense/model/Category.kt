package com.nuist.expense.model

import com.nuist.expense.error.ValidationException

/**
 * The closed set of spending categories supported by the tracker.
 *
 * Each category carries a default monthly budget used by the summary command
 * to flag overspending. Keeping the list in an enum prevents free-form labels
 * from fragmenting the reports.
 */
enum class Category(val displayName: String, val monthlyBudget: Money) {
    FOOD("Food", Money.parse("1500")),
    TRANSPORT("Transport", Money.parse("400")),
    HOUSING("Housing", Money.parse("2000")),
    ENTERTAINMENT("Entertainment", Money.parse("300")),
    EDUCATION("Education", Money.parse("500")),
    HEALTH("Health", Money.parse("300")),
    SHOPPING("Shopping", Money.parse("600")),
    OTHER("Other", Money.parse("400"));

    companion object {
        /**
         * Resolves a category from user input, accepting either the enum name
         * or the human-readable display name (case-insensitive).
         */
        fun resolve(raw: String): Category {
            val key = raw.trim().replace(' ', '_').uppercase()
            return entries.firstOrNull { it.name == key || it.displayName.uppercase() == key }
                ?: throw ValidationException(
                    "unknown category '$raw'; valid values: ${entries.joinToString { it.displayName }}",
                    "category",
                )
        }
    }
}
