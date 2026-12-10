package dev.game.core.games.robots

import dev.game.core.PropConfig
import dev.game.core.game.Outcome
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.ints.shouldBeInRange
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.long
import io.kotest.property.checkAll
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Test

class RobotsGeneratorPropTest {
    private val game = RobotsGame()
    private val levels = Arb.int(1, game.info.maxLevel)

    @Test
    fun `par is the minimum and fits the level for any seed and level`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), levels) { seed, level ->
                val params = game.generate(level, seed)
                val rules = RobotsGame.levelFor(level)

                params.level shouldBe level
                params.seed shouldBe seed
                params.board.side shouldBe 8
                params.robots.size shouldBe rules.robots
                params.robots.distinct().size shouldBe rules.robots
                params.robots shouldNotContain params.target
                params.board.wallsRight.size + params.board.wallsBelow.size shouldBeInRange 13..21
                params.par shouldBeInRange rules.par
                RobotsSolver.solve(params.board, params.robots, params.target, rules.par.last)?.size shouldBe
                    params.par
            }
        }
    }

    @Test
    fun `stored solution reaches the target for any seed and level`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), levels) { seed, level ->
                val params = game.generate(level, seed)
                val start = params.initialState

                start.robots shouldBe params.robots
                start.moves shouldBe 0
                game.outcome(start) shouldBe Outcome.Playing
                params.solution.size shouldBe params.par

                val end =
                    params.solution.fold(start) { state, move ->
                        game.apply(state, RobotsAction.Move(move.robot, move.direction))
                    }

                end.moves shouldBe params.par
                end.robots.first() shouldBe params.target
                game.outcome(end) shouldBe Outcome.Won
            }
        }
    }

    @Test
    fun `same seed yields same board for any seed and level`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), levels) { seed, level ->
                game.generate(level, seed) shouldBe game.generate(level, seed)
            }
        }
    }
}
