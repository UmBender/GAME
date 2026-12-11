package dev.game.core.games.sums

import dev.game.core.PropConfig
import dev.game.core.game.Outcome
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.ints.shouldBeInRange
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.long
import io.kotest.property.checkAll
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Test

class SumsGeneratorPropTest {
    private val game = SumsGame()
    private val levels = Arb.int(1, game.info.maxLevel)

    @Test
    fun `solution matches every target for any seed and level`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), levels) { seed, level ->
                val params = game.generate(level, seed)
                val start = params.initialState

                SumsRules.solves(params.numbers, params.solution, start.rowTargets, start.colTargets).shouldBeTrue()
                game.outcome(start.copy(on = params.solution)) shouldBe Outcome.Won
            }
        }
    }

    @Test
    fun `board fits the level and never starts solved for any seed and level`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), levels) { seed, level ->
                val params = game.generate(level, seed)
                val rules = SumsGame.levelFor(level)
                val start = params.initialState

                params.level shouldBe level
                params.seed shouldBe seed
                listOf(params.numbers.rows, params.numbers.cols) shouldBe listOf(rules.side, rules.side)
                listOf(params.solution.rows, params.solution.cols) shouldBe listOf(rules.side, rules.side)
                val lowest = if (rules.negatives) -rules.maxNumber else 1
                params.numbers.cells.forEach { cell ->
                    params.numbers[cell] shouldBeInRange lowest..rules.maxNumber
                    params.numbers[cell] shouldNotBe 0
                }
                start.numbers shouldBe params.numbers
                start.on.cells
                    .all { start.on[it] }
                    .shouldBeTrue()
                start.toggles shouldBe 0
                game.outcome(start) shouldBe Outcome.Playing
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

    @Test
    fun `last levels draw negative numbers`() {
        listOf(4, 5).forEach { level ->
            val numbers = game.generate(level, seed = 1L).numbers

            numbers.cells.any { numbers[it] < 0 }.shouldBeTrue()
        }
    }

    @Test
    fun `level outside the table is an error`() {
        shouldThrow<IllegalArgumentException> { game.generate(0, seed = 1L) }
        shouldThrow<IllegalArgumentException> { game.generate(6, seed = 1L) }
    }
}
