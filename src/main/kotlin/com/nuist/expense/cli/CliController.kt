package com.nuist.expense.cli

import com.nuist.expense.error.CliException
import com.nuist.expense.error.ExpenseException
import com.nuist.expense.service.AddExpenseCommand
import com.nuist.expense.service.ExpenseFilter
import com.nuist.expense.service.ExpenseService
import com.nuist.expense.service.UpdateExpenseCommand

/**
 * Translates parsed command lines into service calls and renders the results.
 *
 * The controller keeps no business state; it only maps between the textual
 * command protocol and the application service and decides process exit codes.
 */
class CliController(
    private val service: ExpenseService,
    private val out: Printer = Printer { println(it) },
    private val err: Printer = Printer { System.err.println(it) },
) {

    /**
     * Runs one command and returns the process exit code.
     */
    fun run(args: Array<String>): Int {
        if (args.isEmpty()) {
            err.println("error: no command given; run 'help' for usage")
            return EXIT_USAGE
        }
        return try {
            val parsed = ArgumentParser.parse(args)
            dispatch(parsed)
            EXIT_OK
        } catch (e: CliException) {
            err.println("error: ${e.message}")
            EXIT_USAGE
        } catch (e: ExpenseException) {
            err.println("error: ${e.message}")
            EXIT_FAILURE
        }
    }

    private fun dispatch(parsed: ParsedArguments) {
        val command = parsed.positional.firstOrNull()
            ?: throw CliException("no command given; run 'help' for usage")
        val rest = parsed.positional.drop(1)
        when (command) {
            "add" -> handleAdd(parsed)
            "list" -> handleList(parsed)
            "update" -> handleUpdate(parsed, rest)
            "delete" -> handleDelete(rest)
            "get" -> handleGet(rest)
            "summary" -> handleSummary(parsed)
            "categories" -> handleCategories()
            "version" -> out.println("expense-tracker $APP_VERSION")
            "help", "--help", "-h" -> printHelp()
            else -> throw CliException("unknown command '$command'; run 'help' for usage")
        }
    }

    private fun handleAdd(parsed: ParsedArguments) {
        val addCommand = AddExpenseCommand(
            description = parsed.requiredOption("description"),
            amount = parsed.requiredOption("amount"),
            category = parsed.requiredOption("category"),
            date = parsed.optionalOption("date"),
            note = parsed.optionalOption("note"),
        )
        val expense = service.addExpense(addCommand)
        out.println("Added expense #${expense.id}: ${CliFormatter.summary(expense)}")
    }

    private fun handleList(parsed: ParsedArguments) {
        val sort = when (val raw = parsed.optionalOption("sort")) {
            null, "date" -> ExpenseFilter.SortOrder.DATE
            "amount" -> ExpenseFilter.SortOrder.AMOUNT
            else -> throw CliException("sort must be 'date' or 'amount', got '$raw'")
        }
        val filter = ExpenseFilter(
            category = parsed.optionalOption("category"),
            month = parsed.optionalOption("month"),
            sort = sort,
        )
        val expenses = service.listExpenses(filter)
        if (expenses.isEmpty()) {
            out.println("No expenses recorded.")
            return
        }
        out.println("ID    Date        Category       Description" + " ".repeat(20) + "Amount")
        expenses.forEach { out.println(CliFormatter.row(it)) }
    }

    private fun handleUpdate(parsed: ParsedArguments, rest: List<String>) {
        val id = parseId(rest)
        val updateCommand = UpdateExpenseCommand(
            description = parsed.optionalOption("description"),
            amount = parsed.optionalOption("amount"),
            category = parsed.optionalOption("category"),
            date = parsed.optionalOption("date"),
            note = parsed.optionalOption("note"),
        )
        if (updateCommand == UpdateExpenseCommand()) {
            throw CliException("update requires at least one field option")
        }
        val expense = service.updateExpense(id, updateCommand)
        out.println("Updated expense #${expense.id}: ${CliFormatter.summary(expense)}")
    }

    private fun handleDelete(rest: List<String>) {
        val id = parseId(rest)
        service.deleteExpense(id)
        out.println("Deleted expense #$id")
    }

    private fun handleGet(rest: List<String>) {
        val id = parseId(rest)
        out.println(CliFormatter.row(service.getExpense(id)))
    }

    private fun handleSummary(parsed: ParsedArguments) {
        val month = parsed.optionalOption("month")
        val report = service.buildReport(month)
        out.println("Report for ${report.monthKey ?: "all time"}")
        out.println("Category        Count  Total      Budget     Status")
        report.sortedSummaries().forEach { summary ->
            val status = if (summary.overBudget) "over by ${summary.remaining.display()}" else "within budget"
            out.println(
                buildString {
                    append(CliFormatter.pad(summary.category.displayName, 16))
                    append(CliFormatter.pad(summary.count.toString(), 7))
                    append(CliFormatter.pad(summary.total.display(), 11))
                    append(CliFormatter.pad(summary.budget.display(), 11))
                    append(status)
                },
            )
        }
        out.println("Grand total: ${report.grandTotal.display()} across ${report.expenseCount} expense(s)")
    }

    private fun handleCategories() {
        out.println("Category        Monthly Budget")
        com.nuist.expense.model.Category.entries.forEach { category ->
            out.println("${CliFormatter.pad(category.displayName, 16)}${category.monthlyBudget.display()}")
        }
    }

    private fun printHelp() {
        out.println(
            """
            expense-tracker - personal expense tracking from the command line

            Usage:
              expense-tracker add --description <text> --amount <number> --category <name> [--date yyyy-MM-dd] [--note <text>]
              expense-tracker list [--category <name>] [--month yyyy-MM] [--sort date|amount]
              expense-tracker get <id>
              expense-tracker update <id> [--description <text>] [--amount <number>] [--category <name>] [--date yyyy-MM-dd] [--note <text>]
              expense-tracker delete <id>
              expense-tracker summary [--month yyyy-MM]
              expense-tracker categories
              expense-tracker version
              expense-tracker help
            """.trimIndent(),
        )
    }

    private fun parseId(rest: List<String>): Long {
        val raw = rest.firstOrNull() ?: throw CliException("missing expense id")
        return raw.toLongOrNull() ?: throw CliException("id must be a whole number, got '$raw'")
    }

    companion object {
        const val APP_VERSION = "1.0.0"

        const val EXIT_OK = 0
        const val EXIT_FAILURE = 1
        const val EXIT_USAGE = 2
    }
}
