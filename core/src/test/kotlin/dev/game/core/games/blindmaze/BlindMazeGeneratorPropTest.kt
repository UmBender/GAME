package dev.game.core.games.blindmaze

import dev.game.core.PropConfig
import dev.game.core.game.Outcome
import dev.game.core.grid.Cell
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.long
import io.kotest.property.arbitrary.of
import io.kotest.property.checkAll
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Test

class BlindMazeGeneratorPropTest {
    private val game = BlindMazeGame()
    private val levels = Arb.int(1, game.info.maxLevel)
    private val sides = Arb.of(BlindMazeGame.SIDE_VALUES)

    @Test
    fun `maze connects start to exit for any seed level and side`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), levels, sides) { seed, level, side ->
                val params = game.generate(level, seed, mapOf(BlindMazeGame.SIDE_OPTION to side))

                params.level shouldBe level
                params.seed shouldBe seed
                params.side shouldBe side
                params.start shouldBe Cell(0, 0)
                params.exit shouldBe Cell(side - 1, side - 1)
                params.displayMillis shouldBe BlindMazeGame.displayMillisFor(level)
                params.bumpLimit shouldBe BlindMazeGame.bumpLimitFor(level)
                params.walls shouldHaveSize (side - 1) * (side - 1)
                BlindMazeRules.isPerfectMaze(side, params.walls) shouldBe true
                BlindMazeRules.findPath(side, params.start, params.exit, params.walls).shouldNotBeNull()
                game.outcome(params.initialState) shouldBe Outcome.Playing
            }
        }
    }

    @Test
    fun `same seed yields same maze for any seed level and side`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), levels, sides) { seed, level, side ->
                val options = mapOf(BlindMazeGame.SIDE_OPTION to side)
                game.generate(level, seed, options) shouldBe game.generate(level, seed, options)
            }
        }
    }

    @Test
    fun `canonical path solves maze for any seed level and side`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), levels, sides) { seed, level, side ->
                val params = game.generate(level, seed, mapOf(BlindMazeGame.SIDE_OPTION to side))
                val path = BlindMazeRules.findPath(side, params.start, params.exit, params.walls).shouldNotBeNull()
                path.first() shouldBe params.start
                path.last() shouldBe params.exit

                var state = params.initialState
                for (stepCell in path.drop(1)) {
                    state = game.apply(state, BlindMazeAction.Tap(stepCell, params.displayMillis))
                }

                game.outcome(state) shouldBe Outcome.Won
                val expectedMetrics =
                    mapOf(
                        "Lado" to side,
                        "Passos" to path.size - 1,
                        "Batidas" to 0,
                    )
                game.metrics(state) shouldBe expectedMetrics
                BlindMazeGame.SIDE_VALUES shouldContain side
            }
        }
    }
}
