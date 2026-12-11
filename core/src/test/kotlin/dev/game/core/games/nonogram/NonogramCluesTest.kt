package dev.game.core.games.nonogram

import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

/** A line drawn as text: `#` filled, `x` crossed, `.` empty. */
internal fun line(text: String): List<Mark> =
    text.map {
        when (it) {
            '#' -> Mark.FILLED
            'x' -> Mark.CROSSED
            else -> Mark.EMPTY
        }
    }

class NonogramCluesTest {
    @Test
    fun `clues of a line count its runs`() {
        val table =
            listOf(
                "..##.#" to listOf(2, 1),
                "......" to listOf(0),
                "######" to listOf(6),
                "#....." to listOf(1),
                ".....#" to listOf(1),
                "#.#.#." to listOf(1, 1, 1),
                "##x###" to listOf(2, 3),
                "xxxxxx" to listOf(0),
                "x##x.x" to listOf(2),
            )

        table.forEach { (text, clue) -> (text to NonogramRules.lineClue(line(text))) shouldBe (text to clue) }
    }
}
