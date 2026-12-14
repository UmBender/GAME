package dev.game.core.games.blindmaze

import dev.game.core.grid.Cell

/** Orthogonal adjacency, wall lookup, spanning-tree validation, and BFS pathfinding for blind maze. */
object BlindMazeRules {
    /** Whether [a] and [b] are orthogonally adjacent. */
    fun isAdjacent(
        a: Cell,
        b: Cell,
    ): Boolean = TODO()

    /** Whether an interior wall in [walls] separates adjacent cells [a] and [b]. */
    fun hasWall(
        walls: Set<MazeWall>,
        a: Cell,
        b: Cell,
    ): Boolean = TODO()

    /** Whether [walls] forms a spanning-tree perfect maze on a [side] × [side] grid. */
    fun isPerfectMaze(
        side: Int,
        walls: Set<MazeWall>,
    ): Boolean = TODO()

    /** Shortest open path from [start] to [goal] on a [side] × [side] grid avoiding [walls], or null if none. */
    fun findPath(
        side: Int,
        start: Cell,
        goal: Cell,
        walls: Set<MazeWall>,
    ): List<Cell>? = TODO()
}
