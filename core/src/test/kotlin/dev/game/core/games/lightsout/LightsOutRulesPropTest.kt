package dev.game.core.games.lightsout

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

class LightsOutRulesPropTest {
    private val sides = Arb.int(1, MAX_SIDE)

    /** A [rows] × [cols] board with lights drawn from [rng]. */
    private fun board(
        rng: Rng,
        rows: Int,
        cols: Int,
    ): Grid<Boolean> = Grid.of(rows, cols) { rng.nextInt(0, 1) == 1 }

    private fun cell(
        rng: Rng,
        board: Grid<Boolean>,
    ): Cell = Cell(rng.nextInt(0, board.rows - 1), rng.nextInt(0, board.cols - 1))

    @Test
    fun `tapping a cell twice restores the board for any board and cell`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), sides, sides) { seed, rows, cols ->
                val rng = Rng(seed)
                val start = board(rng, rows, cols)
                val cell = cell(rng, start)

                val twice = LightsOutRules.tap(LightsOutRules.tap(start, cell), cell)

                twice shouldBe start
            }
        }
    }

    @Test
    fun `order of taps does not change the board for any board and taps`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), sides, sides, Arb.int(0, MAX_TAPS)) { seed, rows, cols, count ->
                val rng = Rng(seed)
                val start = board(rng, rows, cols)
                val taps = List(count) { cell(rng, start) }
                val shuffled = shuffle(taps, rng)

                val inOrder = taps.fold(start, LightsOutRules::tap)
                val inOtherOrder = shuffled.fold(start, LightsOutRules::tap)

                inOtherOrder shouldBe inOrder
            }
        }
    }

    /** [items] in an order drawn from [rng] (Fisher–Yates). */
    private fun <T> shuffle(
        items: List<T>,
        rng: Rng,
    ): List<T> {
        val result = items.toMutableList()
        for (last in result.indices.reversed()) {
            val other = rng.nextInt(0, last)
            result[last] = result[other].also { result[other] = result[last] }
        }
        return result
    }

    private companion object {
        const val MAX_SIDE = 7
        const val MAX_TAPS = 20
    }
}
