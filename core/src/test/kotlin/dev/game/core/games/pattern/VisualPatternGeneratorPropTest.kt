package dev.game.core.games.pattern

import dev.game.core.PropConfig
import dev.game.core.game.Outcome
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.long
import io.kotest.property.checkAll
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Test

class VisualPatternGeneratorPropTest {
    private val game = VisualPatternGame()
    private val levels = Arb.int(1, game.info.maxLevel)

    private val sides = listOf(3, 3, 4, 4, 5, 5, 6, 6, 7, 7, 8, 8)
    private val counts = listOf(3, 4, 5, 6, 9, 11, 14, 16, 20, 24, 28, 32)

    @Test
    fun `pattern has the exact number of cells inside the grid`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), levels) { seed, level ->
                val params = game.generate(level, seed)
                val side = sides[level - 1]

                params.level shouldBe level
                params.seed shouldBe seed
                params.side shouldBe side
                params.pattern shouldHaveSize counts[level - 1]
                params.pattern.filterNot { it.row in 0 until side && it.col in 0 until side }.shouldBeEmpty()
                params.initialState.side shouldBe side
                params.initialState.pattern shouldBe params.pattern
                params.initialState.painted shouldBe emptySet()
                game.outcome(params.initialState) shouldBe Outcome.Playing
            }
        }
    }

    @Test
    fun `even levels are symmetric about their axis and odd levels have none`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), levels) { seed, level ->
                val params = game.generate(level, seed)

                if (level % 2 == 0) {
                    val axis = params.axis.shouldNotBeNull()
                    params.pattern.map { axis.mirror(it, params.side) }.toSet() shouldBe params.pattern
                } else {
                    params.axis.shouldBeNull()
                }
            }
        }
    }

    @Test
    fun `same seed and level give the same pattern`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), levels) { seed, level ->
                game.generate(level, seed) shouldBe game.generate(level, seed)
            }
        }
    }

    @Test
    fun `painting the pattern and confirming wins`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), levels) { seed, level ->
                val params = game.generate(level, seed)
                val painted =
                    params.pattern.fold(params.initialState) { state, cell ->
                        game.apply(state, VisualPatternAction.Toggle(cell))
                    }

                game.outcome(game.apply(painted, VisualPatternAction.Confirm)) shouldBe Outcome.Won
            }
        }
    }
}
