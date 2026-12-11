package dev.game.core.games.bridges

import dev.game.core.PropConfig
import dev.game.core.game.Outcome
import io.kotest.matchers.ints.shouldBeInRange
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.element
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.long
import io.kotest.property.checkAll
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Test
import kotlin.math.abs

class BridgesGeneratorPropTest {
    private val game = BridgesGame()
    private val levels = Arb.int(1, game.info.maxLevel)
    private val sides = Arb.element(7, 9, 11, 13)

    private fun generate(
        level: Int,
        seed: Long,
        side: Int,
    ) = game.generate(level, seed, mapOf("side" to side))

    @Test
    fun `answer is connected planar and meets every island for any seed level and side`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), levels, sides) { seed, level, side ->
                val params = generate(level, seed, side)
                val cells = params.islands.keys
                val links = params.solution.keys.toList()

                BridgesRules.solves(params.islands, params.solution) shouldBe true
                links.all { BridgesRules.canConnect(cells, it.a, it.b) } shouldBe true
                links.any { x -> links.any { y -> BridgesRules.crosses(x, y) } } shouldBe false
                game.outcome(params.initialState.copy(bridges = params.solution)) shouldBe Outcome.Won
            }
        }
    }

    @Test
    fun `islands fit the level for any seed level and side`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), levels, sides) { seed, level, side ->
                val params = generate(level, seed, side)
                val rules = BridgesGame.levelFor(level)
                val target = side * side * rules.islandPercent / 100
                val cells = params.islands.keys.toList()
                val treeEdges = cells.size - 1
                val extras = (treeEdges * rules.extraPercent + 50) / 100

                BridgesGame.islandTarget(level, side) shouldBe target
                params.level shouldBe level
                params.seed shouldBe seed
                params.side shouldBe side
                cells.size shouldBeInRange (target * 4 + 4) / 5..target
                cells.all { it.row in 0 until side && it.col in 0 until side } shouldBe true
                cells.any { x -> cells.any { y -> abs(x.row - y.row) + abs(x.col - y.col) == 1 } } shouldBe false
                params.solution.size shouldBeInRange treeEdges..treeEdges + extras
                params.solution.values.all { it in 1..if (rules.doubles) 2 else 1 } shouldBe true
                val start = params.initialState
                start shouldBe BridgesState(side, params.islands, rules.doubles)
                game.outcome(start) shouldBe Outcome.Playing
            }
        }
    }

    @Test
    fun `level table follows the note`() {
        (1..5).map(BridgesGame::levelFor) shouldBe
            listOf(
                BridgesLevel(side = 7, islandPercent = 12, doubles = false, extraPercent = 0),
                BridgesLevel(side = 7, islandPercent = 15, doubles = true, extraPercent = 0),
                BridgesLevel(side = 9, islandPercent = 18, doubles = true, extraPercent = 10),
                BridgesLevel(side = 11, islandPercent = 20, doubles = true, extraPercent = 20),
                BridgesLevel(side = 13, islandPercent = 22, doubles = true, extraPercent = 30),
            )
    }

    @Test
    fun `same seed yields same puzzle for any seed level and side`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), levels, sides) { seed, level, side ->
                generate(level, seed, side) shouldBe generate(level, seed, side)
                val hidden = BridgesGame.levelFor(level).side
                game.generate(level, seed) shouldBe generate(level, seed, hidden)
            }
        }
    }
}
