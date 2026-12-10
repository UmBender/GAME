package dev.game.core.games.twentyfour

/** The four operations, with the [symbol] shown to the player. */
enum class Operator(
    val symbol: String,
) {
    ADD("+"),
    SUBTRACT("−"),
    MULTIPLY("×"),
    DIVIDE("÷"),
}

/** One move: the cards at [first] and [second] joined by [operator]. */
data class Combination(
    val first: Int,
    val operator: Operator,
    val second: Int,
)

/**
 * [cards] after [combination]: the result takes the place of the first card
 * and the second leaves; `null` on a division by zero. Equal or missing
 * indexes are an error.
 */
fun combine(
    cards: List<Fraction>,
    combination: Combination,
): List<Fraction>? = TODO()
