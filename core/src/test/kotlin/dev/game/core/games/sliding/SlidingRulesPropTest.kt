package dev.game.core.games.sliding

import dev.game.core.PropConfig
import dev.game.core.Rng
import dev.game.core.grid.Cell
import dev.game.core.grid.Grid
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.long
import io.kotest.property.checkAll
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Test

class SlidingRulesPropTest {
    private val sides = Arb.int(2, MAX_SIDE)

    /** A [side] × [side] board holding `0..side²−1` in an order drawn from [rng], solvable or not. */
    private fun board(
        rng: Rng,
        side: Int,
    ): Grid<Int> {
        val values = MutableList(side * side) { it }
        for (last in values.indices.reversed()) {
            val other = rng.nextInt(0, last)
            values[last] = values[other].also { values[other] = values[last] }
        }
        return Grid.of(side, side) { values[it.row * side + it.col] }
    }

    /** A cell in the row or the column of the empty cell of [board], other than the empty cell. */
    private fun inLine(
        rng: Rng,
        board: Grid<Int>,
    ): Cell {
        val empty = SlidingRules.empty(board)
        val others = (0 until board.cols).filter { it != empty.col }
        val index = others[rng.nextInt(0, others.size - 1)]
        return if (rng.nextInt(0, 1) == 0) Cell(empty.row, index) else Cell(index, empty.col)
    }

    @Test
    fun `a slide and the tap back restore the board for any board and cell`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), sides) { seed, side ->
                val rng = Rng(seed)
                val start = board(rng, side)
                val empty = SlidingRules.empty(start)
                val cell = inLine(rng, start)

                val slid = SlidingRules.slide(start, cell)

                SlidingRules.empty(slid) shouldBe cell
                SlidingRules.slide(slid, empty) shouldBe start
            }
        }
    }

    @Test
    fun `a tap keeps solvability for any board and cell`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), sides) { seed, side ->
                val rng = Rng(seed)
                val start = board(rng, side)
                val cell = Cell(rng.nextInt(0, side - 1), rng.nextInt(0, side - 1))

                val after = SlidingRules.slide(start, cell)

                after.cells.map { after[it] }.sorted() shouldBe (0 until side * side).toList()
                SlidingRules.isSolvable(after) shouldBe SlidingRules.isSolvable(start)
            }
        }
    }

    private companion object {
        const val MAX_SIDE = 6
    }
}
