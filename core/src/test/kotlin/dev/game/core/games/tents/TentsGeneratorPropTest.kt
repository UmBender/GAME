package dev.game.core.games.tents

import dev.game.core.PropConfig
import dev.game.core.game.Outcome
import io.kotest.matchers.ints.shouldBeGreaterThan
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.element
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.long
import io.kotest.property.checkAll
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Test

class TentsGeneratorPropTest {
    private val game = TentsGame()
    private val levels = Arb.int(1, 5)
    private val sides = Arb.element(6, 8, 10)

    @Test
    fun `generated solution satisfies every rule for any seed level and side`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), levels, sides) { seed, level, side ->
                val params = game.generate(level, seed, mapOf(TentsGame.SIDE to side))
                val start = params.initialState
                val trees = TentsRules.treesIn(params.trees)

                params.level shouldBe level
                params.seed shouldBe seed
                listOf(params.trees.rows, params.trees.cols) shouldBe listOf(side, side)
                params.rowTargets.size shouldBe side
                params.colTargets.size shouldBe side
                params.solution.size shouldBe trees.size
                params.solution.none { params.trees[it] } shouldBe true
                TentsRules.solves(params.trees, params.solution, params.rowTargets, params.colTargets) shouldBe true
                TentsRules.hasPerfectMatching(params.solution, trees) shouldBe true

                start.trees shouldBe params.trees
                start.rowTargets shouldBe params.rowTargets
                start.colTargets shouldBe params.colTargets
                game.outcome(start) shouldBe Outcome.Playing

                val solved =
                    params.solution.fold(start) { state, cell ->
                        game.apply(state, TentsAction.Tap(cell))
                    }
                game.outcome(solved) shouldBe Outcome.Won
            }
        }
    }

    @Test
    fun `tent and clue counts follow the level for any seed level and side`() {
        val cluePercents = listOf(100, 100, 100, 85, 80)
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), levels, sides) { seed, level, side ->
                val params = game.generate(level, seed, mapOf(TentsGame.SIDE to side))
                val trees = TentsRules.treesIn(params.trees)
                val revealedClues =
                    params.rowTargets.count { it != null } + params.colTargets.count { it != null }

                trees.size shouldBe TentsGame.targetTents(level, side)
                revealedClues shouldBe 2 * side * cluePercents[level - 1] / 100
                TentsGame.targetTents(2, side) shouldBeGreaterThan TentsGame.targetTents(1, side)
            }
        }
    }

    @Test
    fun `same seed yields same puzzle for any seed level and side`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), levels, sides) { seed, level, side ->
                val options = mapOf(TentsGame.SIDE to side)

                game.generate(level, seed, options) shouldBe game.generate(level, seed, options)
            }
        }
    }
}
