package dev.game.core.games.flashmines

import dev.game.core.PropConfig
import dev.game.core.game.Outcome
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.ints.shouldBeInRange
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.long
import io.kotest.property.arbitrary.of
import io.kotest.property.checkAll
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Test

class FlashMinesGeneratorPropTest {
    private val game = FlashMinesGame()
    private val levels = Arb.int(1, game.info.maxLevel)
    private val sides = Arb.of(FlashMinesGame.SIDE_VALUES)

    @Test
    fun `board always has a safe path to the bottom for any seed level and side`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), levels, sides) { seed, level, side ->
                val params = game.generate(level, seed, mapOf(FlashMinesGame.SIDE_OPTION to side))

                params.level shouldBe level
                params.seed shouldBe seed
                params.side shouldBe side
                params.displayMillis shouldBe FlashMinesGame.displayMillisFor(level)
                params.start.row shouldBe 0
                params.start.col shouldBeInRange (0 until side)
                params.mines shouldNotContain params.start
                params.mines shouldHaveSize FlashMinesGame.mineCountFor(level, side)
                params.mines.forEach { mine ->
                    mine.row shouldBeInRange (0 until side)
                    mine.col shouldBeInRange (0 until side)
                }
                FlashMinesRules.hasSafePath(side, params.start, params.mines) shouldBe true
                game.outcome(params.initialState) shouldBe Outcome.Playing
            }
        }
    }

    @Test
    fun `same seed yields same board for any seed level and side`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), levels, sides) { seed, level, side ->
                val options = mapOf(FlashMinesGame.SIDE_OPTION to side)
                game.generate(level, seed, options) shouldBe game.generate(level, seed, options)
            }
        }
    }

    @Test
    fun `canonical safe path wins for any seed level and side`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), levels, sides) { seed, level, side ->
                val params = game.generate(level, seed, mapOf(FlashMinesGame.SIDE_OPTION to side))
                val path = FlashMinesRules.findSafePath(side, params.start, params.mines).shouldNotBeNull()
                path.first() shouldBe params.start
                path.last().row shouldBe side - 1

                var state = params.initialState
                for (stepCell in path.drop(1)) {
                    state = game.apply(state, FlashMinesAction.Tap(stepCell, params.displayMillis))
                }

                game.outcome(state) shouldBe Outcome.Won
                val expectedMetrics =
                    mapOf(
                        "Lado" to side,
                        "Passos" to path.size - 1,
                        "Minas" to params.mines.size,
                    )
                game.metrics(state) shouldBe expectedMetrics
                params.mines shouldNotContain path.last()
                path.forEach { params.mines shouldNotContain it }
                FlashMinesGame.SIDE_VALUES shouldContain side
            }
        }
    }
}
