package dev.game.core.games.minesweeper

import dev.game.core.Rng
import dev.game.core.grid.Cell

/** Opening cells: a zero opens its region. */
object MinesRules {
    /** [open] plus [cell] and, when it is a zero, its whole region. */
    fun reveal(
        board: MinesBoard,
        cell: Cell,
        open: Set<Cell>,
    ): Set<Cell> {
        if (cell in open) return open
        val result = open.toMutableSet()
        val pending = ArrayDeque(listOf(cell))
        result += cell
        while (pending.isNotEmpty()) {
            val next = pending.removeFirst()
            if (next in board.mines || board.count(next) > 0) continue
            board.neighbours(next).filter { result.add(it) }.forEach { pending.addLast(it) }
        }
        return result
    }
}

/** The logic-only solver of ADR-T34-1: single cell, subset and total count rules. */
object MinesSolver {
    /** The open cells after applying the rules from [open] until nothing changes. */
    fun solve(
        board: MinesBoard,
        open: Set<Cell>,
    ): Set<Cell> {
        val run = SolverRun(board)
        open.forEach { run.open[run.index(it)] = true }
        run.solve()
        return run.openCells()
    }

    /** Whether the rules clear every safe cell of [board] after opening [start]. */
    internal fun clears(
        board: MinesBoard,
        start: Cell,
    ): Boolean {
        val run = SolverRun(board)
        run.reveal(run.index(start))
        run.solve()
        return run.openCount() == board.safeCount
    }
}

/** One solver pass over an index-based copy of a board, kept fast for the generator. */
private class SolverRun(
    private val board: MinesBoard,
) {
    private val cols = board.cols
    private val size = board.rows * board.cols
    private val mine = BooleanArray(size)
    private val neighbours: Array<IntArray>
    private val counts: IntArray
    val open = BooleanArray(size)
    private val known = BooleanArray(size)
    private var knownCount = 0

    init {
        board.mines.forEach { mine[index(it)] = true }
        neighbours = Array(size) { i -> board.neighbours(cell(i)).map { index(it) }.toIntArray() }
        counts = IntArray(size) { i -> neighbours[i].count { mine[it] } }
    }

    fun index(cell: Cell): Int = cell.row * cols + cell.col

    private fun cell(i: Int): Cell = Cell(i / cols, i % cols)

    fun openCount(): Int = open.count { it }

    fun openCells(): Set<Cell> = (0 until size).filter { open[it] }.map { cell(it) }.toSet()

    fun reveal(start: Int) {
        if (open[start]) return
        val pending = ArrayDeque(listOf(start))
        open[start] = true
        while (pending.isNotEmpty()) {
            val next = pending.removeFirst()
            if (mine[next] || counts[next] > 0) continue
            for (n in neighbours[next]) {
                if (!open[n]) {
                    open[n] = true
                    pending.addLast(n)
                }
            }
        }
    }

    fun solve() {
        do {
            val safe = HashSet<Int>()
            val mines = HashSet<Int>()
            val constraints = singleCellRule(safe, mines)
            if (safe.isEmpty() && mines.isEmpty()) subsetRule(constraints, safe, mines)
            if (safe.isEmpty() && mines.isEmpty()) totalCountRule(safe, mines)
            mines.forEach {
                known[it] = true
                knownCount++
            }
            safe.forEach { reveal(it) }
        } while (safe.isNotEmpty() || mines.isNotEmpty())
    }

    private fun unknown(i: Int): Boolean = !open[i] && !known[i]

    private fun singleCellRule(
        safe: MutableSet<Int>,
        mines: MutableSet<Int>,
    ): List<Constraint> {
        val constraints = ArrayList<Constraint>()
        for (i in 0 until size) {
            val clue = open[i] && !mine[i] && counts[i] > 0
            val cells = if (clue) neighbours[i].filter { unknown(it) }.toIntArray() else IntArray(0)
            if (cells.isEmpty()) continue
            val need = counts[i] - neighbours[i].count { known[it] }
            when (need) {
                0 -> safe += cells.asList()
                cells.size -> mines += cells.asList()
                else -> constraints += Constraint(cells, need)
            }
        }
        return constraints
    }

    private fun subsetRule(
        constraints: List<Constraint>,
        safe: MutableSet<Int>,
        mines: MutableSet<Int>,
    ) {
        val byCell = HashMap<Int, MutableList<Constraint>>()
        constraints.forEach { c -> c.cells.forEach { byCell.getOrPut(it) { ArrayList() } += c } }
        for (a in constraints) {
            val others = a.cells.flatMap { byCell.getValue(it) }.toSet()
            for (b in others) {
                if (b.cells.size <= a.cells.size || !a.cells.all { it in b.cells }) continue
                val diff = b.cells.filter { it !in a.cells }
                when (b.need - a.need) {
                    0 -> safe += diff
                    diff.size -> mines += diff
                }
            }
        }
    }

    private fun totalCountRule(
        safe: MutableSet<Int>,
        mines: MutableSet<Int>,
    ) {
        val closed = (0 until size).filter { unknown(it) }
        val left = board.mines.size - knownCount
        when (left) {
            0 -> safe += closed
            closed.size -> mines += closed
        }
    }

    private class Constraint(
        val cells: IntArray,
        val need: Int,
    )
}

/** Draws fields the solver clears, within [ATTEMPT_BUDGET] (ADR-T34-1). */
object MinesGenerator {
    const val ATTEMPT_BUDGET = 2000

    fun generate(
        size: MinesSize,
        seed: Long,
        budget: Int = ATTEMPT_BUDGET,
    ): MinesLayout {
        val rng = Rng(seed)
        for (attempt in 1..budget) {
            val start = Cell(rng.nextInt(0, size.rows - 1), rng.nextInt(0, size.cols - 1))
            val board = draw(size, start, rng)
            if (MinesSolver.clears(board, start)) return MinesLayout(board, start, attempt, fallback = false)
        }
        return fallback(size, budget)
    }

    private fun draw(
        size: MinesSize,
        start: Cell,
        rng: Rng,
    ): MinesBoard {
        val candidates =
            (0 until size.rows * size.cols)
                .map { Cell(it / size.cols, it % size.cols) }
                .filter { maxOf(kotlin.math.abs(it.row - start.row), kotlin.math.abs(it.col - start.col)) > 1 }
                .toMutableList()
        for (k in 0 until size.mines) {
            val j = rng.nextInt(k, candidates.size - 1)
            candidates[k] = candidates[j].also { candidates[j] = candidates[k] }
        }
        return MinesBoard(size.rows, size.cols, candidates.take(size.mines).toSet())
    }

    /** The reserve field: start at the top-left corner, mines in the last cells in row order. */
    private fun fallback(
        size: MinesSize,
        budget: Int,
    ): MinesLayout {
        val total = size.rows * size.cols
        val mines = (total - size.mines until total).map { Cell(it / size.cols, it % size.cols) }.toSet()
        return MinesLayout(MinesBoard(size.rows, size.cols, mines), Cell(0, 0), budget, fallback = true)
    }
}
