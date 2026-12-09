package dev.game.core

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class FakeClockTest {
    @Test
    fun `fake clock starts at the given time`() {
        val clock = FakeClock(startMillis = 1_000L)

        clock.nowMillis() shouldBe 1_000L
    }

    @Test
    fun `fake clock does not move by itself`() {
        val clock = FakeClock()

        val readings = List(5) { clock.nowMillis() }

        readings shouldBe List(5) { 0L }
    }

    @Test
    fun `advance moves the fake clock forward`() {
        val clock = FakeClock(startMillis = 500L)

        clock.advance(250L)
        clock.advance(0L)
        clock.advance(1_000L)

        clock.nowMillis() shouldBe 1_750L
    }

    @Test
    fun `advance with negative duration throws`() {
        val clock = FakeClock()

        shouldThrow<IllegalArgumentException> { clock.advance(-1L) }
    }

    @Test
    fun `fake clock is usable where a clock is injected`() {
        val clock: Clock = FakeClock(startMillis = 42L)

        clock.nowMillis() shouldBe 42L
    }
}
