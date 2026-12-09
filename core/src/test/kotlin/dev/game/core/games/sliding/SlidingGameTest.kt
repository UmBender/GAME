package dev.game.core.games.sliding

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

class SlidingGameTest {
    private val game = SlidingGame()

    /** A board from rows of numbers, `0` being the empty cell. */
    private fun board(vararg rows: List<Int>): Grid<Int> = Grid.fromRows(rows.toList())

    /** A match on 3 × 3 whose empty cell walked [path] from the corner, with a literal seed. */
    private fun paramsOf(vararg path: Cell): SlidingParams =
        SlidingParams(level = 1, seed = 0L, side = 3, path = path.toList())

    /** Empty cell at row 1, col 0: `1 2 3 / 0 4 5 / 7 8 6`. */
    private val rowApart = paramsOf(Cell(1, 2), Cell(1, 1), Cell(1, 0))

    private fun tap(
        row: Int,
        col: Int,
    ): SlidingAction = SlidingAction.Tap(Cell(row, col))

    private fun play(
        state: SlidingState,
        vararg actions: SlidingAction,
    ): SlidingState = actions.fold(state) { current, action -> game.apply(current, action) }

    @Test
    fun `game is a logic game named sliding puzzle`() {
        game.info.id shouldBe "sliding"
        game.info.name shouldBe "Deslizante"
        game.info.category shouldBe Category.LOGIC
        game.info.maxLevel shouldBe 6
    }

    @Test
    fun `levels go from side three to side five`() {
        val table = (1..game.info.maxLevel).map(SlidingGame::levelFor)

        table shouldBe
            listOf(
                SlidingLevel(side = 3, scramble = 10),
                SlidingLevel(side = 3, scramble = 20),
                SlidingLevel(side = 4, scramble = 30),
                SlidingLevel(side = 4, scramble = 50),
                SlidingLevel(side = 5, scramble = 60),
                SlidingLevel(side = 5, scramble = 90),
            )
    }

    @Test
    fun `generate rejects a level outside the game`() {
        shouldThrow<IllegalArgumentException> { game.generate(level = 0, seed = 1L) }
        shouldThrow<IllegalArgumentException> { game.generate(level = 7, seed = 1L) }
        shouldThrow<IllegalArgumentException> { SlidingGame.levelFor(7) }
    }

    @Test
    fun `initial board is the path applied to the solved board`() {
        val start = paramsOf(Cell(2, 1), Cell(1, 1)).initialState

        start.board shouldBe board(listOf(1, 2, 3), listOf(4, 0, 6), listOf(7, 5, 8))
        start.moves shouldBe 0
        start.scramble shouldBe 2
        game.outcome(start) shouldBe Outcome.Playing
        rowApart.initialState.board shouldBe board(listOf(1, 2, 3), listOf(0, 4, 5), listOf(7, 8, 6))
    }

    @Test
    fun `slide counts one move however many tiles move`() {
        val after = play(rowApart.initialState, tap(1, 2))

        after.board shouldBe board(listOf(1, 2, 3), listOf(4, 5, 0), listOf(7, 8, 6))
        after.moves shouldBe 1
        game.outcome(after) shouldBe Outcome.Playing
    }

    @Test
    fun `tap that changes nothing does not count`() {
        val start = rowApart.initialState

        play(start, tap(0, 1)) shouldBe start
        play(start, tap(1, 0)) shouldBe start
        play(start, tap(2, 2)) shouldBe start
    }

    @Test
    fun `sorting the board wins`() {
        val half = play(rowApart.initialState, tap(1, 2))
        game.outcome(half) shouldBe Outcome.Playing

        val end = play(half, tap(2, 2))

        SlidingRules.isSolved(end.board).shouldBeTrue()
        end.moves shouldBe 2
        game.outcome(end) shouldBe Outcome.Won
    }

    @Test
    fun `giving up loses`() {
        val start = rowApart.initialState

        val end = play(start, tap(1, 1), SlidingAction.GiveUp)

        end.gaveUp.shouldBeTrue()
        end.board shouldBe play(start, tap(1, 1)).board
        end.moves shouldBe 1
        game.outcome(end) shouldBe Outcome.Lost
    }

    @Test
    fun `action after the end is rejected`() {
        val won = play(paramsOf(Cell(2, 1)).initialState, tap(2, 2))
        game.outcome(won) shouldBe Outcome.Won
        shouldThrow<IllegalArgumentException> { play(won, tap(2, 1)) }
        shouldThrow<IllegalArgumentException> { play(won, SlidingAction.GiveUp) }

        val lost = play(rowApart.initialState, SlidingAction.GiveUp)
        shouldThrow<IllegalArgumentException> { play(lost, tap(1, 1)) }
        shouldThrow<IllegalArgumentException> { play(lost, SlidingAction.GiveUp) }

        shouldThrow<IllegalArgumentException> { play(rowApart.initialState, tap(3, 0)) }
    }

    @Test
    fun `record carries moves`() {
        val clock = FakeClock()
        val won = MatchSession(game, paramsOf(Cell(2, 1), Cell(1, 1)), clock)

        won.play(tap(0, 0))
        won.play(tap(2, 1))
        clock.advance(4_000L)
        won.play(tap(2, 2))

        val record = won.record()
        record.result shouldBe MatchResult.Won
        record.durationMillis shouldBe 4_000L
        record.metrics shouldBe mapOf("Lado" to 3, "Movimentos" to 2, "Embaralhamento" to 2)

        val lost = MatchSession(game, game.generate(level = 3, seed = 42L), FakeClock())
        lost.play(SlidingAction.GiveUp)

        lost.record().result shouldBe MatchResult.Lost
        lost.record().metrics shouldBe mapOf("Lado" to 4, "Movimentos" to 0, "Embaralhamento" to 30)
    }
}
