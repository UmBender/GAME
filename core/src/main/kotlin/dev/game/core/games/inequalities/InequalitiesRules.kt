package dev.game.core.games.inequalities

import dev.game.core.grid.Grid

/** The answer checker: checks latin and inequality rules, not the generator's solution (T42). */
object InequalitiesRules {
    /** Every clue whose cells are both filled and fail `values[smaller] < values[larger]`. */
    fun violatedClues(
        values: Grid<Int?>,
        clues: List<InequalityClue>,
    ): List<InequalityClue> = TODO()

    /** Whether [values] is full, in `1..N`, keeps [givens], repeats nothing and meets all [clues]. */
    fun solves(
        givens: Grid<Int?>,
        values: Grid<Int?>,
        clues: List<InequalityClue>,
    ): Boolean = TODO()
}
