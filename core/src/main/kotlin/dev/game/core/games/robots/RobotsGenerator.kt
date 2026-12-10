package dev.game.core.games.robots

import dev.game.core.Rng
import dev.game.core.grid.Cell

/**
 * Draws boards until one has a cell whose minimum for robot 0 is in the
 * level's par; that cell is the target, so a match is always solvable and
 * its par exact.
 */
internal object RobotsGenerator {
    private const val SIDE = 8

    /** About 12 % of the 112 inner edges. */
    private const val SEGMENTS = 13
    private const val CORNERS = 4

    fun generate(
        level: Int,
        seed: Long,
    ): RobotsParams {
        val rules = RobotsGame.levelFor(level)
        val rng = Rng(seed)
        while (true) {
            val board = board(rng)
            val robots = distinct(rules.robots) { Cell(rng.nextInt(0, SIDE - 1), rng.nextInt(0, SIDE - 1)) }.toList()
            val targets =
                RobotsSolver
                    .reachable(board, robots, rules.par.last)
                    .entries
                    .filter { (cell, way) -> way.size in rules.par && cell !in robots }
            if (targets.isEmpty()) continue
            val (target, solution) = targets[rng.nextInt(0, targets.size - 1)]
            return RobotsParams(level, seed, board, robots, target, solution.size, solution)
        }
    }

    /** [SEGMENTS] single walls plus [CORNERS] L-shaped pairs, which may overlap them. */
    private fun board(rng: Rng): RobotsBoard {
        val wallsRight = mutableSetOf<Cell>()
        val wallsBelow = mutableSetOf<Cell>()
        val segments =
            distinct(SEGMENTS) {
                val line = rng.nextInt(0, SIDE - 1)
                val gap = rng.nextInt(0, SIDE - 2)
                val right = rng.nextInt(0, 1) == 0
                right to if (right) Cell(line, gap) else Cell(gap, line)
            }
        for ((right, cell) in segments) {
            if (right) wallsRight += cell else wallsBelow += cell
        }
        repeat(CORNERS) {
            // An inner cell, so both arms of the L are between two cells.
            val row = rng.nextInt(1, SIDE - 2)
            val col = rng.nextInt(1, SIDE - 2)
            wallsRight += Cell(row, col - rng.nextInt(0, 1))
            wallsBelow += Cell(row - rng.nextInt(0, 1), col)
        }
        return RobotsBoard(SIDE, wallsRight, wallsBelow)
    }

    private fun <T> distinct(
        count: Int,
        draw: () -> T,
    ): Set<T> {
        val drawn = LinkedHashSet<T>()
        while (drawn.size < count) {
            drawn += draw()
        }
        return drawn
    }
}
