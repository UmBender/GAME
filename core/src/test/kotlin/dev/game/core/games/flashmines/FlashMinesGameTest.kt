package dev.game.core.games.flashmines

import dev.game.core.FakeClock
import dev.game.core.flash.Exposure
import dev.game.core.game.Category
import dev.game.core.game.MatchResult
import dev.game.core.game.MatchSession
import dev.game.core.game.Outcome
import dev.game.core.game.resolveOptions
import dev.game.core.grid.Cell
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class FlashMinesGameTest {
    private val game = FlashMinesGame()

    private val literalParams =
        FlashMinesParams(
            level = 1,
            seed = 0L,
            side = 5,
            start = Cell(0, 1),
            mines = setOf(Cell(0, 2), Cell(1, 0), Cell(2, 1), Cell(3, 3), Cell(4, 2)),
            displayMillis = 3000L,
        )

    private fun tap(
        cell: Cell,
        atMillis: Long = literalParams.displayMillis,
    ): FlashMinesAction.Tap = FlashMinesAction.Tap(cell, atMillis)

    @Test
    fun `game is a memory game named flash mines with exposed side option`() {
        game.info.id shouldBe "flash_mines"
        game.info.name shouldBe "Campo minado relâmpago"
        game.info.category shouldBe Category.MEMORY
        game.info.maxLevel shouldBe 5
        game.info.options.map { it.id to it.exposed } shouldBe listOf("side" to true)
        game.info.options
            .single()
            .values shouldBe listOf(5, 6, 7)
        (1..5).map { resolveOptions(game.info, it, emptyMap()).getValue("side") } shouldBe listOf(5, 5, 6, 6, 7)
        (1..5).map(FlashMinesGame::densityPercentFor) shouldBe listOf(22, 26, 30, 34, 38)
        (1..5).map(FlashMinesGame::displayMillisFor) shouldBe listOf(3000L, 2600L, 2300L, 2000L, 1700L)
    }

    @Test
    fun `generate rejects a level outside the game`() {
        shouldThrow<IllegalArgumentException> { game.generate(level = 0, seed = 1L) }
        shouldThrow<IllegalArgumentException> { game.generate(level = 6, seed = 1L) }
    }

    @Test
    fun `taps during flash phase are ignored`() {
        val start = literalParams.initialState
        val duringFlash = tap(Cell(1, 1), atMillis = start.displayMillis - 1L)

        val afterTap = game.apply(start, duringFlash)

        afterTap shouldBe start
        game.outcome(afterTap) shouldBe Outcome.Playing
    }

    @Test
    fun `only orthogonal adjacent moves are accepted`() {
        val start = literalParams.initialState

        game.apply(start, tap(Cell(0, 1))) shouldBe start
        game.apply(start, tap(Cell(1, 2))) shouldBe start
        game.apply(start, tap(Cell(2, 1))) shouldBe start
        shouldThrow<IllegalArgumentException> { game.apply(start, tap(Cell(-1, 1))) }
        shouldThrow<IllegalArgumentException> { game.apply(start, tap(Cell(5, 0))) }

        val moved = game.apply(start, tap(Cell(1, 1)))
        moved.current shouldBe Cell(1, 1)
        moved.steps shouldBe 1
        moved.visited shouldBe setOf(Cell(0, 1), Cell(1, 1))
        game.outcome(moved) shouldBe Outcome.Playing
    }

    @Test
    fun `stepping back onto a visited safe cell is allowed`() {
        val firstMove = game.apply(literalParams.initialState, tap(Cell(1, 1)))
        val steppedBack = game.apply(firstMove, tap(Cell(0, 1)))

        steppedBack.current shouldBe Cell(0, 1)
        steppedBack.steps shouldBe 2
        steppedBack.visited shouldBe setOf(Cell(0, 1), Cell(1, 1))
        game.outcome(steppedBack) shouldBe Outcome.Playing
    }

    @Test
    fun `stepping on a mine loses`() {
        val mine = Cell(0, 2)
        val end = game.apply(literalParams.initialState, tap(mine))

        end.steppedMine shouldBe mine
        end.steps shouldBe 1
        game.outcome(end) shouldBe Outcome.Lost

        val bottomMineParams =
            literalParams.copy(
                side = 5,
                start = Cell(0, 2),
                mines = setOf(Cell(4, 2)),
            )
        var nearBottom = bottomMineParams.initialState
        listOf(Cell(1, 2), Cell(2, 2), Cell(3, 2)).forEach {
            nearBottom = game.apply(nearBottom, tap(it))
        }
        val steppedBottomMine = game.apply(nearBottom, tap(Cell(4, 2)))
        game.outcome(steppedBottomMine) shouldBe Outcome.Lost
        steppedBottomMine.steppedMine shouldBe Cell(4, 2)
    }

    @Test
    fun `reaching the bottom row wins`() {
        val path = listOf(Cell(1, 1), Cell(1, 2), Cell(2, 2), Cell(3, 2), Cell(3, 1), Cell(4, 1))
        val end = path.fold(literalParams.initialState) { state, cell -> game.apply(state, tap(cell)) }

        end.current shouldBe Cell(4, 1)
        end.steps shouldBe path.size
        game.outcome(end) shouldBe Outcome.Won
    }

    @Test
    fun `giving up loses`() {
        val afterOneStep = game.apply(literalParams.initialState, tap(Cell(1, 1)))
        val end = game.apply(afterOneStep, FlashMinesAction.GiveUp)

        end.gaveUp shouldBe true
        game.outcome(end) shouldBe Outcome.Lost
    }

    @Test
    fun `record carries side steps and mines`() {
        val clock = FakeClock()
        val session = MatchSession(game, literalParams, clock)
        clock.advance(literalParams.displayMillis)
        val path = listOf(Cell(1, 1), Cell(1, 2), Cell(2, 2), Cell(3, 2), Cell(3, 1), Cell(4, 1))
        path.forEach { session.play(tap(it)) }

        val record = session.record()
        record.result shouldBe MatchResult.Won
        record.metrics shouldBe
            mapOf(
                "Lado" to 5,
                "Passos" to 6,
                "Minas" to 5,
            )
    }

    @Test
    fun `state exposes whole flash config and ignores actions after match ends`() {
        val start = literalParams.initialState
        start.flashConfig.exposure shouldBe Exposure.Whole(literalParams.displayMillis)

        val lost = game.apply(start, FlashMinesAction.GiveUp)
        game.apply(lost, tap(Cell(1, 1))) shouldBe lost
    }

    @Test
    fun `rules handle edge boards and blocked paths`() {
        FlashMinesRules.findSafePath(0, Cell(0, 0), emptySet()) shouldBe null
        FlashMinesRules.findSafePath(5, Cell(0, 0), setOf(Cell(0, 0))) shouldBe null
        FlashMinesRules.findSafePath(1, Cell(0, 0), emptySet()) shouldBe listOf(Cell(0, 0))
        val wall = (0 until 3).map { Cell(1, it) }.toSet()
        FlashMinesRules.findSafePath(3, Cell(0, 0), wall) shouldBe null
    }
}
