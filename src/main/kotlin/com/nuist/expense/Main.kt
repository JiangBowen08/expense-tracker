package com.nuist.expense

import com.nuist.expense.cli.CliController
import com.nuist.expense.persistence.FileExpenseRepository
import com.nuist.expense.persistence.JsonStore
import com.nuist.expense.service.ExpenseService
import java.nio.file.Path
import kotlin.io.path.Path

/**
 * Process entry point.
 *
 * The data file location follows, in order of precedence:
 * 1. the EXPENSE_TRACKER_FILE environment variable,
 * 2. the --file <path> option,
 * 3. the default ~/.expense-tracker/data.json.
 */
fun main(args: Array<String>) {
    val dataPath = resolveDataPath(args)
    val effectiveArgs = stripFileOption(args)
    val repository = FileExpenseRepository(JsonStore(dataPath))
    val controller = CliController(ExpenseService(repository))
    val exitCode = controller.run(effectiveArgs)
    if (exitCode != 0) kotlin.system.exitProcess(exitCode)
}

private fun resolveDataPath(args: Array<String>): Path {
    System.getenv("EXPENSE_TRACKER_FILE")?.let { return Path(it) }
    val index = args.indexOf("--file")
    if (index >= 0) {
        val value = args.getOrNull(index + 1)
            ?: error("--file requires a path")
        return Path(value)
    }
    val home = System.getProperty("user.home")
    return Path(home, ".expense-tracker", "data.json")
}

private fun stripFileOption(args: Array<String>): Array<String> = buildList {
    var index = 0
    while (index < args.size) {
        if (args[index] == "--file") {
            index += 2
        } else {
            add(args[index])
            index++
        }
    }
}.toTypedArray()
