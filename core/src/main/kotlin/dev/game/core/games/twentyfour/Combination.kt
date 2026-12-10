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
): List<Fraction>? {
    val (first, operator, second) = combination
    require(first != second && first in cards.indices && second in cards.indices) {
        "cannot combine $combination in $cards"
    }
    val a = cards[first]
    val b = cards[second]
    val result =
        when (operator) {
            Operator.ADD -> a + b
            Operator.SUBTRACT -> a - b
            Operator.MULTIPLY -> a * b
            Operator.DIVIDE -> a.dividedBy(b)
        }
    return result?.let { cards.mapIndexedNotNull { i, card -> if (i == first) it else card.takeIf { i != second } } }
}
