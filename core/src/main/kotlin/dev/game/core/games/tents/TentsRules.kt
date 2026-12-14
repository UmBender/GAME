package dev.game.core.games.tents

import dev.game.core.grid.Cell
import dev.game.core.grid.Grid
import dev.game.core.grid.neighbors8

/** Rule checking and bipartite matching for Tents and Trees. */
object TentsRules {
    /** Cells currently marked as tents in [marks]. */
    fun tentsIn(marks: Grid<CellMark>): Set<Cell> =
        marks.cells.filterTo(mutableSetOf()) { marks[it] == CellMark.TENT }

    /** Cells containing a tree in [trees]. */
    fun treesIn(trees: Grid<Boolean>): Set<Cell> =
        trees.cells.filterTo(mutableSetOf()) { trees[it] }

    /** Tents in [marks] that touch at least one other tent in 8-neighborhood. */
    fun touchingTents(marks: Grid<CellMark>): Set<Cell> {
        val tents = tentsIn(marks)
        return tents.filterTo(mutableSetOf()) { tent ->
            marks.neighbors8(tent).any { it in tents }
        }
    }

    /** Number of tents placed in each row of [marks]. */
    fun rowTentCounts(marks: Grid<CellMark>): List<Int> =
        marks.toRows().map { row -> row.count { it == CellMark.TENT } }

    /** Number of tents placed in each column of [marks]. */
    fun colTentCounts(marks: Grid<CellMark>): List<Int> =
        (0 until marks.cols).map { col ->
            (0 until marks.rows).count { row -> marks[Cell(row, col)] == CellMark.TENT }
        }

    /** Status of a border clue with [actual] tents against [target], or `null` when hidden. */
    fun clueStatus(
        actual: Int,
        target: Int?,
    ): ClueStatus? =
        when {
            target == null -> null
            actual > target -> ClueStatus.VIOLATED
            actual == target -> ClueStatus.SATISFIED
            else -> ClueStatus.OPEN
        }

    /** Whether there is a 1-to-1 orthogonal matching between [tents] and [trees]. */
    fun hasPerfectMatching(
        tents: Set<Cell>,
        trees: Set<Cell>,
    ): Boolean {
        if (tents.size != trees.size) return false
        val adj = tents.associateWith { tent -> orthogonalNeighbors(tent).filter { it in trees } }
        val matchedTreeToTent = mutableMapOf<Cell, Cell>()
        return tents.all { tent -> augment(tent, adj, matchedTreeToTent, mutableSetOf()) }
    }

    /** Whether [tents] satisfies every rule on [trees], [rowTargets] and [colTargets]. */
    fun solves(
        trees: Grid<Boolean>,
        tents: Set<Cell>,
        rowTargets: List<Int?>,
        colTargets: List<Int?>,
    ): Boolean {
        val noTentOnTree = tents.all { it in trees && !trees[it] }
        val noTouching = tents.all { tent -> trees.neighbors8(tent).none { it in tents } }
        val rowsMatch =
            rowTargets.indices.all { r ->
                val target = rowTargets[r]
                target == null || tents.count { it.row == r } == target
            }
        val colsMatch =
            colTargets.indices.all { c ->
                val target = colTargets[c]
                target == null || tents.count { it.col == c } == target
            }
        return noTentOnTree &&
            noTouching &&
            rowsMatch &&
            colsMatch &&
            hasPerfectMatching(tents, treesIn(trees))
    }

    /** Whether the tents in [marks] satisfy every rule on [trees], [rowTargets] and [colTargets]. */
    fun solves(
        trees: Grid<Boolean>,
        marks: Grid<CellMark>,
        rowTargets: List<Int?>,
        colTargets: List<Int?>,
    ): Boolean = solves(trees, tentsIn(marks), rowTargets, colTargets)

    private fun orthogonalNeighbors(cell: Cell): List<Cell> =
        listOf(
            Cell(cell.row - 1, cell.col),
            Cell(cell.row + 1, cell.col),
            Cell(cell.row, cell.col - 1),
            Cell(cell.row, cell.col + 1),
        )

    private fun augment(
        tent: Cell,
        adj: Map<Cell, List<Cell>>,
        matchedTreeToTent: MutableMap<Cell, Cell>,
        visited: MutableSet<Cell>,
    ): Boolean {
        for (tree in adj.getValue(tent)) {
            if (!visited.add(tree)) continue
            val owner = matchedTreeToTent[tree]
            if (owner == null || augment(owner, adj, matchedTreeToTent, visited)) {
                matchedTreeToTent[tree] = tent
                return true
            }
        }
        return false
    }
}
