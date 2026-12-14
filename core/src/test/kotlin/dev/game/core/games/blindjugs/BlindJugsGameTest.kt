package dev.game.core.games.blindjugs

import dev.game.core.FakeClock
import dev.game.core.game.Category
import dev.game.core.game.MatchResult
import dev.game.core.game.MatchSession
import dev.game.core.game.Outcome
import dev.game.core.game.resolveOptions
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class BlindJugsGameTest {
    private val game = BlindJugsGame()

    // Capacities 5 and 3, target 2: Fill(0) -> (5, 0), Pour(0, 1) -> (2, 3) in 2 steps.
    private val literalParams =
        BlindJugsParams(
            level = 1,
            seed = 0L,
            capacities = listOf(5, 3),
            target = 2,
            minMoves = 2,
            moveLimit = 6,
        )

    @Test
    fun `game is a memory game named blind jugs with hidden jug count option`() {
        game.info.id shouldBe "blind_jugs"
        game.info.name shouldBe "Jarras às cegas"
        game.info.category shouldBe Category.MEMORY
        game.info.maxLevel shouldBe 5
        game.info.options.map { it.id to it.exposed } shouldBe listOf("jugCount" to false)
        game.info.options
            .single()
            .values shouldBe listOf(2, 3)
        (1..5).map { resolveOptions(game.info, it, emptyMap()).getValue("jugCount") } shouldBe listOf(2, 2, 2, 3, 3)
        (1..5).map(BlindJugsGame::minStepsRangeFor) shouldBe listOf(2..3, 4..5, 6..7, 4..5, 6..8)
    }

    @Test
    fun `generate rejects a level outside the game`() {
        shouldThrow<IllegalArgumentException> { game.generate(level = 0, seed = 1L) }
        shouldThrow<IllegalArgumentException> { game.generate(level = 6, seed = 1L) }
    }

    @Test
    fun `declaring the jug with target volume wins`() {
        var state = literalParams.initialState
        state = game.apply(state, BlindJugsAction.Fill(0))
        state = game.apply(state, BlindJugsAction.Pour(0, 1))
        state = game.apply(state, BlindJugsAction.Declare(0))

        state.volumes shouldBe listOf(2, 3)
        state.moves shouldBe 2
        state.declaredJug shouldBe 0
        state.volumesRevealed shouldBe false
        game.outcome(state) shouldBe Outcome.Won
        game.apply(state, BlindJugsAction.Empty(0)) shouldBe state
    }

    @Test
    fun `declaring a wrong jug loses and reveals volumes`() {
        var state = literalParams.initialState
        state = game.apply(state, BlindJugsAction.Fill(0))
        state = game.apply(state, BlindJugsAction.Pour(0, 1))
        state = game.apply(state, BlindJugsAction.Declare(1))

        state.volumes shouldBe listOf(2, 3)
        state.moves shouldBe 2
        state.declaredJug shouldBe 1
        state.volumesRevealed shouldBe true
        game.outcome(state) shouldBe Outcome.Lost
        game.apply(state, BlindJugsAction.Declare(0)) shouldBe state
    }

    @Test
    fun `exceeding move limit loses`() {
        var state = literalParams.initialState
        repeat(literalParams.moveLimit) {
            state = game.apply(state, BlindJugsAction.Fill(0))
        }

        state.moves shouldBe literalParams.moveLimit
        state.volumesRevealed shouldBe false
        game.outcome(state) shouldBe Outcome.Playing

        state = game.apply(state, BlindJugsAction.Empty(0))

        state.moves shouldBe literalParams.moveLimit + 1
        state.volumesRevealed shouldBe true
        game.outcome(state) shouldBe Outcome.Lost
    }

    @Test
    fun `giving up loses`() {
        var state = literalParams.initialState
        state = game.apply(state, BlindJugsAction.Fill(1))
        state = game.apply(state, BlindJugsAction.GiveUp)

        state.gaveUp shouldBe true
        state.volumesRevealed shouldBe true
        state.volumes shouldBe listOf(0, 3)
        game.outcome(state) shouldBe Outcome.Lost
    }

    @Test
    fun `pouring a jug into itself is a no-op`() {
        val filled = game.apply(literalParams.initialState, BlindJugsAction.Fill(0))
        val afterSelfPour = game.apply(filled, BlindJugsAction.Pour(0, 0))

        afterSelfPour shouldBe filled
        afterSelfPour.moves shouldBe 1
        game.outcome(afterSelfPour) shouldBe Outcome.Playing
    }

    @Test
    fun `record carries target moves and minimum`() {
        val clock = FakeClock(1000L)
        val session = MatchSession(game, literalParams, clock)

        session.play(BlindJugsAction.Fill(0))
        session.play(BlindJugsAction.Pour(0, 1))
        clock.advance(4_000L)
        session.play(BlindJugsAction.Declare(0))

        val record = session.record()
        record.result shouldBe MatchResult.Won
        record.durationMillis shouldBe 4_000L
        record.metrics shouldBe
            mapOf(
                "Alvo" to 2,
                "Jogadas" to 2,
                "Mínimo" to 2,
            )
    }
}
