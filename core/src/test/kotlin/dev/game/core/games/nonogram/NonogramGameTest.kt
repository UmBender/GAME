package dev.game.core.games.nonogram

import dev.game.core.game.Category
import dev.game.core.game.Outcome
import dev.game.core.game.resolveOptions
import dev.game.core.grid.Cell
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class NonogramGameTest {
    private val game = NonogramGame()
    private val params = game.generate(level = 1, seed = 2026L)
    private val start = params.initialState

    private fun tap(
        state: NonogramState,
        cell: Cell,
    ) = game.apply(state, NonogramAction.Tap(cell))

    private fun solved(): NonogramState =
        params.solution.cells
            .filter { params.solution[it] }
            .fold(start, ::tap)

    @Test
    fun `tap cycles empty filled and crossed`() {
        val cell = Cell(0, 0)

        val filled = tap(start, cell)
        val crossed = tap(filled, cell)
        val empty = tap(crossed, cell)

        listOf(filled, crossed, empty).map { it.marks[cell] } shouldBe
            listOf(Mark.FILLED, Mark.CROSSED, Mark.EMPTY)
        listOf(filled, crossed, empty).map { it.taps } shouldBe listOf(1, 2, 3)
    }

    @Test
    fun `matching every clue wins`() {
        game.outcome(start) shouldBe Outcome.Playing

        game.outcome(solved()) shouldBe Outcome.Won
    }

    @Test
    fun `giving up loses`() {
        game.outcome(game.apply(start, NonogramAction.GiveUp)) shouldBe Outcome.Lost
    }

    @Test
    fun `action after the end is rejected`() {
        val lost = game.apply(start, NonogramAction.GiveUp)

        shouldThrow<IllegalArgumentException> { tap(lost, Cell(0, 0)) }
        shouldThrow<IllegalArgumentException> { tap(solved(), Cell(0, 0)) }
        shouldThrow<IllegalArgumentException> { game.apply(solved(), NonogramAction.GiveUp) }
    }

    @Test
    fun `record carries side and taps`() {
        game.metrics(tap(start, Cell(0, 0))) shouldBe mapOf("Lado" to 5, "Toques" to 1)
    }

    @Test
    fun `generate rejects a level outside the game`() {
        shouldThrow<IllegalArgumentException> { game.generate(0, seed = 1L) }
        shouldThrow<IllegalArgumentException> { game.generate(6, seed = 1L) }
    }

    @Test
    fun `side is a visible option following the level`() {
        val option = game.info.options.single()

        listOf(game.info.id, game.info.name) shouldBe listOf("nonogram", "Nonograma")
        game.info.category shouldBe Category.LOGIC
        game.info.maxLevel shouldBe 5
        listOf(option.id, option.label) shouldBe listOf("side", "Lado")
        option.values shouldBe listOf(5, 10, 15)
        option.exposed shouldBe true
        (1..5).map { option.fromLevel(it) } shouldBe listOf(5, 5, 10, 10, 15)
        (1..5).forEach { level ->
            val options = resolveOptions(game.info, level, emptyMap())

            game.generate(level, 7L, options) shouldBe game.generate(level, 7L)
        }
    }

    @Test
    fun `generate rejects a side outside the option`() {
        shouldThrow<IllegalArgumentException> { game.generate(1, 1L, mapOf("side" to 7)) }
    }
}
