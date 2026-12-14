package dev.game.core.games.flashmines

import dev.game.core.grid.Cell

/** Orthogonal movement and BFS reachability rules for flash mines. */
object FlashMinesRules {
    /** Whether [a] and [b] are orthogonally adjacent. */
    fun isAdjacent(
        a: Cell,
        b: Cell,
    ): Boolean = TODO()

    /** Whether a safe orthogonal path exists from [start] to row `side - 1` avoiding [mines]. */
    fun hasSafePath(
        side: Int,
        start: Cell,
        mines: Set<Cell>,
    ): Boolean = TODO()

    /** Shortest safe orthogonal path from [start] to row `side - 1`, or null if none exists. */
    fun findSafePath(
        side: Int,
        start: Cell,
        mines: Set<Cell>,
    ): List<Cell>? = TODO()
}
