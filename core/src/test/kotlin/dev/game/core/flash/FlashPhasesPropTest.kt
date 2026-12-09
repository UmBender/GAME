package dev.game.core.flash

import dev.game.core.FakeClock
import dev.game.core.PropConfig
import io.kotest.matchers.collections.shouldBeSortedWith
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.bind
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.long
import io.kotest.property.checkAll
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Test

class FlashPhasesPropTest {
    private val configs =
        Arb.bind(
            Arb.int(1, 8),
            Arb.long(1L, 200L),
            Arb.long(0L, 100L),
            Arb.long(0L, 200L),
        ) { count, on, gap, transform ->
            FlashConfig(Exposure.Sequence(count, onMillis = on, gapMillis = gap), transformMillis = transform)
        }

    private fun rank(phase: FlashPhase): Int =
        when (phase) {
            is FlashPhase.Memorize -> 0
            FlashPhase.Transform -> 1
            FlashPhase.Recall -> 2
        }

    /** For each millisecond, how long until the phase differs, or null if it never does. */
    private fun millisToChange(seen: List<FlashPhase>): List<Long?> {
        var changeAt: Int? = null
        return seen.indices
            .reversed()
            .map { millis ->
                if (millis + 1 < seen.size && seen[millis + 1] != seen[millis]) changeAt = millis + 1
                changeAt?.let { (it - millis).toLong() }
            }.reversed()
    }

    @Test
    fun `phases only move forward and light each item once`() {
        runBlocking {
            checkAll(PropConfig.config(), configs) { config ->
                val sequence = config.exposure as Exposure.Sequence
                val total =
                    sequence.count * sequence.onMillis +
                        (sequence.count - 1) * sequence.gapMillis +
                        config.transformMillis
                val clock = FakeClock()
                val phases = FlashPhases(config, clock)

                val timeline =
                    (0..total).map { millis ->
                        clock.advance(millis - clock.nowMillis())
                        phases.phase() to phases.millisToNextChange()
                    }
                val seen = timeline.map { it.first }

                seen.shouldBeSortedWith(compareBy(::rank))
                seen.indexOfFirst { it == FlashPhase.Recall } shouldBe total.toInt()
                val lit = seen.mapNotNull { (it as? FlashPhase.Memorize)?.visibleItem }
                val litMillis = (0 until sequence.count).associateWith { sequence.onMillis.toInt() }
                lit.groupingBy { it }.eachCount() shouldBe litMillis
                lit shouldBe lit.sorted()
                timeline.map { it.second } shouldBe millisToChange(seen)
            }
        }
    }
}
