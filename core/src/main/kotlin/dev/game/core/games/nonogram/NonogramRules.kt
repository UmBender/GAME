package dev.game.core.games.nonogram

import dev.game.core.grid.Grid

/** The rules of nonogram: a clue is the lengths of the runs of filled cells of a line, in order. */
object NonogramRules {
    /** The runs of filled cells in [line]; `[0]` when it has none. */
    fun lineClue(line: List<Mark>): List<Int> = TODO()

    /** The clue of each row of [marks], top to bottom. */
    fun rowClues(marks: Grid<Mark>): List<List<Int>> = TODO()

    /** The clue of each column of [marks], left to right. */
    fun colClues(marks: Grid<Mark>): List<List<Int>> = TODO()

    /** Whether [marks] show every row and column clue, whichever answer made them. */
    fun solves(
        marks: Grid<Mark>,
        rowClues: List<List<Int>>,
        colClues: List<List<Int>>,
    ): Boolean = TODO()
}
