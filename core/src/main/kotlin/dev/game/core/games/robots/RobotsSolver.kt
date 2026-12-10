package dev.game.core.games.robots

import dev.game.core.grid.Cell

/** Breadth-first search over the positions of every robot. */
object RobotsSolver {
    /** The fewest moves that stop robot 0 on [target], or null when more than [maxMoves] are needed. */
    fun solve(
        board: RobotsBoard,
        robots: List<Cell>,
        target: Cell,
        maxMoves: Int,
    ): List<RobotMove>? = TODO()

    /** Every cell robot 0 can stop on within [maxMoves], each with a shortest way there. */
    fun reachable(
        board: RobotsBoard,
        robots: List<Cell>,
        maxMoves: Int,
    ): Map<Cell, List<RobotMove>> = TODO()
}
