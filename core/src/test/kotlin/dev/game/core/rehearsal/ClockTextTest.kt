package dev.game.core.rehearsal

import io.kotest.assertions.assertSoftly
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class ClockTextTest {
    @Test
    fun `clock text under one hour is minutes and two digit seconds`() {
        val millis = 61_000L

        val text = formatClock(millis)

        text shouldBe "1:01"
    }

    @Test
    fun `clock text from one hour on has hours and two digit minutes`() {
        val millis = 3_600_000L

        val text = formatClock(millis)

        text shouldBe "1:00:00"
    }

    @Test
    fun `clock text with a partial second truncates instead of rounding`() {
        val millis = 59_999L

        val text = formatClock(millis)

        text shouldBe "0:59"
    }

    @Test
    fun `clock text with negative time throws IllegalArgumentException`() {
        shouldThrow<IllegalArgumentException> { formatClock(-1L) }
    }

    @Test
    fun `clock text table writes each elapsed time as expected`() {
        val cases =
            listOf(
                0L to "0:00",
                999L to "0:00",
                1_000L to "0:01",
                61_000L to "1:01",
                3_599_999L to "59:59",
                3_600_000L to "1:00:00",
                36_061_000L to "10:01:01",
            )

        assertSoftly {
            cases.forEach { (millis, expected) ->
                withClue("formatClock($millis)") { formatClock(millis) shouldBe expected }
            }
        }
    }
}
