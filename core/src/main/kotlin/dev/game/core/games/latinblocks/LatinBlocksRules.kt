package dev.game.core.games.latinblocks

import dev.game.core.grid.Grid
import dev.game.core.latin.BlockShape

/** The answer checker: it checks the rules, not the generator's solution (T25). */
object LatinBlocksRules {
    /** Whether [values] is full, with digits in `1..N`, keeps the [givens] and repeats nothing. */
    fun solves(
        givens: Grid<Int?>,
        values: Grid<Int?>,
        blocks: BlockShape,
    ): Boolean = TODO()
}
