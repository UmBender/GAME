package dev.game.core.latin

import dev.game.core.grid.Cell
import dev.game.core.grid.Grid

/** The row, column and block rules of a partly filled latin square. */
object LatinRules {
    /** Every filled cell whose digit appears again in its row, column or block. */
    fun conflicts(
        grid: Grid<Int?>,
        blocks: BlockShape? = null,
    ): Set<Cell> =
        grid.cells
            .filter { grid[it] != null }
            .groupBy { grid[it] }
            .values
            .flatMap { same -> same.filter { cell -> same.any { it != cell && share(cell, it, blocks) } } }
            .toSet()

    private fun share(
        a: Cell,
        b: Cell,
        blocks: BlockShape?,
    ): Boolean =
        a.row == b.row ||
            a.col == b.col ||
            (blocks != null && a.row / blocks.rows == b.row / blocks.rows && a.col / blocks.cols == b.col / blocks.cols)
}
