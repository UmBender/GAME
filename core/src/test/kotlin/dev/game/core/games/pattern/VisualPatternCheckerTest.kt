package dev.game.core.games.pattern

import dev.game.core.game.Outcome
import dev.game.core.grid.Cell
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class VisualPatternCheckerTest {
    private val game = VisualPatternGame()
    private val pattern = setOf(Cell(0, 0), Cell(1, 1), Cell(2, 2))
    private val start = VisualPatternState(side = 3, exposureMillis = 1500, pattern = pattern)

    private fun confirm(painted: Set<Cell>): VisualPatternState {
        val state = painted.fold(start) { state, cell -> game.apply(state, VisualPatternAction.Toggle(cell)) }
        return game.apply(state, VisualPatternAction.Confirm)
    }

    private fun assertLoses(
        painted: Set<Cell>,
        errors: Int,
    ) {
        val review = confirm(painted)
        review.errors shouldBe errors
        game.outcome(review) shouldBe Outcome.Playing

        game.outcome(game.apply(review, VisualPatternAction.Finish)) shouldBe Outcome.Lost
    }

    @Test
    fun `exact set wins on confirm`() {
        val state = confirm(pattern)

        state.errors shouldBe 0
        game.outcome(state) shouldBe Outcome.Won
    }

    @Test
    fun `one extra cell loses with one error`() {
        assertLoses(pattern + Cell(0, 1), errors = 1)
    }

    @Test
    fun `one missing cell loses with one error`() {
        assertLoses(pattern - Cell(1, 1), errors = 1)
    }

    @Test
    fun `swapped cell loses with two errors`() {
        assertLoses(pattern - Cell(1, 1) + Cell(1, 0), errors = 2)
    }

    @Test
    fun `all wrong cells lose with every cell counted`() {
        assertLoses(setOf(Cell(0, 1), Cell(1, 2), Cell(2, 0)), errors = 6)
    }

    @Test
    fun `nothing painted loses`() {
        assertLoses(emptySet(), errors = 3)
    }
}
