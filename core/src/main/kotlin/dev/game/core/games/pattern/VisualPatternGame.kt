package dev.game.core.games.pattern

import dev.game.core.Rng
import dev.game.core.game.Category
import dev.game.core.game.Game
import dev.game.core.game.GameInfo
import dev.game.core.game.GameOption
import dev.game.core.game.Outcome
import dev.game.core.grid.Cell

/** Visual pattern: painted cells show briefly and the player paints them back (T08). */
class VisualPatternGame : Game<VisualPatternParams, VisualPatternState, VisualPatternAction> {
    override val info: GameInfo =
        GameInfo(
            "visual-pattern",
            "Padrão visual",
            Category.MEMORY,
            maxLevel = MAX_LEVEL,
            options =
                listOf(
                    GameOption(
                        id = "side",
                        label = "Lado",
                        values = (3..8).toList(),
                        fromLevel = ::sideFor,
                    ),
                ),
        )

    override fun generate(
        level: Int,
        seed: Long,
    ): VisualPatternParams {
        val side = sideFor(level)
        val count = cellsFor(level)
        val rng = Rng(seed)
        val axis = if (level % 2 == 0) PatternAxis.entries[rng.nextInt(0, PatternAxis.entries.lastIndex)] else null
        val pattern =
            if (axis == null) {
                rng.pick(allCells(side), count).toSet()
            } else {
                symmetric(rng, axis, side, count)
            }
        return VisualPatternParams(level, seed, side, pattern, axis)
    }

    override fun apply(
        state: VisualPatternState,
        action: VisualPatternAction,
    ): VisualPatternState {
        require(outcome(state) == Outcome.Playing) { "the match is over" }
        return when (action) {
            is VisualPatternAction.Toggle -> {
                toggle(state, action.cell)
            }

            VisualPatternAction.Confirm -> {
                require(!state.confirmed) { "the answer is already confirmed" }
                state.copy(confirmed = true)
            }

            VisualPatternAction.Finish -> {
                require(state.confirmed) { "there is no review to leave" }
                state.copy(finished = true)
            }
        }
    }

    override fun outcome(state: VisualPatternState): Outcome =
        when {
            state.finished -> Outcome.Lost
            state.confirmed && state.errors == 0 -> Outcome.Won
            else -> Outcome.Playing
        }

    override fun metrics(state: VisualPatternState): Map<String, Int> =
        mapOf(
            "Lado" to state.side,
            "Células" to state.pattern.size,
            "Erros" to state.errors,
        )

    private fun toggle(
        state: VisualPatternState,
        cell: Cell,
    ): VisualPatternState {
        require(!state.confirmed) { "nothing can be painted during the review" }
        require(cell.row in 0 until state.side && cell.col in 0 until state.side) {
            "cell (${cell.row}, ${cell.col}) is outside the ${state.side} × ${state.side} grid"
        }
        val painted = if (cell in state.painted) state.painted - cell else state.painted + cell
        return state.copy(painted = painted)
    }

    companion object {
        private const val MAX_LEVEL = 12
        private const val SMALLEST_SIDE = 3
        private const val LONGEST_EXPOSURE = 1500L
        private const val EXPOSURE_RANGE = 700L
        private val CELLS_BY_LEVEL = listOf(3, 4, 5, 6, 9, 11, 14, 16, 20, 24, 28, 32)

        /** The side of the grid at [level]: 3 to 8. */
        fun sideFor(level: Int): Int {
            requireLevel(level)
            return SMALLEST_SIDE + (level - 1) / 2
        }

        /** How many cells [level] paints. */
        fun cellsFor(level: Int): Int {
            requireLevel(level)
            return CELLS_BY_LEVEL[level - 1]
        }

        /** How long [level] shows the pattern: 1500 ms down to 800 ms. */
        fun exposureMillisFor(level: Int): Long {
            requireLevel(level)
            return LONGEST_EXPOSURE - EXPOSURE_RANGE * (level - 1) / (MAX_LEVEL - 1)
        }

        private fun requireLevel(level: Int) {
            require(level in 1..MAX_LEVEL) { "level must be in 1..$MAX_LEVEL: $level" }
        }

        private fun allCells(side: Int): List<Cell> = List(side * side) { Cell(it / side, it % side) }

        /**
         * [count] cells that mirror each other on [axis]: some cells of the
         * middle line (odd sides only, as many as keep the rest even) and
         * pairs across it.
         */
        private fun symmetric(
            rng: Rng,
            axis: PatternAxis,
            side: Int,
            count: Int,
        ): Set<Cell> {
            val (middle, others) = allCells(side).partition { axis.mirror(it, side) == it }
            // One cell of each pair: the one that comes first in row-major order.
            val halves =
                others.filter {
                    val twin = axis.mirror(it, side)
                    it.row * side + it.col < twin.row * side + twin.col
                }
            val middleCounts =
                (0..minOf(middle.size, count)).filter { (count - it) % 2 == 0 && (count - it) / 2 <= halves.size }
            val onMiddle = middleCounts[rng.nextInt(0, middleCounts.lastIndex)]
            val pairs = rng.pick(halves, (count - onMiddle) / 2)
            return (rng.pick(middle, onMiddle) + pairs + pairs.map { axis.mirror(it, side) }).toSet()
        }

        /** [count] distinct items: the first [count] of a partial Fisher–Yates shuffle. */
        private fun <T> Rng.pick(
            items: List<T>,
            count: Int,
        ): List<T> {
            val shuffled = items.toMutableList()
            for (index in 0 until count) {
                val other = nextInt(index, shuffled.lastIndex)
                shuffled[index] = shuffled[other].also { shuffled[other] = shuffled[index] }
            }
            return shuffled.take(count)
        }
    }
}
