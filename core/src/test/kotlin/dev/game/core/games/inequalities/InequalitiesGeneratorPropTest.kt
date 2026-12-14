package dev.game.core.games.inequalities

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
import kotlin.math.abs

class InequalitiesGeneratorPropTest {
    private val game = InequalitiesGame()
    private val levels = Arb.int(1, 5)
    private val sizes = Arb.element(4, 5, 6, 7)

    @Test
    fun `givens and clues agree with solution for any seed level and size`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), levels, sizes) { seed, level, size ->
                val params = game.generate(level, seed, mapOf(InequalitiesGame.SIZE to size))
                val start = params.initialState
                val answer = params.solution.map { _, digit -> digit as Int? }

                params.level shouldBe level
                params.seed shouldBe seed
                listOf(params.givens.rows, params.givens.cols) shouldBe listOf(size, size)
                listOf(params.solution.rows, params.solution.cols) shouldBe listOf(size, size)
                params.givens.cells.forEach { cell ->
                    params.givens[cell]?.let { it shouldBe params.solution[cell] }
                }
                params.clues.forEach { clue ->
                    (clue.smaller in params.solution) shouldBe true
                    (clue.larger in params.solution) shouldBe true
                    val dist = abs(clue.smaller.row - clue.larger.row) + abs(clue.smaller.col - clue.larger.col)
                    dist shouldBe 1
                    (params.solution[clue.smaller] < params.solution[clue.larger]) shouldBe true
                }
                params.clues
                    .map { setOf(it.smaller, it.larger) }
                    .toSet()
                    .size shouldBe params.clues.size
                start.givens shouldBe params.givens
                start.values shouldBe params.givens
                start.clues shouldBe params.clues
                InequalitiesRules.solves(params.givens, answer, params.clues) shouldBe true
                game.outcome(start) shouldBe Outcome.Playing
                game.outcome(start.copy(values = answer)) shouldBe Outcome.Won
            }
        }
    }

    @Test
    fun `given and clue counts follow the level for any seed level and size`() {
        val givenPercents = listOf(30, 22, 15, 10, 5)
        val cluePercents = listOf(50, 42, 35, 30, 25)
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), levels, sizes) { seed, level, size ->
                val params = game.generate(level, seed, mapOf(InequalitiesGame.SIZE to size))
                val totalPairs = 2 * size * (size - 1)

                params.givens.cells.count { params.givens[it] != null } shouldBe
                    size * size * givenPercents[level - 1] / 100
                params.clues.size shouldBe totalPairs * cluePercents[level - 1] / 100
            }
        }
    }

    @Test
    fun `same seed yields same puzzle for any seed level and size`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), levels, sizes) { seed, level, size ->
                val options = mapOf(InequalitiesGame.SIZE to size)

                game.generate(level, seed, options) shouldBe game.generate(level, seed, options)
            }
        }
    }
}
