package dev.game.core.game

import dev.game.core.FakeClock
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class MatchRecordTest {
    private val game = FakeGame()
    private val params = game.generate(level = 3, seed = 99L)

    @Test
    fun `won match records game, level, seed and metrics`() {
        val session = MatchSession(game, params, FakeClock(1_000L))

        session.play(FakeAction(params.target))

        session.isOver shouldBe true
        session.record() shouldBe
            MatchRecord(
                gameId = "fake",
                level = 3,
                seed = 99L,
                durationMillis = 0L,
                result = MatchResult.Won,
                metrics = mapOf("Jogadas" to 1),
            )
    }

    @Test
    fun `match duration comes from the injected clock`() {
        val clock = FakeClock(5_000L)
        val session = MatchSession(game, params, clock)

        clock.advance(1_500L)
        session.play(FakeAction(1))
        clock.advance(2_000L)
        session.play(FakeAction(params.target - 1))
        clock.advance(9_000L)

        session.record().durationMillis shouldBe 3_500L
    }

    @Test
    fun `lost match records a loss`() {
        val session = MatchSession(game, params, FakeClock())

        session.play(FakeAction(params.target + 1))

        session.state shouldBe FakeState(params.target, params.target + 1, moves = 1)
        session.record().result shouldBe MatchResult.Lost
    }

    @Test
    fun `abandoned match records abandon with metrics so far`() {
        val clock = FakeClock()
        val session = MatchSession(game, params, clock)
        session.play(FakeAction(1))
        clock.advance(700L)

        session.abandon()

        session.isOver shouldBe true
        val record = session.record()
        record.result shouldBe MatchResult.Abandoned
        record.durationMillis shouldBe 700L
        record.metrics shouldBe mapOf("Jogadas" to 1)
    }

    @Test
    fun `playing after the match ended throws`() {
        val session = MatchSession(game, params, FakeClock())
        session.play(FakeAction(params.target))

        shouldThrow<IllegalStateException> { session.play(FakeAction(1)) }
    }

    @Test
    fun `abandoning after the match ended throws`() {
        val session = MatchSession(game, params, FakeClock())
        session.abandon()

        shouldThrow<IllegalStateException> { session.abandon() }
    }

    @Test
    fun `record before the match ends throws`() {
        val session = MatchSession(game, params, FakeClock())

        session.isOver shouldBe false
        shouldThrow<IllegalStateException> { session.record() }
    }

    @Test
    fun `match record rejects negative duration`() {
        shouldThrow<IllegalArgumentException> {
            MatchRecord("fake", 1, 0L, durationMillis = -1L, result = MatchResult.Won, metrics = emptyMap())
        }
    }
}
