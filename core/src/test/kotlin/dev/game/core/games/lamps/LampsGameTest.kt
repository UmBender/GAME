package dev.game.core.games.lamps

import dev.game.core.game.Category
import dev.game.core.game.Outcome
import dev.game.core.grid.Cell
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class LampsGameTest {
    private val game = LampsGame()

    private fun state(vararg rows: String) = LampsState(lampsBoard(*rows), taps = 0, gaveUp = false)

    private fun tap(
        state: LampsState,
        row: Int,
        col: Int,
    ) = game.apply(state, LampsAction.Tap(Cell(row, col)))

    @Test
    fun `lamps is a logic game with a visible side option`() {
        val side = game.info.options.single()

        game.info.id shouldBe "lamps"
        game.info.name shouldBe "Lâmpadas"
        game.info.category shouldBe Category.LOGIC
        game.info.maxLevel shouldBe 5
        side.id shouldBe "side"
        side.values shouldBe listOf(7, 10, 14)
        side.exposed shouldBe true
        (1..5).map(side.fromLevel) shouldBe listOf(7, 7, 10, 10, 14)
        (1..5).map {
            game
                .generate(it, SEED)
                .initialState.board.rows
        } shouldBe listOf(7, 7, 10, 10, 14)
    }

    @Test
    fun `generate rejects a level outside the game`() {
        shouldThrow<IllegalArgumentException> { game.generate(0, SEED) }
        shouldThrow<IllegalArgumentException> { game.generate(6, SEED) }
        shouldThrow<IllegalArgumentException> { game.generate(6, SEED, mapOf(LampsGame.SIDE to 7)) }
    }

    @Test
    fun `tap cycles empty lamp and dot`() {
        val lamp = tap(state("..#."), 0, 0)
        val dot = tap(lamp, 0, 0)
        val empty = tap(dot, 0, 0)

        lamp.board shouldBe lampsBoard("L.#.")
        dot.board shouldBe lampsBoard("x.#.")
        empty.board shouldBe lampsBoard("..#.")
        empty.taps shouldBe 3
        shouldThrow<IllegalArgumentException> { tap(empty, 0, 2) }
    }

    @Test
    fun `valid lamps win`() {
        val params = game.generate(1, SEED)

        val end =
            params.answer.fold(params.initialState) { state, cell ->
                // No lamp of the answer sees another, so no proper subset lights everything.
                game.outcome(state) shouldBe Outcome.Playing
                game.apply(state, LampsAction.Tap(cell))
            }

        game.outcome(end) shouldBe Outcome.Won
    }

    @Test
    fun `giving up loses`() {
        val end = game.apply(state("..#"), LampsAction.GiveUp)

        end.gaveUp shouldBe true
        game.outcome(end) shouldBe Outcome.Lost
    }

    @Test
    fun `action after the end is rejected`() {
        val won = tap(state(".#"), 0, 0)
        val lost = game.apply(state("..#"), LampsAction.GiveUp)

        game.outcome(won) shouldBe Outcome.Won
        listOf(won, lost).forEach { end ->
            shouldThrow<IllegalArgumentException> { tap(end, 0, 0) }
            shouldThrow<IllegalArgumentException> { game.apply(end, LampsAction.GiveUp) }
        }
    }

    @Test
    fun `record carries side lamps and taps`() {
        val played = tap(tap(tap(state("...", "...", "..."), 0, 0), 1, 1), 1, 1)

        game.metrics(played) shouldBe mapOf("Lado" to 3, "Lâmpadas" to 1, "Toques" to 3)
    }

    private companion object {
        const val SEED = 2026L
    }
}
