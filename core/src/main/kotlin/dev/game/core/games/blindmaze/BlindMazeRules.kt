package dev.game.core.games.blindmaze

import dev.game.core.grid.Cell
import kotlin.math.abs

/** Orthogonal adjacency, wall lookup, spanning-tree validation, and BFS pathfinding for blind maze. */
object BlindMazeRules {
    /** Whether [a] and [b] are orthogonally adjacent. */
    fun isAdjacent(
        a: Cell,
        b: Cell,
    ): Boolean = abs(a.row - b.row) + abs(a.col - b.col) == 1

    /** Whether an interior wall in [walls] separates adjacent cells [a] and [b]. */
    fun hasWall(
        walls: Set<MazeWall>,
        a: Cell,
        b: Cell,
    ): Boolean = isAdjacent(a, b) && MazeWall.between(a, b) in walls

    /** Whether [walls] forms a spanning-tree perfect maze on a [side] × [side] grid. */
    fun isPerfectMaze(
        side: Int,
        walls: Set<MazeWall>,
    ): Boolean {
        val validShape =
            side > 0 &&
                walls.size == (side - 1) * (side - 1) &&
                walls.all { isInside(it.first, side) && isInside(it.second, side) }
        return validShape && reachableCount(side, Cell(0, 0), walls) == side * side
    }

    /** Shortest open path from [start] to [goal] on a [side] × [side] grid avoiding [walls], or null if none. */
    fun findPath(
        side: Int,
        start: Cell,
        goal: Cell,
        walls: Set<MazeWall>,
    ): List<Cell>? =
        when {
            side <= 0 || !isInside(start, side) || !isInside(goal, side) -> null
            start == goal -> listOf(start)
            else -> bfsPath(side, start, goal, walls)
        }

    /** Orthogonal neighbors of [cell] inside a [side] × [side] grid. */
    internal fun orthogonalNeighbors(
        cell: Cell,
        side: Int,
    ): List<Cell> =
        buildList(capacity = 4) {
            if (cell.row + 1 < side) add(Cell(cell.row + 1, cell.col))
            if (cell.col > 0) add(Cell(cell.row, cell.col - 1))
            if (cell.col + 1 < side) add(Cell(cell.row, cell.col + 1))
            if (cell.row > 0) add(Cell(cell.row - 1, cell.col))
        }

    private fun bfsPath(
        side: Int,
        start: Cell,
        goal: Cell,
        walls: Set<MazeWall>,
    ): List<Cell>? {
        val queue = ArrayDeque<Cell>()
        val parent = HashMap<Cell, Cell?>()
        queue.addLast(start)
        parent[start] = null

        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()
            val openNeighbors =
                orthogonalNeighbors(current, side).filter { it !in parent && !hasWall(walls, current, it) }
            for (next in openNeighbors) {
                parent[next] = current
                if (next == goal) return reconstructPath(next, parent)
                queue.addLast(next)
            }
        }
        return null
    }

    private fun reachableCount(
        side: Int,
        start: Cell,
        walls: Set<MazeWall>,
    ): Int {
        val visited = HashSet<Cell>()
        val queue = ArrayDeque<Cell>()
        visited.add(start)
        queue.addLast(start)

        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()
            val openNeighbors =
                orthogonalNeighbors(current, side).filter { it !in visited && !hasWall(walls, current, it) }
            for (next in openNeighbors) {
                visited.add(next)
                queue.addLast(next)
            }
        }
        return visited.size
    }

    private fun isInside(
        cell: Cell,
        side: Int,
    ): Boolean = cell.row in 0 until side && cell.col in 0 until side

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
