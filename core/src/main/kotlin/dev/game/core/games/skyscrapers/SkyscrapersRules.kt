package dev.game.core.games.skyscrapers

import dev.game.core.grid.Grid

/** The visibility rules and answer checker for Skyscrapers (T43). */
object SkyscrapersRules {
    /** How many buildings in [heights] are visible from the front (strict running maximums). */
    fun visibleCount(heights: List<Int>): Int = TODO()

    /** Computes all `4 * size` border visibility clues from [solution]. */
    fun allClues(solution: Grid<Int>): BorderClues = TODO()

    /** Reports whether the line seen from ([side], [index]) is open, satisfied or violated against [clue]. */
    fun clueStatus(
        values: Grid<Int?>,
        side: ClueSide,
        index: Int,
        clue: Int,
    ): ClueStatus = TODO()

    /** Every revealed clue in [clues] whose full row or column has the wrong visibility count. */
    fun violatedClues(
        values: Grid<Int?>,
        clues: BorderClues,
    ): Set<CluePosition> = TODO()

    /** Whether [values] is full, in `1..N`, keeps [givens], repeats nothing and satisfies all [clues]. */
    fun solves(
        givens: Grid<Int?>,
        values: Grid<Int?>,
        clues: BorderClues,
    ): Boolean = TODO()
}
