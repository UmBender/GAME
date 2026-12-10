package dev.game.core.games.trios

import dev.game.core.games.trios.TrioColor.BLACK
import dev.game.core.games.trios.TrioColor.BLUE
import dev.game.core.games.trios.TrioColor.ORANGE
import dev.game.core.games.trios.TrioFilling.OUTLINE
import dev.game.core.games.trios.TrioFilling.SOLID
import dev.game.core.games.trios.TrioFilling.STRIPED
import dev.game.core.games.trios.TrioShape.CIRCLE
import dev.game.core.games.trios.TrioShape.SQUARE
import dev.game.core.games.trios.TrioShape.TRIANGLE
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class TrioCheckerTest {
    private fun card(
        shape: TrioShape,
        color: TrioColor,
        count: Int,
        filling: TrioFilling = SOLID,
    ) = TrioCard(shape, color, count, filling)

    private fun check(
        cards: List<TrioCard>,
        expected: Boolean,
    ) {
        val (a, b, c) = cards
        for (order in listOf(listOf(a, b, c), listOf(b, c, a), listOf(c, a, b), listOf(b, a, c))) {
            withClue(order) { TrioChecker.isTrio(order[0], order[1], order[2]) shouldBe expected }
        }
    }

    @Test
    fun `checker accepts all same or all different per attribute`() {
        val trios =
            listOf(
                // three attributes (solid cards): one alike, the others different
                listOf(card(CIRCLE, BLUE, 1), card(CIRCLE, ORANGE, 2), card(CIRCLE, BLACK, 3)),
                listOf(card(CIRCLE, BLUE, 1), card(SQUARE, BLUE, 2), card(TRIANGLE, BLUE, 3)),
                listOf(card(CIRCLE, BLUE, 2), card(SQUARE, ORANGE, 2), card(TRIANGLE, BLACK, 2)),
                // three attributes: all different
                listOf(card(CIRCLE, BLUE, 1), card(SQUARE, ORANGE, 2), card(TRIANGLE, BLACK, 3)),
                // four attributes: filling alike, then filling alone alike
                listOf(
                    card(CIRCLE, BLUE, 1, STRIPED),
                    card(SQUARE, ORANGE, 2, STRIPED),
                    card(TRIANGLE, BLACK, 3, STRIPED),
                ),
                listOf(
                    card(SQUARE, ORANGE, 3, OUTLINE),
                    card(SQUARE, ORANGE, 3, STRIPED),
                    card(SQUARE, ORANGE, 3, SOLID),
                ),
                // four attributes: all different
                listOf(
                    card(CIRCLE, BLUE, 1, OUTLINE),
                    card(SQUARE, ORANGE, 2, STRIPED),
                    card(TRIANGLE, BLACK, 3, SOLID),
                ),
            )

        trios.forEach { check(it, expected = true) }
    }

    @Test
    fun `checker rejects two alike and one different`() {
        val nearMisses =
            listOf(
                // only the shape breaks
                listOf(card(CIRCLE, BLUE, 1), card(CIRCLE, ORANGE, 2), card(SQUARE, BLACK, 3)),
                // only the colour breaks
                listOf(card(CIRCLE, BLUE, 1), card(SQUARE, BLUE, 2), card(TRIANGLE, BLACK, 3)),
                // only the count breaks
                listOf(card(CIRCLE, BLUE, 1), card(SQUARE, ORANGE, 1), card(TRIANGLE, BLACK, 3)),
                // only the filling breaks
                listOf(
                    card(CIRCLE, BLUE, 1, OUTLINE),
                    card(SQUARE, ORANGE, 2, OUTLINE),
                    card(TRIANGLE, BLACK, 3, SOLID),
                ),
            )

        nearMisses.forEach { check(it, expected = false) }
    }
}
