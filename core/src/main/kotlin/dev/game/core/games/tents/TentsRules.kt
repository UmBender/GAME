package dev.game.core.games.tents

import dev.game.core.grid.Cell
import dev.game.core.grid.Grid

/** Rule checking and bipartite matching for Tents and Trees. */
object TentsRules {
    /** Cells currently marked as tents in [marks]. */
    fun tentsIn(marks: Grid<CellMark>): Set<Cell> = TODO()

    /** Cells containing a tree in [trees]. */
    fun treesIn(trees: Grid<Boolean>): Set<Cell> = TODO()

    /** Tents in [marks] that touch at least one other tent in 8-neighborhood. */
    fun touchingTents(marks: Grid<CellMark>): Set<Cell> = TODO()

    /** Number of tents placed in each row of [marks]. */
    fun rowTentCounts(marks: Grid<CellMark>): List<Int> = TODO()

    /** Number of tents placed in each column of [marks]. */
    fun colTentCounts(marks: Grid<CellMark>): List<Int> = TODO()

    /** Status of a border clue with [actual] tents against [target], or `null` when hidden. */
    fun clueStatus(
        actual: Int,
        target: Int?,
    ): ClueStatus? = TODO()

    /** Whether there is a 1-to-1 orthogonal matching between [tents] and [trees]. */
    fun hasPerfectMatching(
        tents: Set<Cell>,
        trees: Set<Cell>,
    ): Boolean = TODO()

    /** Whether [tents] satisfies every rule on [trees], [rowTargets] and [colTargets]. */
    fun solves(
        trees: Grid<Boolean>,
        tents: Set<Cell>,
        rowTargets: List<Int?>,
        colTargets: List<Int?>,
    ): Boolean = TODO()

    /** Whether the tents in [marks] satisfy every rule on [trees], [rowTargets] and [colTargets]. */
    fun solves(
        trees: Grid<Boolean>,
        marks: Grid<CellMark>,
        rowTargets: List<Int?>,
        colTargets: List<Int?>,
    ): Boolean = TODO()
}
