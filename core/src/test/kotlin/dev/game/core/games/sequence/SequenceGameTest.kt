package dev.game.core.games.sequence

import dev.game.core.FakeClock
import dev.game.core.flash.Exposure
import dev.game.core.flash.FlashConfig
import dev.game.core.game.Category
import dev.game.core.game.MatchResult
import dev.game.core.game.MatchSession
import dev.game.core.game.Outcome
import dev.game.core.game.resolveOptions
import dev.game.core.grid.Cell
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class SequenceGameTest {
    private val game = SequenceGame()
    private val literalSequence =
        listOf(
            Cell(0, 0),
            Cell(0, 2),
            Cell(1, 1),
            Cell(2, 0),
        )
    private val params =
        SequenceParams(
            level = 2,
            seed = 0L,
            side = 3,
            sequence = literalSequence,
            roundTransforms = List(3) { SequenceTransform.REVERSE },
            onMillis = 600L,
            gapMillis = 250L,
        )

    private fun tap(
        cell: Cell,
        atMillis: Long = 10_000L,
    ): SequenceAction.Tap = SequenceAction.Tap(cell, atMillis)

    private fun playRound(
        state: SequenceState,
        roundIndex: Int,
    ): SequenceState =
        params
            .expectedForRound(roundIndex)
            .fold(state) { current, cell -> game.apply(current, tap(cell, current.currentDisplayMillis)) }

    @Test
    fun `game is a memory game named transformed sequence`() {
        game.info.id shouldBe "transformed_sequence"
        game.info.name shouldBe "Sequência transformada"
        game.info.category shouldBe Category.MEMORY
        game.info.maxLevel shouldBe 6
        game.info.options.map { it.id to it.exposed } shouldBe listOf("target" to false)
        (1..game.info.maxLevel).forEach { level ->
            resolveOptions(game.info, level, emptyMap()) shouldBe mapOf("target" to 8)
        }
    }

    @Test
    fun `generate rejects a level outside the game`() {
        shouldThrow<IllegalArgumentException> { game.generate(level = 0, seed = 1L) }
        shouldThrow<IllegalArgumentException> { game.generate(level = 7, seed = 1L) }
    }

    @Test
    fun `correct answer moves to a longer round`() {
        val afterFirstRound = playRound(params.initialState, roundIndex = 0)

        afterFirstRound.roundIndex shouldBe 1
        afterFirstRound.enteredCount shouldBe 0
        afterFirstRound.completedRounds shouldBe 1
        afterFirstRound.currentShown shouldBe literalSequence.take(3)
        game.outcome(afterFirstRound) shouldBe Outcome.Playing
    }

    @Test
    fun `wrong tap loses`() {
        val firstExpected = params.expectedForRound(0).first()
        val wrong = Cell(1, 0)
        require(wrong != firstExpected)

        val end = game.apply(params.initialState, tap(wrong, params.initialState.currentDisplayMillis))

        end.failedCell shouldBe wrong
        game.outcome(end) shouldBe Outcome.Lost
    }

    @Test
    fun `completing the target length wins`() {
        var state = params.initialState
        for (roundIndex in 0 until params.rounds) {
            state = playRound(state, roundIndex)
        }

        state.completedRounds shouldBe 3
        state.longestCompleted shouldBe 4
        game.outcome(state) shouldBe Outcome.Won
    }

    @Test
    fun `taps during display are ignored`() {
        val start = params.initialState
        val duringDisplay = start.currentDisplayMillis - 1L
        val wrongCell = Cell(2, 2)

        val afterTap = game.apply(start, tap(wrongCell, atMillis = duringDisplay))

        afterTap shouldBe start
        game.outcome(afterTap) shouldBe Outcome.Playing
    }

    @Test
    fun `giving up loses`() {
        val afterRoundOne = playRound(params.initialState, roundIndex = 0)
        val end = game.apply(afterRoundOne, SequenceAction.GiveUp)

        end.gaveUp shouldBe true
        game.outcome(end) shouldBe Outcome.Lost
    }

    @Test
    fun `record carries rounds and length`() {
        val clock = FakeClock()
        val won = MatchSession(game, params, clock)
        for (roundIndex in 0 until params.rounds) {
            val expected = params.expectedForRound(roundIndex)
            val wait = won.state.currentDisplayMillis
            clock.advance(wait)
            expected.forEach { won.play(tap(it, wait)) }
        }

        val wonRecord = won.record()
        wonRecord.result shouldBe MatchResult.Won
        wonRecord.metrics shouldBe mapOf("Rodadas" to 3, "Comprimento" to 4)

        val lost = MatchSession(game, params, FakeClock())
        params.expectedForRound(0).forEach { lost.play(tap(it, lost.state.currentDisplayMillis)) }
        lost.play(tap(Cell(2, 2), lost.state.currentDisplayMillis))

        val lostRecord = lost.record()
        lostRecord.result shouldBe MatchResult.Lost
        lostRecord.metrics shouldBe mapOf("Rodadas" to 1, "Comprimento" to 2)

        val earlyLoss = MatchSession(game, params, FakeClock())
        earlyLoss.play(SequenceAction.GiveUp)
        earlyLoss.record().metrics shouldBe mapOf("Rodadas" to 0, "Comprimento" to 0)
    }

    @Test
    fun `state exposes target length and flash config for current round`() {
        val start = params.initialState

        start.target shouldBe 4
        start.currentFlash shouldBe FlashConfig(Exposure.Sequence(count = 2, onMillis = 600L, gapMillis = 250L))
    }

    @Test
    fun `apply rejects invalid taps and actions after match ends`() {
        val start = params.initialState

        shouldThrow<IllegalArgumentException> { game.apply(start, tap(Cell(0, 0), atMillis = -1L)) }
        shouldThrow<IllegalArgumentException> {
            game.apply(
                start,
                tap(Cell(3, 0), atMillis = start.currentDisplayMillis),
            )
        }

        val ended = game.apply(start, SequenceAction.GiveUp)
        shouldThrow<IllegalArgumentException> { game.apply(ended, SequenceAction.GiveUp) }
    }
}
