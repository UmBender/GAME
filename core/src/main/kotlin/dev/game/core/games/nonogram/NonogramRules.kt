package dev.game.core.games.nonogram

import dev.game.core.grid.Cell
import dev.game.core.grid.Grid

/** The rules of nonogram: a clue is the lengths of the runs of filled cells of a line, in order. */
object NonogramRules {
    /** The runs of filled cells in [line]; `[0]` when it has none. */
    fun lineClue(line: List<Mark>): List<Int> {
        val runs = mutableListOf<Int>()
        var run = 0
        line.forEach { mark ->
            if (mark == Mark.FILLED) {
                run++
            } else if (run > 0) {
                runs += run
                run = 0
            }
        }
        if (run > 0) runs += run
        return runs.ifEmpty { listOf(0) }
    }

    /** The clue of each row of [marks], top to bottom. */
    fun rowClues(marks: Grid<Mark>): List<List<Int>> = marks.toRows().map(::lineClue)

    /** The clue of each column of [marks], left to right. */
    fun colClues(marks: Grid<Mark>): List<List<Int>> =
        List(marks.cols) { col -> lineClue(List(marks.rows) { row -> marks[Cell(row, col)] }) }

    /** Whether [marks] show every row and column clue, whichever answer made them. */
    fun solves(
        marks: Grid<Mark>,
        rowClues: List<List<Int>>,
        colClues: List<List<Int>>,
    ): Boolean = rowClues(marks) == rowClues && colClues(marks) == colClues
}
