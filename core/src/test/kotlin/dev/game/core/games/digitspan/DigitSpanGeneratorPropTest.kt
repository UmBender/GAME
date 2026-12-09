package dev.game.core.games.digitspan

import dev.game.core.PropConfig
import dev.game.core.flash.Exposure
import dev.game.core.game.Outcome
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.ints.shouldBeInRange
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.long
import io.kotest.property.checkAll
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Test

class DigitSpanGeneratorPropTest {
    private val game = DigitSpanGame()
    private val levels = Arb.int(1, game.info.maxLevel)

    @Test
    fun `sequence has k digits without equal neighbours for any seed and level`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), levels) { seed, level ->
                val params = game.generate(level, seed)

                params.digits shouldHaveSize level + 2
                params.digits.forEach { it shouldBeInRange 0..9 }
                params.digits.zipWithNext().forEach { (a, b) -> a shouldNotBe b }
                params.flash.exposure shouldBe
                    Exposure.Sequence(level + 2, DigitSpanGame.litMillis(level), DigitSpanGame.GAP_MILLIS)
                game.outcome(params.initialState) shouldBe Outcome.Playing
            }
        }
    }

    @Test
    fun `canonical answer wins for any seed and level`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), levels) { seed, level ->
                val params = game.generate(level, seed)

                val end = game.apply(params.initialState, SpanAnswer(DigitSpanGame.answerOf(params)))

                game.outcome(end) shouldBe Outcome.Won
            }
        }
    }

    @Test
    fun `same seed yields same params for any seed and level`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), levels) { seed, level ->
                game.generate(level, seed) shouldBe game.generate(level, seed)
            }
        }
    }

    @Test
    fun `reverse mode appears only from level five for any seed`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), Arb.int(1, 4)) { seed, level ->
                game.generate(level, seed).mode shouldBe SpanMode.DIRECT
            }
        }
    }
}
