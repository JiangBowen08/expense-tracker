package com.nuist.expense.cli

/**
 * Output sink used by the controller.
 *
 * Abstracting the print target lets unit tests capture output without
 * touching the real console.
 */
fun interface Printer {
    fun println(line: String)
}
