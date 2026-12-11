package dev.game.core.games.twentyfour

/** Brute force over every order and operation of a round. */
object TwentyFourSolver {
    private const val TARGET_VALUE = 24L

    /** What the last card must be. */
    val TARGET = Fraction.of(TARGET_VALUE)

    /**
     * Moves that leave a single 24 from [numbers] using only [operators],
     * or `null` when there are none. With [integersOnly], no move may give
     * a non-integer fraction.
     */
    fun solve(
        numbers: List<Int>,
        operators: Set<Operator> = Operator.entries.toSet(),
        integersOnly: Boolean = false,
    ): List<Combination>? = search(numbers.map { Fraction.of(it.toLong()) }, operators, integersOnly)

    /** The sum [steps] make of [numbers], with brackets around every inner operation. */
    fun expression(
        numbers: List<Int>,
        steps: List<Combination>,
    ): String {
        var terms = numbers.map { it.toString() }
        steps.forEach { (first, operator, second) ->
            val joined = "(${terms[first]} ${operator.symbol} ${terms[second]})"
            terms = terms.mapIndexedNotNull { i, term -> if (i == first) joined else term.takeIf { i != second } }
        }
        return terms.single().removeSurrounding("(", ")")
    }

    private fun search(
        cards: List<Fraction>,
        operators: Set<Operator>,
        integersOnly: Boolean,
    ): List<Combination>? {
        if (cards.size == 1) return emptyList<Combination>().takeIf { cards.single() == TARGET }
        return moves(cards.size, operators).firstNotNullOfOrNull { move ->
            combine(cards, move)
                ?.takeIf { next -> !integersOnly || next.all { it.isInteger } }
                ?.let { search(it, operators, integersOnly) }
                ?.let { listOf(move) + it }
        }
    }

    /** Every move on [size] cards; `+` and `×` in one order only, as the other gives the same. */
    private fun moves(
        size: Int,
        operators: Set<Operator>,
    ): List<Combination> =
        (0 until size).flatMap { first ->
            (0 until size).filter { it != first }.flatMap { second ->
                operators
                    .filter { first < second || it == Operator.SUBTRACT || it == Operator.DIVIDE }
                    .map { Combination(first, it, second) }
            }
        }
}
