package dev.game.core.games.digitspan

/** Compares a typed answer with the expected digits. */
object DigitSpanChecker {
    /**
     * The first position, from 1, where [typed] differs from [expected]
     * (a missing or extra digit counts at its position), or null when they
     * are equal.
     */
    fun firstError(
        expected: List<Int>,
        typed: List<Int>,
    ): Int? {
        val wrong = expected.indices.firstOrNull { it >= typed.size || typed[it] != expected[it] }
        return when {
            wrong != null -> wrong + 1
            typed.size > expected.size -> expected.size + 1
            else -> null
        }
    }
}
