package dev.game.core.games.robots

import dev.game.core.grid.Cell

/** How robots slide. */
object RobotsRules {
    /** Where the robot at index [robot] stops: before a wall, another robot or the edge. */
    fun slide(
        board: RobotsBoard,
        robots: List<Cell>,
        robot: Int,
        direction: Direction,
    ): Cell = TODO()
}
