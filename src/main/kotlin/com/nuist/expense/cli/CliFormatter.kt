package com.nuist.expense.cli

import com.nuist.expense.model.Expense

/**
 * Pure text formatting helpers shared by the controller.
 *
 * Keeping presentation code separate limits the size of the controller and
 * makes the column layout reusable and independently testable.
 */
object CliFormatter {

    private const val ID_WIDTH = 6
    private const val DATE_WIDTH = 12
    private const val CATEGORY_WIDTH = 15
    private const val DESCRIPTION_WIDTH = 30

    /** One-line summary used in add/update confirmations. */
    fun summary(expense: Expense): String =
        "${expense.date.display()} ${expense.category.displayName} " +
            "'${expense.description}' ${expense.amount.display()}"

    /** Fixed-width column row used by list and get. */
    fun row(expense: Expense): String =
        pad(expense.id.toString(), ID_WIDTH) +
            pad(expense.date.display(), DATE_WIDTH) +
            pad(expense.category.displayName, CATEGORY_WIDTH) +
            pad(expense.description.take(DESCRIPTION_WIDTH), DESCRIPTION_WIDTH) +
            expense.amount.display()

    fun pad(value: String, width: Int): String =
        if (value.length >= width) value else value + " ".repeat(width - value.length)
}
