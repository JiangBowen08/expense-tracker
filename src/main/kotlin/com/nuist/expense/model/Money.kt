package com.nuist.expense.model

import com.nuist.expense.error.ValidationException
import java.math.BigDecimal
import java.math.RoundingMode

/**
 * A monetary amount with at most two decimal places.
 *
 * Wrapping [BigDecimal] keeps currency arithmetic exact and centralises the
 * rules that every amount in the system must obey. Instances are immutable and
 * comparable, which lets the CLI sort expenses by amount.
 */
@JvmInline
value class Money(val value: BigDecimal) : Comparable<Money> {

    init {
        require(value.scale() <= MAX_SCALE) { "money can keep at most two decimal places" }
    }

    operator fun plus(other: Money): Money = Money(value.add(other.value))

    operator fun minus(other: Money): Money = Money(value.subtract(other.value))

    override fun compareTo(other: Money): Int = value.compareTo(other.value)

    /** Renders the amount with exactly two decimal places, e.g. 12.50. */
    fun display(): String = value.setScale(MAX_SCALE, RoundingMode.HALF_UP).toPlainString()

    companion object {
        private const val MAX_SCALE = 2

        val ZERO: Money = Money(BigDecimal.ZERO.setScale(MAX_SCALE))

        /**
         * Parses user input into a [Money].
         *
         * @throws ValidationException when the text is not a finite positive
         * number with at most two decimal places.
         */
        fun parse(raw: String): Money {
            val number = raw.trim().toBigDecimalOrNull()
                ?: throw ValidationException("amount must be a valid number, got '$raw'", "amount")
            return Money(validate(number, raw))
        }

        fun of(value: BigDecimal): Money = Money(value.setScale(MAX_SCALE, RoundingMode.HALF_UP))

        private fun validate(number: BigDecimal, raw: String): BigDecimal {
            if (number.signum() <= 0) {
                throw ValidationException("amount must be greater than zero, got '$raw'", "amount")
            }
            if (number.scale() > MAX_SCALE) {
                throw ValidationException("amount can keep at most two decimal places, got '$raw'", "amount")
            }
            return number.setScale(MAX_SCALE, RoundingMode.HALF_UP)
        }
    }
}
