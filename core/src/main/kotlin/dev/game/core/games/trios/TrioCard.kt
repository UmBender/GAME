package dev.game.core.games.trios

enum class TrioShape { CIRCLE, SQUARE, TRIANGLE }

enum class TrioColor { BLUE, ORANGE, BLACK }

enum class TrioFilling { OUTLINE, STRIPED, SOLID }

/** A card: [count] (1 to 3) copies of a [shape] in a [color] with a [filling]. */
data class TrioCard(
    val shape: TrioShape,
    val color: TrioColor,
    val count: Int,
    val filling: TrioFilling = TrioFilling.SOLID,
) {
    init {
        require(count in 1..MAX_COUNT) { "count must be in 1..$MAX_COUNT: $count" }
    }

    private companion object {
        const val MAX_COUNT = 3
    }
}
