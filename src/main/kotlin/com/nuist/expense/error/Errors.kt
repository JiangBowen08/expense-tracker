package com.nuist.expense.error

/**
 * Root type for every failure raised inside the application.
 *
 * The command-line entry point catches this family of exceptions so that a user
 * always receives a readable message and a documented process exit code instead
 * of a raw stack trace.
 */
sealed class ExpenseException(message: String, cause: Throwable? = null) : Exception(message, cause)

/** Raised when a command cannot be parsed or required arguments are missing. */
class CliException(message: String) : ExpenseException(message)

/** Raised when a value supplied by the user fails a business rule. */
class ValidationException(message: String, val field: String? = null) : ExpenseException(message)

/** Raised when an expense id cannot be resolved inside the repository. */
class NotFoundException(message: String) : ExpenseException(message)

/** Raised when the backing file cannot be read or written. */
class PersistenceException(message: String, cause: Throwable? = null) : ExpenseException(message, cause)
