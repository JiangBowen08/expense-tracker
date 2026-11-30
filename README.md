# Expense Tracker

A small command-line application for recording personal expenses, written in
Kotlin and built with Gradle. It keeps an auditable history of spending,
groups records by category and month, and warns when a category runs over its
monthly budget.

## Purpose

The project is the individual assignment for *Software Development Tools*. The
application scope is deliberately modest so that the toolchain — reproducible
builds, automated tests, static analysis, coverage and a documented Git
workflow — stays the centre of the work.

## Requirements

- JDK 25 (a Gradle Java toolchain is configured)
- No external services; data is stored in a local JSON file

## Build

The Gradle wrapper is committed, so a clean clone builds without a local
Gradle installation:

```bash
./gradlew build
```

`build` compiles the sources, runs the JUnit 5 test suite, executes Detekt
static analysis and generates the coverage report.

Other useful tasks:

```bash
./gradlew test          # run tests only
./gradlew detekt        # static analysis only
./gradlew koverXmlReport  # XML coverage report
./gradlew koverHtmlReport # HTML coverage report
```

## Run

After building, use the `run` task or the generated distribution:

```bash
./gradlew run --args="help"
```

The data file defaults to `~/.expense-tracker/data.json`. Override it with the
`EXPENSE_TRACKER_FILE` environment variable or the `--file <path>` option.

### Commands

```bash
# add an expense
expense-tracker add --description "Lunch" --amount 12.50 --category food --date 2026-11-30

# list with filters and ordering
expense-tracker list --category food --month 2026-11 --sort date

# inspect, update and remove
expense-tracker get 1
expense-tracker update 1 --amount 13.20
expense-tracker delete 1

# aggregated report and category budgets
expense-tracker summary --month 2026-11
expense-tracker categories
```

## Architecture

The code is organised in layers with one-way dependencies:

- `model` — immutable domain types. `Money` wraps `BigDecimal` for exact
  currency arithmetic, `ExpenseDate` enforces calendar rules, and `Category`
  is a closed enum carrying a monthly budget.
- `persistence` — a repository boundary. `FileExpenseRepository` keeps an
  indexed `LinkedHashMap<Long, Expense>` and maps domain objects to a
  JSON-friendly entity; `JsonStore` writes atomically through a temp file.
- `service` — `ExpenseService` holds validation, filtering and report
  aggregation, including a `Map<Category, CategorySummary>` fold.
- `cli` — a hand-written argument parser and a controller that maps text
  commands to service calls and defines process exit codes.

Two non-trivial data structures are used for real purposes: the id-indexed
insertion-ordered map in the repository, and the category-keyed aggregation
map in the reporting layer.

## Testing and analysis

- JUnit 5 covers domain value types, the service rules, the parser and the
  controller, including invalid input and error paths.
- Detekt runs as part of every build; the small configuration file documents
  the few rules adjusted for a CLI project.
- Kover produces an XML and HTML coverage report under `build/reports/kover`.

## Reflection

Building the tracker around a fixed toolchain changed how the work was
planned. Each feature started on a short-lived branch and only reached
`main` once the build was green, so broken code never blocked the next task.
Letting the build own tests, analysis and coverage turned quality checks into
a single repeatable command rather than a manual end-of-project scramble, and
the immutable layered model made the invalid-input cases straightforward to
add as ordinary tests.
