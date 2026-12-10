package dev.game.core.games.twentyfour

/** Brute force over every order and operation of a round. */
object TwentyFourSolver {
    /**
     * Moves that leave a single 24 from [numbers] using only [operators],
     * or `null` when there are none. With [integersOnly], no move may give
     * a non-integer fraction.
     */
    fun solve(
        numbers: List<Int>,
        operators: Set<Operator> = Operator.entries.toSet(),
        integersOnly: Boolean = false,
    ): List<Combination>? = TODO()

    /** The sum [steps] make of [numbers], with brackets around every inner operation. */
    fun expression(
        numbers: List<Int>,
        steps: List<Combination>,
    ): String = TODO()
}
