package dev.game.core.latin

import dev.game.core.grid.Cell
import dev.game.core.grid.Grid

/** The row, column and block rules of a partly filled latin square. */
object LatinRules {
    /** Every filled cell whose digit appears again in its row, column or block. */
    fun conflicts(
        grid: Grid<Int?>,
        blocks: BlockShape? = null,
    ): Set<Cell> = TODO()
}
