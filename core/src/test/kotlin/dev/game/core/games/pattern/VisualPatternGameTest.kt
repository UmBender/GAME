package dev.game.core.games.pattern

import dev.game.core.game.Category
import dev.game.core.grid.Cell
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class VisualPatternGameTest {
    private val game = VisualPatternGame()
    private val start = VisualPatternState(side = 3, exposureMillis = 1500, pattern = setOf(Cell(0, 0), Cell(1, 1)))
    private val toggle = VisualPatternAction.Toggle(Cell(0, 0))

    @Test
    fun `game is a memory game with twelve levels`() {
        game.info.id shouldBe "visual-pattern"
        game.info.name shouldBe "Padrão visual"
        game.info.category shouldBe Category.MEMORY
        game.info.maxLevel shouldBe 12
    }

    @Test
    fun `levels follow the table`() {
        (1..12).map { VisualPatternGame.sideFor(it) } shouldBe listOf(3, 3, 4, 4, 5, 5, 6, 6, 7, 7, 8, 8)
        (1..12).map { VisualPatternGame.cellsFor(it) } shouldBe listOf(3, 4, 5, 6, 9, 11, 14, 16, 20, 24, 28, 32)
        (1..12).map { VisualPatternGame.exposureMillisFor(it) } shouldBe
            listOf<Long>(1500, 1437, 1373, 1310, 1246, 1182, 1119, 1055, 991, 928, 864, 800)
        game.generate(level = 12, seed = 1).initialState.exposureMillis shouldBe 800
        shouldThrow<IllegalArgumentException> { game.generate(level = 13, seed = 1) }
        shouldThrow<IllegalArgumentException> { game.generate(level = 0, seed = 1) }
    }

    @Test
    fun `toggle paints and unpaints a cell`() {
        val painted = game.apply(start, toggle)
        painted.painted shouldBe setOf(Cell(0, 0))

        game.apply(painted, toggle).painted shouldBe emptySet()
    }

    @Test
    fun `actions out of turn are rejected`() {
        shouldThrow<IllegalArgumentException> { game.apply(start, VisualPatternAction.Toggle(Cell(3, 0))) }
        shouldThrow<IllegalArgumentException> { game.apply(start, VisualPatternAction.Finish) }

        val review = game.apply(start, VisualPatternAction.Confirm)
        shouldThrow<IllegalArgumentException> { game.apply(review, toggle) }
        shouldThrow<IllegalArgumentException> { game.apply(review, VisualPatternAction.Confirm) }

        val over = game.apply(review, VisualPatternAction.Finish)
        shouldThrow<IllegalArgumentException> { game.apply(over, VisualPatternAction.Finish) }
    }

    @Test
    fun `record carries size and errors`() {
        val confirmed = game.apply(game.apply(start, toggle), VisualPatternAction.Confirm)

        game.metrics(confirmed) shouldBe mapOf("Lado" to 3, "Células" to 2, "Erros" to 1)
    }
}
