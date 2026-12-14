package dev.game.core.games.skyscrapers

import dev.game.core.grid.Cell
import dev.game.core.grid.Grid
import dev.game.core.latin.LatinRules

/** The visibility rules and answer checker for Skyscrapers (T43). */
object SkyscrapersRules {
    /** How many buildings in [heights] are visible from the front (strict running maximums). */
    fun visibleCount(heights: List<Int>): Int {
        var tallest = Int.MIN_VALUE
        var visible = 0
        for (height in heights) {
            if (height > tallest) {
                tallest = height
                visible++
            }
        }
        return visible
    }

    /** Computes all `4 * size` border visibility clues from [solution]. */
    fun allClues(solution: Grid<Int>): BorderClues =
        BorderClues(
            top = (0 until solution.cols).map { col -> visibleCount(line(solution, ClueSide.TOP, col)) },
            bottom = (0 until solution.cols).map { col -> visibleCount(line(solution, ClueSide.BOTTOM, col)) },
            left = (0 until solution.rows).map { row -> visibleCount(line(solution, ClueSide.LEFT, row)) },
            right = (0 until solution.rows).map { row -> visibleCount(line(solution, ClueSide.RIGHT, row)) },
        )

    /** Reports whether the line seen from ([side], [index]) is open, satisfied or violated against [clue]. */
    fun clueStatus(
        values: Grid<Int?>,
        side: ClueSide,
        index: Int,
        clue: Int,
    ): ClueStatus {
        val heights = line(values, side, index)
        if (heights.any { it == null }) return ClueStatus.OPEN
        val count = visibleCount(heights.filterNotNull())
        return if (count == clue) ClueStatus.SATISFIED else ClueStatus.VIOLATED
    }

    /** Every revealed clue in [clues] whose full row or column has the wrong visibility count. */
    fun violatedClues(
        values: Grid<Int?>,
        clues: BorderClues,
    ): Set<CluePosition> =
        buildSet {
            sideClues(clues).forEach { (side, list) ->
                list.forEachIndexed { index, clue ->
                    if (clue != null && clueStatus(values, side, index, clue) == ClueStatus.VIOLATED) {
                        add(CluePosition(side, index))
                    }
                }
            }
        }

    /** Whether [values] is full, in `1..N`, keeps [givens], repeats nothing and satisfies all [clues]. */
    fun solves(
        givens: Grid<Int?>,
        values: Grid<Int?>,
        clues: BorderClues,
    ): Boolean =
        values.rows == givens.rows &&
            values.cols == givens.cols &&
            values.rows == values.cols &&
            cluesMatchSize(clues, values.rows) &&
            values.cells.all { cell ->
                val value = values[cell]
                value != null && value in 1..values.rows && (givens[cell] ?: value) == value
            } &&
            LatinRules.conflicts(values).isEmpty() &&
            sideClues(clues).all { (side, list) ->
                list.withIndex().all { (index, clue) ->
                    clue == null || clueStatus(values, side, index, clue) == ClueStatus.SATISFIED
                }
            }

    private fun cluesMatchSize(
        clues: BorderClues,
        size: Int,
    ): Boolean =
        clues.top.size == size &&
            clues.bottom.size == size &&
            clues.left.size == size &&
            clues.right.size == size

    private fun sideClues(clues: BorderClues): List<Pair<ClueSide, List<Int?>>> =
        listOf(
            ClueSide.TOP to clues.top,
            ClueSide.BOTTOM to clues.bottom,
            ClueSide.LEFT to clues.left,
            ClueSide.RIGHT to clues.right,
        )

    private fun <T> line(
        grid: Grid<T>,
        side: ClueSide,
        index: Int,
    ): List<T> =
        when (side) {
            ClueSide.TOP -> (0 until grid.rows).map { row -> grid[Cell(row, index)] }
            ClueSide.BOTTOM -> (grid.rows - 1 downTo 0).map { row -> grid[Cell(row, index)] }
            ClueSide.LEFT -> (0 until grid.cols).map { col -> grid[Cell(index, col)] }
            ClueSide.RIGHT -> (grid.cols - 1 downTo 0).map { col -> grid[Cell(index, col)] }
        }
}
