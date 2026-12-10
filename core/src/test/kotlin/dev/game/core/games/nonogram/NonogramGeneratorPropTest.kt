package dev.game.core.games.nonogram

import dev.game.core.PropConfig
import dev.game.core.game.Outcome
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.element
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.long
import io.kotest.property.checkAll
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Test

class NonogramGeneratorPropTest {
    private val game = NonogramGame()
    private val levels = Arb.int(1, 5)
    private val sides = Arb.element(5, 10, 15)

    private fun generate(
        level: Int,
        seed: Long,
        side: Int,
    ) = game.generate(level, seed, mapOf("side" to side))

    private fun marksOf(params: NonogramParams) =
        params.solution.map { _, filled -> if (filled) Mark.FILLED else Mark.EMPTY }

    @Test
    fun `answer matches its clues for any seed level and side`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), levels, sides) { seed, level, side ->
                val params = generate(level, seed, side)
                val start = params.initialState
                val answer = marksOf(params)

                params.level shouldBe level
                params.seed shouldBe seed
                listOf(params.solution.rows, params.solution.cols) shouldBe listOf(side, side)
                start.rowClues shouldBe NonogramRules.rowClues(answer)
                start.colClues shouldBe NonogramRules.colClues(answer)
                start.marks.cells
                    .all { start.marks[it] == Mark.EMPTY }
                    .shouldBeTrue()
                game.outcome(start) shouldBe Outcome.Playing
                NonogramRules.solves(answer, start.rowClues, start.colClues).shouldBeTrue()
                game.outcome(start.copy(marks = answer)) shouldBe Outcome.Won
            }
        }
    }

    @Test
    fun `filled count follows the level density for any seed level and side`() {
        val densities = listOf(65, 60, 55, 50, 45)
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), levels, sides) { seed, level, side ->
                val rows = generate(level, seed, side).solution.toRows()

                rows.sumOf { row -> row.count { it } } shouldBe side * side * densities[level - 1] / 100
                rows.all { row -> row.any { it } }.shouldBeTrue()
                (0 until side).all { col -> rows.any { it[col] } }.shouldBeTrue()
            }
        }
    }

    @Test
    fun `same seed yields same puzzle for any seed level and side`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), levels, sides) { seed, level, side ->
                generate(level, seed, side) shouldBe generate(level, seed, side)
            }
        }
    }
}
