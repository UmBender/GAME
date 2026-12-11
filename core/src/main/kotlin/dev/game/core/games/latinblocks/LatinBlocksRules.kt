package dev.game.core.games.latinblocks

import dev.game.core.grid.Grid
import dev.game.core.latin.BlockShape
import dev.game.core.latin.LatinRules

/** The answer checker: it checks the rules, not the generator's solution (T25). */
object LatinBlocksRules {
    /** Whether [values] is full, with digits in `1..N`, keeps the [givens] and repeats nothing. */
    fun solves(
        givens: Grid<Int?>,
        values: Grid<Int?>,
        blocks: BlockShape,
    ): Boolean =
        values.cells.all { cell ->
            val value = values[cell]
            value != null && value in 1..blocks.size && (givens[cell] ?: value) == value
        } && LatinRules.conflicts(values, blocks).isEmpty()
}
