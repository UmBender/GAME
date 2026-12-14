package dev.game.core.games.flashmines

import dev.game.core.grid.Cell
import kotlin.math.abs

/** Orthogonal movement and BFS reachability rules for flash mines. */
object FlashMinesRules {
    /** Whether [a] and [b] are orthogonally adjacent. */
    fun isAdjacent(
        a: Cell,
        b: Cell,
    ): Boolean = abs(a.row - b.row) + abs(a.col - b.col) == 1

    /** Whether a safe orthogonal path exists from [start] to row `side - 1` avoiding [mines]. */
    fun hasSafePath(
        side: Int,
        start: Cell,
        mines: Set<Cell>,
    ): Boolean = findSafePath(side, start, mines) != null

    /** Shortest safe orthogonal path from [start] to row `side - 1`, or null if none exists. */
    fun findSafePath(
        side: Int,
        start: Cell,
        mines: Set<Cell>,
    ): List<Cell>? =
        when {
            side <= 0 || !isInside(start, side) || start in mines -> null
            start.row == side - 1 -> listOf(start)
            else -> bfsPath(side, start, mines)
        }

    private fun bfsPath(
        side: Int,
        start: Cell,
        mines: Set<Cell>,
    ): List<Cell>? {
        val queue = ArrayDeque<Cell>()
        val parent = HashMap<Cell, Cell?>()
        queue.addLast(start)
        parent[start] = null

        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()
            val candidates = orthogonalNeighbors(current, side).filter { it !in mines && it !in parent }
            for (next in candidates) {
                parent[next] = current
                if (next.row == side - 1) return reconstructPath(next, parent)
                queue.addLast(next)
            }
        }
        return null
    }

    private fun isInside(
        cell: Cell,
        side: Int,
    ): Boolean = cell.row in 0 until side && cell.col in 0 until side

    private fun orthogonalNeighbors(
        cell: Cell,
        side: Int,
    ): List<Cell> =
        buildList(capacity = 4) {
            if (cell.row + 1 < side) add(Cell(cell.row + 1, cell.col))
            if (cell.col > 0) add(Cell(cell.row, cell.col - 1))
            if (cell.col + 1 < side) add(Cell(cell.row, cell.col + 1))
            if (cell.row > 0) add(Cell(cell.row - 1, cell.col))
        }

    private fun reconstructPath(
        goal: Cell,
        parent: Map<Cell, Cell?>,
    ): List<Cell> {
        val reversed = ArrayList<Cell>()
        var cursor: Cell? = goal
        while (cursor != null) {
            reversed.add(cursor)
            cursor = parent[cursor]
        }
        reversed.reverse()
        return reversed
    }
}
