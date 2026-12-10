package dev.game.core.games.latinblocks

import dev.game.core.PropConfig
import dev.game.core.game.Outcome
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.element
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.long
import io.kotest.property.checkAll
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Test

class LatinBlocksGeneratorPropTest {
    private val game = LatinBlocksGame()
    private val levels = Arb.int(1, 5)
    private val sizes = Arb.element(4, 6, 9)

    @Test
    fun `givens agree with a valid answer for any seed level and size`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), levels, sizes) { seed, level, size ->
                val params = game.generate(level, seed, mapOf("size" to size))
                val start = params.initialState
                val answer = params.solution.map { _, digit -> digit as Int? }

                params.level shouldBe level
                params.seed shouldBe seed
                params.blocks shouldBe LatinBlocksGame.blocksFor(size)
                listOf(params.givens.rows, params.givens.cols) shouldBe listOf(size, size)
                params.givens.cells.forEach { cell ->
                    params.givens[cell]?.let { it shouldBe params.solution[cell] }
                }
                start.givens shouldBe params.givens
                start.values shouldBe params.givens
                LatinBlocksRules.solves(params.givens, answer, params.blocks) shouldBe true
                game.outcome(start) shouldBe Outcome.Playing
                game.outcome(start.copy(values = answer)) shouldBe Outcome.Won
            }
        }
    }

    @Test
    fun `given count follows the level for any seed level and size`() {
        val percents = listOf(60, 50, 45, 38, 32)
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), levels, sizes) { seed, level, size ->
                val givens = game.generate(level, seed, mapOf("size" to size)).givens

                givens.cells.count { givens[it] != null } shouldBe size * size * percents[level - 1] / 100
            }
        }
    }

    @Test
    fun `same seed yields same puzzle for any seed level and size`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), levels, sizes) { seed, level, size ->
                val options = mapOf("size" to size)

                game.generate(level, seed, options) shouldBe game.generate(level, seed, options)
            }
        }
    }
}
