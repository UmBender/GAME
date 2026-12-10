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
    ): Cell {
        var stop = robots[robot]
        while (!isClosed(board, stop, direction)) {
            val next = Cell(stop.row + direction.rows, stop.col + direction.cols)
            if (next in robots) break
            stop = next
        }
        return stop
    }

    /** Whether a wall or the edge keeps a robot on [cell] from stepping in [direction]. */
    internal fun isClosed(
        board: RobotsBoard,
        cell: Cell,
        direction: Direction,
    ): Boolean =
        when (direction) {
            Direction.UP -> cell.row == 0 || Cell(cell.row - 1, cell.col) in board.wallsBelow
            Direction.DOWN -> cell.row == board.side - 1 || cell in board.wallsBelow
            Direction.LEFT -> cell.col == 0 || Cell(cell.row, cell.col - 1) in board.wallsRight
            Direction.RIGHT -> cell.col == board.side - 1 || cell in board.wallsRight
        }
}

/** How many rows one step in this direction advances. */
internal val Direction.rows: Int
    get() =
        when (this) {
            Direction.UP -> -1
            Direction.DOWN -> 1
            Direction.LEFT, Direction.RIGHT -> 0
        }

/** How many columns one step in this direction advances. */
internal val Direction.cols: Int
    get() =
        when (this) {
            Direction.LEFT -> -1
            Direction.RIGHT -> 1
            Direction.UP, Direction.DOWN -> 0
        }
