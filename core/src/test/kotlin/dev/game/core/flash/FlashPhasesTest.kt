package dev.game.core.flash

import dev.game.core.FakeClock
import dev.game.core.flash.FlashPhase.Memorize
import dev.game.core.flash.FlashPhase.Recall
import dev.game.core.flash.FlashPhase.Transform
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class FlashPhasesTest {
    private val start = 10_000L
    private val clock = FakeClock(startMillis = start)

    /** Moves the clock to [millis] after the phases were created. */
    private fun at(millis: Long) {
        clock.advance(start + millis - clock.nowMillis())
    }

    @Test
    fun `memorize ends after exposure time`() {
        val phases = FlashPhases(FlashConfig(Exposure.Whole(millis = 1_500L)), clock)

        phases.phase() shouldBe Memorize(visibleItem = 0)
        at(1_499L)
        phases.phase() shouldBe Memorize(visibleItem = 0)
        at(1_500L)
        phases.phase() shouldBe Recall
        at(90_000L)
        phases.phase() shouldBe Recall
    }

    @Test
    fun `memorize ends on first input when configured`() {
        val phases = FlashPhases(FlashConfig(Exposure.Whole(), endsOnInput = true), clock)
        at(60_000L)
        phases.phase() shouldBe Memorize(visibleItem = 0)

        val first = phases.input()

        first shouldBe FlashInput.EndsMemorize
        phases.phase() shouldBe Recall
        phases.input() shouldBe FlashInput.Accepted
    }

    @Test
    fun `timed memorize also ends on first input when configured`() {
        val phases = FlashPhases(FlashConfig(Exposure.Whole(millis = 2_000L), endsOnInput = true), clock)
        at(500L)

        val first = phases.input()

        first shouldBe FlashInput.EndsMemorize
        phases.phase() shouldBe Recall
    }

    @Test
    fun `transform runs between memorize and recall when configured`() {
        val timed = FlashPhases(FlashConfig(Exposure.Whole(millis = 1_000L), transformMillis = 800L), clock)

        at(999L)
        timed.phase() shouldBe Memorize(visibleItem = 0)
        at(1_000L)
        timed.phase() shouldBe Transform
        at(1_799L)
        timed.phase() shouldBe Transform
        at(1_800L)
        timed.phase() shouldBe Recall

        val tapped = FlashPhases(FlashConfig(Exposure.Whole(), endsOnInput = true, transformMillis = 800L), clock)
        at(2_000L)
        tapped.input() shouldBe FlashInput.EndsMemorize
        tapped.phase() shouldBe Transform
        at(2_799L)
        tapped.phase() shouldBe Transform
        at(2_800L)
        tapped.phase() shouldBe Recall
    }

    @Test
    fun `flash config rejects impossible timings`() {
        shouldThrow<IllegalArgumentException> { Exposure.Whole(millis = 0L) }
        shouldThrow<IllegalArgumentException> { Exposure.Whole(millis = -1L) }
        shouldThrow<IllegalArgumentException> { Exposure.Sequence(count = 0, onMillis = 500L) }
        shouldThrow<IllegalArgumentException> { Exposure.Sequence(count = 3, onMillis = 0L) }
        shouldThrow<IllegalArgumentException> { Exposure.Sequence(count = 3, onMillis = 500L, gapMillis = -1L) }
        shouldThrow<IllegalArgumentException> { FlashConfig(Exposure.Whole(millis = 1_000L), transformMillis = -1L) }
        shouldThrow<IllegalArgumentException> { FlashConfig(Exposure.Whole(), endsOnInput = false) }
    }

    @Test
    fun `sequence shows one item at a time`() {
        val phases = FlashPhases(FlashConfig(Exposure.Sequence(count = 3, onMillis = 500L, gapMillis = 250L)), clock)
        val expected =
            listOf(
                0L to Memorize(visibleItem = 0),
                499L to Memorize(visibleItem = 0),
                500L to Memorize(visibleItem = null),
                749L to Memorize(visibleItem = null),
                750L to Memorize(visibleItem = 1),
                1_249L to Memorize(visibleItem = 1),
                1_250L to Memorize(visibleItem = null),
                1_500L to Memorize(visibleItem = 2),
                1_999L to Memorize(visibleItem = 2),
                2_000L to Recall,
            )

        val seen =
            expected.map { (millis, _) ->
                at(millis)
                millis to phases.phase()
            }

        seen shouldBe expected
    }

    @Test
    fun `next change counts down to the following item or phase`() {
        val config =
            FlashConfig(
                Exposure.Sequence(count = 2, onMillis = 500L, gapMillis = 250L),
                transformMillis = 400L,
            )
        val phases = FlashPhases(config, clock)
        val expected =
            listOf(
                0L to 500L,
                100L to 400L,
                500L to 250L,
                750L to 500L,
                1_250L to 400L,
                1_649L to 1L,
            )

        val seen =
            expected.map { (millis, _) ->
                at(millis)
                millis to phases.millisToNextChange()
            }

        seen shouldBe expected
        at(1_650L)
        phases.phase() shouldBe Recall
        phases.millisToNextChange().shouldBeNull()
    }

    @Test
    fun `untimed memorize and recall wait for no clock change`() {
        val phases = FlashPhases(FlashConfig(Exposure.Whole(), endsOnInput = true), clock)

        phases.millisToNextChange().shouldBeNull()
        phases.input()
        phases.millisToNextChange().shouldBeNull()
    }

    @Test
    fun `input during memorize is ignored`() {
        val whole = FlashPhases(FlashConfig(Exposure.Whole(millis = 1_000L)), clock)
        val sequence = FlashPhases(FlashConfig(Exposure.Sequence(count = 2, onMillis = 300L, gapMillis = 100L)), clock)
        at(350L)

        whole.input() shouldBe FlashInput.Ignored
        sequence.input() shouldBe FlashInput.Ignored

        whole.phase() shouldBe Memorize(visibleItem = 0)
        sequence.phase() shouldBe Memorize(visibleItem = null)
        at(999L)
        whole.phase() shouldBe Memorize(visibleItem = 0)
        at(1_000L)
        whole.phase() shouldBe Recall
    }

    @Test
    fun `input during transform is ignored`() {
        val config = FlashConfig(Exposure.Whole(millis = 1_000L), endsOnInput = true, transformMillis = 500L)
        val phases = FlashPhases(config, clock)
        at(1_000L)

        val result = phases.input()

        result shouldBe FlashInput.Ignored
        phases.phase() shouldBe Transform
        at(1_500L)
        phases.phase() shouldBe Recall
    }

    @Test
    fun `input during recall is accepted`() {
        val phases = FlashPhases(FlashConfig(Exposure.Whole(millis = 1_000L), endsOnInput = true), clock)
        at(1_000L)

        val inputs = List(3) { phases.input() }

        inputs shouldBe List(3) { FlashInput.Accepted }
        phases.phase() shouldBe Recall
    }
}
