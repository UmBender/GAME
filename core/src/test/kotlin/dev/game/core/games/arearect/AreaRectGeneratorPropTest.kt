package dev.game.core.games.arearect

import dev.game.core.PropConfig
import dev.game.core.game.Outcome
import dev.game.core.grid.Cell
import io.kotest.matchers.ints.shouldBeInRange
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.element
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.long
import io.kotest.property.checkAll
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Test

class AreaRectGeneratorPropTest {
    private val game = AreaRectGame()
    private val levels = Arb.int(1, 5)
    private val sides = Arb.element(5, 6, 7, 8)

    @Test
    fun `partition covers grid with valid area clues for any seed level and side`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), levels, sides) { seed, level, side ->
                val params = game.generate(level, seed, mapOf(AreaRectGame.SIDE to side))
                val maxArea = AreaRectGame.maxAreaForLevel(level)

                params.level shouldBe level
                params.seed shouldBe seed
                listOf(params.clues.rows, params.clues.cols) shouldBe listOf(side, side)

                params.solution.forEach { rect ->
                    AreaRectRules.isInside(rect, side, side) shouldBe true
                    rect.area shouldBeInRange 2..maxArea
                    val cluesInRect = AreaRectRules.clueCellsIn(rect, params.clues)
                    cluesInRect.size shouldBe 1
                    params.clues[cluesInRect.single()] shouldBe rect.area
                }

                params.clues.cells.forEach { cell ->
                    params.solution.count { cell in it } shouldBe 1
                }
                params.clues.cells.count { params.clues[it] != null } shouldBe params.solution.size
                AreaRectRules.solves(params.clues, params.solution) shouldBe true

                val start = params.initialState
                game.outcome(start) shouldBe Outcome.Playing
                val solved =
                    params.solution.fold(start) { state, rect ->
                        game.apply(
                            state,
                            AreaRectAction.Place(Cell(rect.top, rect.left), Cell(rect.bottom, rect.right)),
                        )
                    }
                game.outcome(solved) shouldBe Outcome.Won
            }
        }
    }

    @Test
    fun `same seed yields same puzzle for any seed level and side`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), levels, sides) { seed, level, side ->
                val options = mapOf(AreaRectGame.SIDE to side)

                game.generate(level, seed, options) shouldBe game.generate(level, seed, options)
            }
        }
    }
}
