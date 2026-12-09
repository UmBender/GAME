package dev.game.core.games.chimp

import dev.game.core.FakeClock
import dev.game.core.flash.Exposure
import dev.game.core.flash.FlashConfig
import dev.game.core.game.Category
import dev.game.core.game.MatchResult
import dev.game.core.game.MatchSession
import dev.game.core.game.Outcome
import dev.game.core.grid.Cell
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class ChimpGameTest {
    private val game = ChimpGame()

    /** Numbers 1 to 4 at these cells, with a literal seed; every other cell is empty. */
    private val one = Cell(0, 0)
    private val two = Cell(2, 3)
    private val three = Cell(7, 4)
    private val four = Cell(4, 1)
    private val empty = Cell(5, 2)
    private val params = ChimpParams(level = 1, seed = 0L, positions = listOf(one, two, three, four))
    private val start = params.initialState

    private fun tap(
        cell: Cell,
        atMillis: Long = 0L,
    ): ChimpTap = ChimpTap(cell, atMillis)

    private fun play(
        state: ChimpState,
        vararg taps: ChimpTap,
    ): ChimpState = taps.fold(state) { current, action -> game.apply(current, action) }

    @Test
    fun `game is a memory game named chimp test`() {
        game.info.id shouldBe "chimp-test"
        game.info.name shouldBe "Teste do chimpanzé"
        game.info.category shouldBe Category.MEMORY
        game.info.maxLevel shouldBe 12
    }

    @Test
    fun `levels go from four to fifteen numbers`() {
        val counts = (1..game.info.maxLevel).map { game.generate(it, seed = 7L).positions.size }

        counts shouldBe (4..15).toList()
        (1..game.info.maxLevel).map(ChimpGame::countFor) shouldBe (4..15).toList()
    }

    @Test
    fun `generate rejects a level outside the game`() {
        shouldThrow<IllegalArgumentException> { game.generate(level = 0, seed = 1L) }
        shouldThrow<IllegalArgumentException> { game.generate(level = 13, seed = 1L) }
        shouldThrow<IllegalArgumentException> { ChimpGame.countFor(13) }
    }

    @Test
    fun `flash shows the whole board until the first tap`() {
        ChimpGame.FLASH shouldBe FlashConfig(Exposure.Whole(millis = null), endsOnInput = true)
    }

    @Test
    fun `initial board places each number at its position`() {
        start.board.rows shouldBe 8
        start.board.cols shouldBe 5
        start.board[one] shouldBe 1
        start.board[two] shouldBe 2
        start.board[three] shouldBe 3
        start.board[four] shouldBe 4
        start.board[empty].shouldBeNull()
        start.board.cells.count { start.board[it] != null } shouldBe 4
        start.count shouldBe 4
        start.reached shouldBe 0
        game.outcome(start) shouldBe Outcome.Playing
    }

    @Test
    fun `taps in order win`() {
        val first = play(start, tap(one, atMillis = 1_500L))
        first.reached shouldBe 1
        first.memorizeMillis shouldBe 1_500L
        game.outcome(first) shouldBe Outcome.Playing

        val third = play(first, tap(two, 2_000L), tap(three, 2_400L))
        third.reached shouldBe 3
        game.outcome(third) shouldBe Outcome.Playing

        val end = play(third, tap(four, 2_900L))
        end.reached shouldBe 4
        end.memorizeMillis shouldBe 1_500L
        end.missed.shouldBeNull()
        game.outcome(end) shouldBe Outcome.Won
    }

    @Test
    fun `tap out of order loses`() {
        val end = play(start, tap(one), tap(three))

        end.reached shouldBe 1
        end.missed shouldBe three
        game.outcome(end) shouldBe Outcome.Lost
    }

    @Test
    fun `tap on an empty cell loses`() {
        val end = play(start, tap(one), tap(two), tap(empty))

        end.reached shouldBe 2
        end.missed shouldBe empty
        game.outcome(end) shouldBe Outcome.Lost
    }

    @Test
    fun `tap before the one on another number is ignored`() {
        play(start, tap(two, 300L), tap(four, 600L)) shouldBe start

        val first = play(start, tap(three, 300L), tap(one, 900L))
        first.reached shouldBe 1
        first.memorizeMillis shouldBe 900L
    }

    @Test
    fun `tap before the one on an empty cell is ignored`() {
        play(start, tap(empty, 300L)) shouldBe start
        game.outcome(play(start, tap(empty, 300L))) shouldBe Outcome.Playing
    }

    @Test
    fun `tap on a revealed number is ignored`() {
        val first = play(start, tap(one, 800L))

        play(first, tap(one, 850L)) shouldBe first

        val second = play(first, tap(two, 1_200L))
        play(second, tap(one, 1_300L), tap(two, 1_400L)) shouldBe second
    }

    @Test
    fun `invalid tap or tap after the end is rejected`() {
        shouldThrow<IllegalArgumentException> { play(start, tap(Cell(8, 0))) }
        shouldThrow<IllegalArgumentException> { play(start, tap(Cell(0, 5))) }
        shouldThrow<IllegalArgumentException> { play(start, tap(one, atMillis = -1L)) }

        val won = play(start, tap(one), tap(two), tap(three), tap(four))
        shouldThrow<IllegalArgumentException> { play(won, tap(empty)) }

        val lost = play(start, tap(one), tap(empty))
        shouldThrow<IllegalArgumentException> { play(lost, tap(two)) }
    }

    @Test
    fun `record carries count and memorize time`() {
        val clock = FakeClock()
        val won = MatchSession(game, params, clock)

        won.play(tap(one, 2_250L))
        won.play(tap(two, 2_700L))
        clock.advance(3_000L)
        won.play(tap(three, 3_000L))
        won.play(tap(four, 3_100L))

        val record = won.record()
        record.result shouldBe MatchResult.Won
        record.durationMillis shouldBe 3_000L
        record.metrics shouldBe mapOf("Números" to 4, "Alcançado" to 4, "Memorização (ms)" to 2_250)

        val lost = MatchSession(game, params, FakeClock())
        lost.play(tap(empty, 100L))
        lost.play(tap(one, 1_800L))
        lost.play(tap(two, 2_000L))
        lost.play(tap(four, 2_300L))

        lost.record().result shouldBe MatchResult.Lost
        lost.record().metrics shouldBe mapOf("Números" to 4, "Alcançado" to 2, "Memorização (ms)" to 1_800)

        val abandoned = MatchSession(game, game.generate(level = 3, seed = 42L), FakeClock())
        abandoned.abandon()

        abandoned.record().metrics shouldBe mapOf("Números" to 6, "Alcançado" to 0, "Memorização (ms)" to 0)
    }
}
