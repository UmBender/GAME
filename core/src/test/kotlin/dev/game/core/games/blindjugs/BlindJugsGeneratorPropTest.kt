package dev.game.core.games.blindjugs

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
import io.kotest.property.checkAll
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Test

class BlindJugsGeneratorPropTest {
    private val game = BlindJugsGame()
    private val levels = Arb.int(1, game.info.maxLevel)

    @Test
    fun `target is reachable within level bounds for any seed and level`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), levels) { seed, level ->
                val params = game.generate(level, seed)
                val expectedJugs = BlindJugsGame.jugCountFor(level)
                val expectedRange = BlindJugsGame.minStepsRangeFor(level)

                params.level shouldBe level
                params.seed shouldBe seed
                params.capacities shouldHaveSize expectedJugs
                params.capacities.toSet() shouldHaveSize expectedJugs
                params.capacities.forEach { cap ->
                    cap shouldBeInRange BlindJugsGame.MIN_CAPACITY..BlindJugsGame.MAX_CAPACITY
                }
                params.target shouldNotBeIn(0, params.capacities)
                params.minMoves shouldBeInRange expectedRange
                params.moveLimit shouldBe BlindJugsGame.moveLimitFor(level, params.minMoves)

                val reachable = BlindJugsRules.reachableTargets(params.capacities)
                reachable[params.target] shouldBe params.minMoves
                game.outcome(params.initialState) shouldBe Outcome.Playing
            }
        }
    }

    @Test
    fun `same seed yields same puzzle for any seed and level`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), levels) { seed, level ->
                game.generate(level, seed) shouldBe game.generate(level, seed)
            }
        }
    }

    @Test
    fun `canonical bfs path solves puzzle for any seed and level`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), levels) { seed, level ->
                val params = game.generate(level, seed)
                val path = BlindJugsRules.shortestPath(params.capacities, params.target).shouldNotBeNull()
                path shouldHaveSize params.minMoves

                var state = params.initialState
                for (step in path) {
                    val action =
                        when (step) {
                            is BlindJugsStep.Fill -> BlindJugsAction.Fill(step.index)
                            is BlindJugsStep.Empty -> BlindJugsAction.Empty(step.index)
                            is BlindJugsStep.Pour -> BlindJugsAction.Pour(step.from, step.to)
                        }
                    state = game.apply(state, action)
                }

                val targetJug = state.volumes.indexOf(params.target)
                targetJug shouldNotBe -1
                state = game.apply(state, BlindJugsAction.Declare(targetJug))

                game.outcome(state) shouldBe Outcome.Won
                game.metrics(state) shouldBe
                    mapOf(
                        "Alvo" to params.target,
                        "Jogadas" to params.minMoves,
                        "Mínimo" to params.minMoves,
                    )
            }
        }
    }

    private fun Int.shouldNotBeIn(
        zero: Int,
        capacities: List<Int>,
    ) {
        (this != zero) shouldBe true
        capacities shouldNotContain this
    }

    private infix fun Int.shouldNotBe(other: Int) {
        (this != other) shouldBe true
    }
}
