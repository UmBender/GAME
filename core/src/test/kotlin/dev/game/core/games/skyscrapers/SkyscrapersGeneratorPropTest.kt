package dev.game.core.games.skyscrapers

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

class SkyscrapersGeneratorPropTest {
    private val game = SkyscrapersGame()
    private val levels = Arb.int(1, 5)
    private val sizes = Arb.element(4, 5, 6)

    @Test
    fun `clues and givens agree with solution for any seed level and size`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), levels, sizes) { seed, level, size ->
                val params = game.generate(level, seed, mapOf(SkyscrapersGame.SIZE to size))
                val start = params.initialState
                val answer = params.solution.map { _, digit -> digit as Int? }
                val expectedClues = SkyscrapersRules.allClues(params.solution)

                params.level shouldBe level
                params.seed shouldBe seed
                listOf(params.givens.rows, params.givens.cols) shouldBe listOf(size, size)
                listOf(params.solution.rows, params.solution.cols) shouldBe listOf(size, size)
                params.givens.cells.forEach { cell ->
                    params.givens[cell]?.let { it shouldBe params.solution[cell] }
                }
                listOf(
                    params.clues.top to expectedClues.top,
                    params.clues.bottom to expectedClues.bottom,
                    params.clues.left to expectedClues.left,
                    params.clues.right to expectedClues.right,
                ).forEach { (revealed, expected) ->
                    revealed.size shouldBe size
                    revealed.forEachIndexed { index, clue ->
                        clue?.let { it shouldBe expected[index] }
                    }
                }
                start.givens shouldBe params.givens
                start.values shouldBe params.givens
                start.clues shouldBe params.clues
                SkyscrapersRules.solves(params.givens, answer, params.clues) shouldBe true
                game.outcome(start) shouldBe Outcome.Playing
                game.outcome(start.copy(values = answer)) shouldBe Outcome.Won
            }
        }
    }

    @Test
    fun `given and clue counts follow the level for any seed level and size`() {
        val givenPercents = listOf(20, 0, 0, 0, 0)
        val cluePercents = listOf(100, 100, 85, 70, 55)
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), levels, sizes) { seed, level, size ->
                val params = game.generate(level, seed, mapOf(SkyscrapersGame.SIZE to size))
                val revealedClues =
                    listOf(
                        params.clues.top,
                        params.clues.bottom,
                        params.clues.left,
                        params.clues.right,
                    ).sumOf { side -> side.count { it != null } }

                params.givens.cells.count { params.givens[it] != null } shouldBe
                    size * size * givenPercents[level - 1] / 100
                revealedClues shouldBe 4 * size * cluePercents[level - 1] / 100
            }
        }
    }

    @Test
    fun `same seed yields same puzzle for any seed level and size`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), levels, sizes) { seed, level, size ->
                val options = mapOf(SkyscrapersGame.SIZE to size)

                game.generate(level, seed, options) shouldBe game.generate(level, seed, options)
            }
        }
    }
}
