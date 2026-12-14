package dev.game.core.games.skyscrapers

import dev.game.core.grid.Grid
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class SkyscrapersRulesTest {
    private fun grid(vararg rows: String): Grid<Int?> =
        Grid.fromRows(rows.map { row -> row.map { it.digitToIntOrNull() } })

    @Test
    fun `visible count matches strict running maximums`() {
        val cases =
            listOf(
                listOf(1, 2, 3, 4) to 4,
                listOf(4, 1, 2, 3) to 1,
                listOf(2, 4, 1, 3) to 2,
                listOf(3, 1, 4, 2) to 2,
                listOf(4, 3, 2, 1) to 1,
                listOf(1, 3, 2, 4) to 3,
                emptyList<Int>() to 0,
            )

        cases.forEach { (heights, expected) ->
            withClue(heights.toString()) {
                SkyscrapersRules.visibleCount(heights) shouldBe expected
            }
        }
    }

    @Test
    fun `clue status reports open satisfied and violated`() {
        val partial = grid("123.", "....", "....", "....")
        val full = grid("1234", "2143", "3412", "4321")

        SkyscrapersRules.clueStatus(partial, ClueSide.LEFT, 0, 4) shouldBe ClueStatus.OPEN
        SkyscrapersRules.clueStatus(full, ClueSide.LEFT, 0, 4) shouldBe ClueStatus.SATISFIED
        SkyscrapersRules.clueStatus(full, ClueSide.RIGHT, 0, 2) shouldBe ClueStatus.VIOLATED
        SkyscrapersRules.clueStatus(full, ClueSide.TOP, 0, 4) shouldBe ClueStatus.SATISFIED
        SkyscrapersRules.clueStatus(full, ClueSide.BOTTOM, 0, 1) shouldBe ClueStatus.SATISFIED
    }
}
