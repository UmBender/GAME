package dev.game.core.games.twentyfour

/** An exact fraction, always reduced and with a positive [denominator]. */
data class Fraction(
    val numerator: Long,
    val denominator: Long,
) {
    val isInteger: Boolean get() = TODO()

    operator fun plus(other: Fraction): Fraction = TODO()

    operator fun minus(other: Fraction): Fraction = TODO()

    operator fun times(other: Fraction): Fraction = TODO()

    /** `this ÷ other`, or `null` when [other] is zero. */
    fun dividedBy(other: Fraction): Fraction? = TODO()

    /** `8/3`, or `6` when it is an integer. */
    override fun toString(): String = TODO()

    companion object {
        /** [numerator] over [denominator], reduced; a zero denominator is an error. */
        fun of(
            numerator: Long,
            denominator: Long = 1L,
        ): Fraction = TODO()
    }
}
