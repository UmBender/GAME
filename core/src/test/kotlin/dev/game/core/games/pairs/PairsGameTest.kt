package dev.game.core.games.pairs

import dev.game.core.game.Category
import dev.game.core.game.Outcome
import dev.game.core.grid.Cell
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class PairsGameTest {
    private val game = HiddenPairsGame()

    /** A 2 × 3 board: 0 0 1 / 1 2 2, one mistake allowed. */
    private val start =
        PairsState(rows = 2, cols = 3, cards = listOf(0, 0, 1, 1, 2, 2), peekMillis = 1000, allowedMistakes = 1)

    private val first = Cell(0, 0)
    private val twin = Cell(0, 1)
    private val other = Cell(0, 2)
    private val fourth = Cell(1, 0)

    private fun flip(
        state: PairsState,
        vararg cells: Cell,
    ): PairsState = cells.fold(state) { current, cell -> game.apply(current, PairsAction.Flip(cell)) }

    @Test
    fun `game is a memory game with six levels`() {
        game.info.id shouldBe "hidden_pairs"
        game.info.name shouldBe "Pares ocultos"
        game.info.category shouldBe Category.MEMORY
        game.info.maxLevel shouldBe 6
    }

    @Test
    fun `pairs is a hidden option following the level table`() {
        val option = game.info.options.single()

        option.id shouldBe "pairs"
        option.exposed shouldBe false
        (1..6).map(option.fromLevel) shouldBe listOf(6, 8, 10, 12, 15, 18)
    }

    @Test
    fun `generate rejects a level outside the game`() {
        shouldThrow<IllegalArgumentException> { game.generate(level = 0, seed = 1L) }
        shouldThrow<IllegalArgumentException> { game.generate(level = 7, seed = 1L) }
    }

    @Test
    fun `matching pair stays open`() {
        val state = flip(start, first, twin)

        state.matched shouldBe setOf(first, twin)
        state.faceUp shouldBe emptyList()
        state.mistakes shouldBe 0
        game.apply(state, PairsAction.FlipBack).matched shouldBe setOf(first, twin)
    }

    @Test
    fun `wrong pair counts a mistake and flips back`() {
        val wrong = flip(start, first, other)

        wrong.faceUp shouldBe listOf(first, other)
        wrong.mistakes shouldBe 1
        game.outcome(wrong) shouldBe Outcome.Playing

        val back = game.apply(wrong, PairsAction.FlipBack)

        back.faceUp shouldBe emptyList()
        back.matched shouldBe emptySet()
        back.mistakes shouldBe 1
        HiddenPairsGame.FLIP_BACK_MILLIS shouldBe 800L
    }

    @Test
    fun `taps during the flip back are ignored`() {
        val wrong = flip(start, first, other)

        flip(wrong, fourth) shouldBe wrong
        flip(wrong, first) shouldBe wrong
    }

    @Test
    fun `tapping an open card does nothing`() {
        val one = flip(start, first)
        val matched = flip(start, first, twin)

        flip(one, first) shouldBe one
        flip(matched, twin) shouldBe matched
    }

    @Test
    fun `flip rejects a cell outside the board`() {
        shouldThrow<IllegalArgumentException> { flip(start, Cell(2, 0)) }
        shouldThrow<IllegalArgumentException> { flip(start, Cell(0, 3)) }
    }

    @Test
    fun `opening every pair wins`() {
        val state = flip(start, first, twin, other, fourth, Cell(1, 1), Cell(1, 2))

        game.outcome(state) shouldBe Outcome.Won
    }

    @Test
    fun `too many mistakes lose`() {
        val once = game.apply(flip(start, first, other), PairsAction.FlipBack)

        val twice = flip(once, first, other)

        twice.mistakes shouldBe 2
        game.outcome(twice) shouldBe Outcome.Lost
        shouldThrow<IllegalArgumentException> { flip(twice, twin) }
    }

    @Test
    fun `giving up loses`() {
        game.outcome(game.apply(start, PairsAction.GiveUp)) shouldBe Outcome.Lost
    }

    @Test
    fun `record carries pairs mistakes and flips`() {
        val wrong = flip(start, first, other)
        // The ignored tap does not count as a flip.
        val state = flip(game.apply(flip(wrong, fourth), PairsAction.FlipBack), first, twin)

        game.metrics(state) shouldBe mapOf("Pares" to 3, "Erros" to 1, "Viradas" to 4)
    }
}
