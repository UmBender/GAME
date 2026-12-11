package dev.game.core.games.nback

import dev.game.core.PropConfig
import dev.game.core.game.Outcome
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.ints.shouldBeInRange
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.long
import io.kotest.property.checkAll
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Test

class NBackGeneratorPropTest {
    private val game = NBackGame()
    private val levels = Arb.int(1, 9)

    /** The steps that repeat the value of [n] steps before. */
    private fun targets(
        values: List<Int>,
        n: Int,
    ): Set<Int> = (n until values.size).filter { values[it] == values[it - n] }.toSet()

    @Test
    fun `sequence has 20 plus n steps within range`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), levels) { seed, level ->
                val params = game.generate(level, seed)

                params.level shouldBe level
                params.seed shouldBe seed
                params.stimuli shouldHaveSize 20 + level
                params.stimuli.forEach {
                    it.position shouldBeInRange 0..8
                    it.digit shouldBeInRange 1..9
                }
                params.initialState.n shouldBe level
                params.initialState.stimuli shouldBe params.stimuli
                params.initialState.elapsedMillis shouldBe 0L
                game.outcome(params.initialState) shouldBe Outcome.Playing
            }
        }
    }

    @Test
    fun `each channel has 25 to 35 percent of targets`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), levels) { seed, level ->
                val stimuli = game.generate(level, seed).stimuli

                // 20 eligible steps: the first n have nothing to repeat.
                targets(stimuli.map { it.position }, level).size shouldBeInRange 5..7
                targets(stimuli.map { it.digit }, level).size shouldBeInRange 5..7
            }
        }
    }

    @Test
    fun `same seed gives the same sequence`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), levels) { seed, level ->
                game.generate(level, seed) shouldBe game.generate(level, seed)
            }
        }
    }

    @Test
    fun `channels pick their targets independently`() {
        val matches =
            (1L..50L).map { seed ->
                val stimuli = game.generate(2, seed).stimuli
                targets(stimuli.map { it.position }, 2) to targets(stimuli.map { it.digit }, 2)
            }

        matches.any { (position, digit) -> (position - digit).isNotEmpty() } shouldBe true
        matches.any { (position, digit) -> (digit - position).isNotEmpty() } shouldBe true
        matches.any { (position, digit) -> (position intersect digit).isNotEmpty() } shouldBe true
        matches.any { (position, digit) -> position.size != digit.size } shouldBe true
    }
}
