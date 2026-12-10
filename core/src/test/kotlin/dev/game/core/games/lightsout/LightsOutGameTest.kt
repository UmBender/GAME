package dev.game.core.games.lightsout

import dev.game.core.FakeClock
import dev.game.core.game.Category
import dev.game.core.game.MatchResult
import dev.game.core.game.MatchSession
import dev.game.core.game.Outcome
import dev.game.core.grid.Cell
import dev.game.core.grid.Grid
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class LightsOutGameTest {
    private val game = LightsOutGame()

    /** A board from rows of `#` (lit) and `.` (off). */
    private fun board(vararg rows: String): Grid<Boolean> = Grid.fromRows(rows.map { row -> row.map { it == '#' } })

    /** A match on 3 × 3 scrambled by [scramble], with a literal seed. */
    private fun paramsOf(vararg scramble: Cell): LightsOutParams =
        LightsOutParams(level = 1, seed = 0L, side = 3, scramble = scramble.toList())

    private fun tap(
        row: Int,
        col: Int,
    ): LightsOutAction = LightsOutAction.Tap(Cell(row, col))

    private fun play(
        state: LightsOutState,
        vararg actions: LightsOutAction,
    ): LightsOutState = actions.fold(state) { current, action -> game.apply(current, action) }

    @Test
    fun `game is a logic game named lights out`() {
        game.info.id shouldBe "lights-out"
        game.info.name shouldBe "Apaga-luzes"
        game.info.category shouldBe Category.LOGIC
        game.info.maxLevel shouldBe 5
    }

    @Test
    fun `levels go from side three to side seven`() {
        val table = (1..game.info.maxLevel).map(LightsOutGame::levelFor)

        table shouldBe
            listOf(
                LightsOutLevel(side = 3, scramble = 3),
                LightsOutLevel(side = 4, scramble = 5),
                LightsOutLevel(side = 5, scramble = 7),
                LightsOutLevel(side = 6, scramble = 9),
                LightsOutLevel(side = 7, scramble = 11),
            )
    }

    @Test
    fun `generate rejects a level outside the game`() {
        shouldThrow<IllegalArgumentException> { game.generate(level = 0, seed = 1L) }
        shouldThrow<IllegalArgumentException> { game.generate(level = 6, seed = 1L) }
        shouldThrow<IllegalArgumentException> { LightsOutGame.levelFor(6) }
    }

    @Test
    fun `initial board is the scramble applied to a dark board`() {
        val start = paramsOf(Cell(0, 0), Cell(2, 2)).initialState

        start.board shouldBe board("##.", "#.#", ".##")
        start.taps shouldBe 0
        start.par shouldBe 2
        game.outcome(start) shouldBe Outcome.Playing
    }

    @Test
    fun `tap toggles the cross and counts`() {
        val start = paramsOf(Cell(0, 0)).initialState

        val once = play(start, tap(1, 1))

        once.board shouldBe board("#..", ".##", ".#.")
        once.taps shouldBe 1
        game.outcome(once) shouldBe Outcome.Playing

        val back = play(once, tap(1, 1))
        back.board shouldBe start.board
        back.taps shouldBe 2
    }

    @Test
    fun `turning every light off wins`() {
        val start = paramsOf(Cell(0, 1), Cell(2, 0)).initialState

        val half = play(start, tap(2, 0))
        game.outcome(half) shouldBe Outcome.Playing

        val end = play(half, tap(0, 1))

        LightsOutRules.allOff(end.board).shouldBeTrue()
        game.outcome(end) shouldBe Outcome.Won
    }

    @Test
    fun `giving up loses`() {
        val start = paramsOf(Cell(1, 1)).initialState

        val end = play(start, tap(0, 0), LightsOutAction.GiveUp)

        end.gaveUp.shouldBeTrue()
        end.board shouldBe play(start, tap(0, 0)).board
        end.taps shouldBe 1
        game.outcome(end) shouldBe Outcome.Lost
    }

    @Test
    fun `action after the end is rejected`() {
        val won = play(paramsOf(Cell(1, 1)).initialState, tap(1, 1))
        game.outcome(won) shouldBe Outcome.Won
        shouldThrow<IllegalArgumentException> { play(won, tap(0, 0)) }
        shouldThrow<IllegalArgumentException> { play(won, LightsOutAction.GiveUp) }

        val lost = play(paramsOf(Cell(1, 1)).initialState, LightsOutAction.GiveUp)
        shouldThrow<IllegalArgumentException> { play(lost, tap(1, 1)) }
        shouldThrow<IllegalArgumentException> { play(lost, LightsOutAction.GiveUp) }

        shouldThrow<IllegalArgumentException> { play(paramsOf(Cell(1, 1)).initialState, tap(3, 0)) }
    }

    @Test
    fun `record carries taps and par`() {
        val clock = FakeClock()
        val won = MatchSession(game, paramsOf(Cell(0, 0), Cell(1, 2), Cell(2, 1)), clock)

        won.play(tap(1, 1))
        clock.advance(3_000L)
        won.play(tap(1, 1))
        won.play(tap(2, 1))
        won.play(tap(0, 0))
        won.play(tap(1, 2))

        val record = won.record()
        record.result shouldBe MatchResult.Won
        record.durationMillis shouldBe 3_000L
        record.metrics shouldBe mapOf("Lado" to 3, "Toques" to 5, "Par" to 3)

        val lost = MatchSession(game, game.generate(level = 2, seed = 42L), FakeClock())
        lost.play(LightsOutAction.GiveUp)

        lost.record().result shouldBe MatchResult.Lost
        lost.record().metrics shouldBe mapOf("Lado" to 4, "Toques" to 0, "Par" to 5)
    }

    @Test
    fun `side option sets the board side`() {
        val params = LightsOutGame().generate(level = 1, seed = 3L, options = mapOf("side" to 6))

        params.side shouldBe 6
        params.scramble.size shouldBe 3
        params.scramble.all { it.row in 0 until 6 && it.col in 0 until 6 } shouldBe true
    }

    @Test
    fun `scramble is capped below the cell count of a small side`() {
        val params = LightsOutGame().generate(level = 5, seed = 3L, options = mapOf("side" to 3))

        params.side shouldBe 3
        params.scramble.size shouldBe 8
        params.scramble.toSet().size shouldBe 8
    }
}
