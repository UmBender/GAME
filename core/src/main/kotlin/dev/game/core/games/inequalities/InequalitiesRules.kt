package dev.game.core.games.inequalities

import dev.game.core.grid.Grid
import dev.game.core.latin.LatinRules

/** The answer checker: checks latin and inequality rules, not the generator's solution (T42). */
object InequalitiesRules {
    /** Every clue whose cells are both filled and fail `values[smaller] < values[larger]`. */
    fun violatedClues(
        values: Grid<Int?>,
        clues: List<InequalityClue>,
    ): List<InequalityClue> =
        clues.filter { clue ->
            val smaller = values[clue.smaller]
            val larger = values[clue.larger]
            smaller != null && larger != null && smaller >= larger
        }

    /** Whether [values] is full, in `1..N`, keeps [givens], repeats nothing and meets all [clues]. */
    fun solves(
        givens: Grid<Int?>,
        values: Grid<Int?>,
        clues: List<InequalityClue>,
    ): Boolean =
        values.rows == givens.rows &&
            values.cols == givens.cols &&
            values.rows == values.cols &&
            values.cells.all { cell ->
                val value = values[cell]
                value != null && value in 1..values.rows && (givens[cell] ?: value) == value
            } &&
            LatinRules.conflicts(values).isEmpty() &&
            violatedClues(values, clues).isEmpty()
}
