package dev.game.core.games.bridges

import dev.game.core.game.Category
import dev.game.core.game.Outcome
import dev.game.core.grid.Cell
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class BridgesGameTest {
    private val game = BridgesGame()

    private val a = Cell(0, 0)
    private val b = Cell(0, 2)
    private val c = Cell(2, 0)
    private val start = BridgesState(side = 7, islands = mapOf(a to 3, b to 2, c to 1), doubles = true)

    private fun BridgesState.connect(
        first: Cell,
        second: Cell,
    ) = game.apply(this, BridgesAction.Connect(first, second))

    @Test
    fun `info names the game under logic`() {
        game.info.id shouldBe "bridges"
        game.info.name shouldBe "Pontes"
        game.info.category shouldBe Category.LOGIC
        game.info.maxLevel shouldBe 5
    }

    @Test
    fun `side is a visible option following the level`() {
        val side = game.info.options.single()

        side.id shouldBe "side"
        side.label shouldBe "Lado"
        side.values shouldBe listOf(7, 9, 11, 13)
        side.exposed shouldBe true
        (1..5).map(side.fromLevel) shouldBe listOf(7, 7, 9, 11, 13)
    }

    @Test
    fun `generate rejects a level outside the game`() {
        shouldThrow<IllegalArgumentException> { game.generate(0, 1L) }
        shouldThrow<IllegalArgumentException> { game.generate(6, 1L) }
    }

    @Test
    fun `valid bridges win`() {
        val almost = start.connect(a, b).connect(b, a)
        game.outcome(almost) shouldBe Outcome.Playing

        val solved = almost.connect(c, a)

        solved.bridges shouldBe mapOf(Link(a, b) to 2, Link(a, c) to 1)
        game.outcome(solved) shouldBe Outcome.Won
    }

    @Test
    fun `refused connection changes nothing`() {
        val state = start.connect(a, b)

        state.connect(b, c) shouldBe state

        val up = Cell(0, 2)
        val down = Cell(4, 2)
        val west = Cell(2, 0)
        val east = Cell(2, 4)
        val cross =
            BridgesState(side = 7, islands = mapOf(up to 1, down to 1, west to 1, east to 1), doubles = false)
                .connect(west, east)
        cross.connect(up, down) shouldBe cross
    }

    @Test
    fun `giving up loses`() {
        val state = game.apply(start, BridgesAction.GiveUp)

        game.outcome(state) shouldBe Outcome.Lost
    }

    @Test
    fun `action after the end is rejected`() {
        val lost = game.apply(start, BridgesAction.GiveUp)
        val won = start.connect(a, b).connect(a, b).connect(a, c)

        shouldThrow<IllegalArgumentException> { lost.connect(a, b) }
        shouldThrow<IllegalArgumentException> { won.connect(a, b) }
        shouldThrow<IllegalArgumentException> { game.apply(won, BridgesAction.GiveUp) }
    }

    @Test
    fun `record carries side islands and taps`() {
        // the refused pair is not a tap
        val state = start.connect(a, b).connect(b, c).connect(a, b)

        game.metrics(state) shouldBe mapOf("Lado" to 7, "Ilhas" to 3, "Toques" to 2)
    }
}
