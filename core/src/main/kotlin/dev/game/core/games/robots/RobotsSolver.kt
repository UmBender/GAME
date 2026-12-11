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
    ): List<RobotMove>? = Search(board, robots).run(maxMoves) { it == target }[target]

    /** Every cell robot 0 can stop on within [maxMoves], each with a shortest way there. */
    fun reachable(
        board: RobotsBoard,
        robots: List<Cell>,
        maxMoves: Int,
    ): Map<Cell, List<RobotMove>> = Search(board, robots).run(maxMoves) { false }
}

/**
 * One search. A cell is the number `row * side + col`, and the positions of
 * all robots are one number with a digit in base `side²` per robot, robot 0
 * being the lowest; so the visited states fit in flat arrays.
 */
private class Search(
    private val board: RobotsBoard,
    private val start: List<Cell>,
) {
    private val side = board.side
    private val area = side * side
    private val directions = Direction.entries
    private val closed =
        BooleanArray(area * directions.size) {
            val cell = cellOf(it / directions.size)
            RobotsRules.isClosed(board, cell, directions[it % directions.size])
        }
    private val steps = IntArray(directions.size) { directions[it].rows * side + directions[it].cols }
    private val weights = IntArray(start.size) { robot -> (0 until robot).fold(1) { weight, _ -> weight * area } }
    private val states = weights.last() * area

    /** The state each visited state came from, or [UNSEEN]. */
    private val parents = IntArray(states) { UNSEEN }

    /** The move that led to each visited state, as `robot * 4 + direction`. */
    private val moves = ByteArray(states)
    private val queue = IntArray(states)
    private var queued = 0
    private val positions = IntArray(start.size)
    private val found = LinkedHashMap<Cell, List<RobotMove>>()

    /** The cells robot 0 stops on within [maxMoves], stopping early at the first one that is [enough]. */
    fun run(
        maxMoves: Int,
        enough: (Cell) -> Boolean,
    ): Map<Cell, List<RobotMove>> {
        val first = start.indices.sumOf { (start[it].row * side + start[it].col) * weights[it] }
        parents[first] = first
        queue[queued++] = first
        found[start.first()] = emptyList()
        var head = 0
        var depthEnd = queued
        var depth = 0
        var done = enough(start.first())
        while (!done && depth < maxMoves && head < queued) {
            while (!done && head < depthEnd) {
                done = expand(queue[head++], enough)
            }
            depthEnd = queued
            depth++
        }
        return found
    }

    /** Queues the unseen states one move after [state]; true when one of them is [enough]. */
    private fun expand(
        state: Int,
        enough: (Cell) -> Boolean,
    ): Boolean {
        for (robot in positions.indices) {
            positions[robot] = state / weights[robot] % area
        }
        for (move in 0 until positions.size * directions.size) {
            val robot = move / directions.size
            val from = positions[robot]
            val next = state + (slide(from, move % directions.size) - from) * weights[robot]
            if (parents[next] != UNSEEN) continue
            parents[next] = state
            moves[next] = move.toByte()
            queue[queued++] = next
            val cell = cellOf(next % area)
            if (cell !in found) {
                found[cell] = pathTo(next)
                if (enough(cell)) return true
            }
        }
        return false
    }

    /** Same rule as [RobotsRules.slide], on cell numbers. */
    private fun slide(
        from: Int,
        direction: Int,
    ): Int {
        var stop = from
        while (!closed[stop * directions.size + direction] && stop + steps[direction] !in positions) {
            stop += steps[direction]
        }
        return stop
    }

    private fun pathTo(state: Int): List<RobotMove> {
        val path = mutableListOf<RobotMove>()
        var current = state
        while (parents[current] != current) {
            val move = moves[current].toInt()
            path += RobotMove(move / directions.size, directions[move % directions.size])
            current = parents[current]
        }
        return path.asReversed()
    }

    private fun cellOf(index: Int): Cell = Cell(index / side, index % side)

    private companion object {
        const val UNSEEN = -1
    }
}
