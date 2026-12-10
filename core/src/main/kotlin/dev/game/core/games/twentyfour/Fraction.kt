package dev.game.core.games.twentyfour

import kotlin.math.abs

/** An exact fraction, always reduced and with a positive [denominator]. */
data class Fraction(
    val numerator: Long,
    val denominator: Long,
) {
    init {
        require(denominator > 0 && gcd(numerator, denominator) == 1L) {
            "$numerator/$denominator is not a reduced fraction"
        }
    }

    val isInteger: Boolean get() = denominator == 1L

    operator fun plus(other: Fraction): Fraction =
        of(numerator * other.denominator + other.numerator * denominator, denominator * other.denominator)

    operator fun minus(other: Fraction): Fraction =
        of(numerator * other.denominator - other.numerator * denominator, denominator * other.denominator)

    operator fun times(other: Fraction): Fraction = of(numerator * other.numerator, denominator * other.denominator)

    /** `this ÷ other`, or `null` when [other] is zero. */
    fun dividedBy(other: Fraction): Fraction? =
        if (other.numerator == 0L) null else of(numerator * other.denominator, denominator * other.numerator)

    /** `8/3`, or `6` when it is an integer. */
    override fun toString(): String = if (isInteger) "$numerator" else "$numerator/$denominator"

    companion object {
        /** [numerator] over [denominator], reduced; a zero denominator is an error. */
        fun of(
            numerator: Long,
            denominator: Long = 1L,
        ): Fraction {
            require(denominator != 0L) { "zero denominator" }
            val divisor = gcd(numerator, denominator) * if (denominator < 0) -1 else 1
            return Fraction(numerator / divisor, denominator / divisor)
        }

        private tailrec fun gcd(
            a: Long,
            b: Long,
        ): Long = if (b == 0L) abs(a) else gcd(b, a % b)
    }
}
