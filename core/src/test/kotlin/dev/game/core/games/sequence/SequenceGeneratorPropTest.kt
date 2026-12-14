package dev.game.core.games.sequence

import dev.game.core.PropConfig
import dev.game.core.game.Outcome
import io.kotest.matchers.collections.shouldContain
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

class SequenceGeneratorPropTest {
    private val game = SequenceGame()
    private val levels = Arb.int(1, game.info.maxLevel)

    @Test
    fun `sequence fits the grid without immediate repeats for any seed and level`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), levels) { seed, level ->
                val params = game.generate(level, seed)
                val expectedSide = if (level <= 3) 3 else 4

                params.side shouldBe expectedSide
                params.target shouldBe SequenceGame.DEFAULT_TARGET
                params.sequence shouldHaveSize SequenceGame.DEFAULT_TARGET
                params.roundTransforms shouldHaveSize SequenceGame.DEFAULT_TARGET - 1
                params.sequence.forEach { cell ->
                    cell.row shouldBeInRange (0 until expectedSide)
                    cell.col shouldBeInRange (0 until expectedSide)
                }
                params.sequence.zipWithNext().forEach { (a, b) -> a shouldNotBe b }
                params.roundTransforms.forEach { SequenceTransform.entries shouldContain it }
                game.outcome(params.initialState) shouldBe Outcome.Playing
            }
        }
    }

    @Test
    fun `same seed yields same sequence for any seed and level`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), levels) { seed, level ->
                game.generate(level, seed) shouldBe game.generate(level, seed)
            }
        }
    }

    @Test
    fun `canonical answer wins for any seed and level`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), levels) { seed, level ->
                val params = game.generate(level, seed)
                var state = params.initialState

                for (roundIndex in 0 until params.rounds) {
                    val afterDisplay = state.currentDisplayMillis
                    for (cell in params.expectedForRound(roundIndex)) {
                        state = game.apply(state, SequenceAction.Tap(cell, afterDisplay))
                    }
                }

                game.outcome(state) shouldBe Outcome.Won
            }
        }
    }
}
