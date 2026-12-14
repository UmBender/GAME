package dev.game.core.games.skyscrapers

import dev.game.core.grid.Grid
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class SkyscrapersCheckerTest {
    private fun grid(vararg rows: String): Grid<Int?> =
        Grid.fromRows(rows.map { row -> row.map { it.digitToIntOrNull() } })

    private val givens = grid("1...", "....", "....", "....")
    private val clues =
        BorderClues(
            top = listOf(4, null, null, null),
            bottom = List(4) { null },
            left = listOf(4, null, null, null),
            right = List(4) { null },
        )

    @Test
    fun `checker accepts any valid completion`() {
        val completions =
            listOf(
                grid("1234", "2143", "3412", "4321"),
                grid("1234", "2413", "3142", "4321"),
            )

        completions.forEach { SkyscrapersRules.solves(givens, it, clues) shouldBe true }
    }

    @Test
    fun `checker rejects latin and visibility violations`() {
        val valid = grid("1234", "2143", "3412", "4321")

        val badTop = clues.copy(top = listOf(2, null, null, null))
        val badBottom = clues.copy(bottom = listOf(2, null, null, null))
        val badLeft = clues.copy(left = listOf(2, null, null, null))
        val badRight = clues.copy(right = listOf(2, null, null, null))

        SkyscrapersRules.solves(givens, valid, badTop) shouldBe false
        SkyscrapersRules.solves(givens, valid, badBottom) shouldBe false
        SkyscrapersRules.solves(givens, valid, badLeft) shouldBe false
        SkyscrapersRules.solves(givens, valid, badRight) shouldBe false

        SkyscrapersRules.violatedClues(valid, badRight) shouldBe setOf(CluePosition(ClueSide.RIGHT, 0))

        val misses =
            mapOf(
                "repeated in a row" to grid("1232", "2144", "3413", "4321"),
                "repeated in a column" to grid("1234", "2143", "2413", "4321"),
                "incomplete" to grid("1234", "2143", "3412", "432."),
                "given changed" to grid("2134", "1243", "3412", "4321"),
                "digit out of range" to grid("1234", "2143", "3412", "4351"),
            )

        misses.forEach { (miss, values) ->
            withClue(miss) { SkyscrapersRules.solves(givens, values, clues) shouldBe false }
        }
    }
}
