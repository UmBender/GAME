package dev.game.core.games.minesweeper

import dev.game.core.grid.Cell

/** Opening cells: a zero opens its region. */
object MinesRules {
    /** [open] plus [cell] and, when it is a zero, its whole region. */
    fun reveal(
        board: MinesBoard,
        cell: Cell,
        open: Set<Cell>,
    ): Set<Cell> = TODO()
}

/** The logic-only solver of ADR-T34-1: single cell, subset and total count rules. */
object MinesSolver {
    /** The open cells after applying the rules from [open] until nothing changes. */
    fun solve(
        board: MinesBoard,
        open: Set<Cell>,
    ): Set<Cell> = TODO()
}

/** Draws fields the solver clears, within [ATTEMPT_BUDGET] (ADR-T34-1). */
object MinesGenerator {
    const val ATTEMPT_BUDGET = 2000

    fun generate(
        size: MinesSize,
        seed: Long,
        budget: Int = ATTEMPT_BUDGET,
    ): MinesLayout = TODO()
}
