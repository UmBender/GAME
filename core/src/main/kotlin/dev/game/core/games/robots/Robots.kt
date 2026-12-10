package dev.game.core.games.robots

import dev.game.core.game.GameParams
import dev.game.core.grid.Cell

/** The four ways a robot slides. */
enum class Direction { UP, DOWN, LEFT, RIGHT }

/**
 * A [side] × [side] board with walls between cells: [wallsRight] holds the
 * cells with a wall on their right, [wallsBelow] those with a wall under them.
 */
data class RobotsBoard(
    val side: Int,
    val wallsRight: Set<Cell>,
    val wallsBelow: Set<Cell>,
)

/** One slide of the robot at index [robot]; robot 0 is the one that must reach the target. */
data class RobotMove(
    val robot: Int,
    val direction: Direction,
)

/** A row of the level table: how many [robots] and the range of the minimum moves. */
data class RobotsLevel(
    val robots: Int,
    val par: IntRange,
)

/** A generated match: the board, the starting [robots], the [target], its [par] and one minimal [solution]. */
data class RobotsParams(
    override val level: Int,
    override val seed: Long,
    val board: RobotsBoard,
    val robots: List<Cell>,
    val target: Cell,
    val par: Int,
    val solution: List<RobotMove>,
) : GameParams<RobotsState> {
    override val initialState: RobotsState get() = RobotsState(board, robots, target, par)
}

/**
 * A match in progress. [history] holds the positions before each move of
 * the current path; [moves] counts every move, undone ones included.
 */
data class RobotsState(
    val board: RobotsBoard,
    val start: List<Cell>,
    val target: Cell,
    val par: Int,
    val robots: List<Cell> = start,
    val history: List<List<Cell>> = emptyList(),
    val moves: Int = 0,
    val gaveUp: Boolean = false,
)

/** What the player can do. */
sealed interface RobotsAction {
    data class Move(
        val robot: Int,
        val direction: Direction,
    ) : RobotsAction

    /** Takes the last move of the path back. */
    data object Undo : RobotsAction

    /** Puts every robot back where it started. */
    data object Restart : RobotsAction

    data object GiveUp : RobotsAction
}
