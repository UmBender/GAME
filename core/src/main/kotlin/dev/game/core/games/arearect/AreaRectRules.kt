package dev.game.core.games.arearect

import dev.game.core.grid.Cell
import dev.game.core.grid.Grid

/** Rule checker for Area Rectangles: bounds, clue matching, overlap and full-grid coverage. */
object AreaRectRules {
    /** Whether [rect] lies completely within a [rows] × [cols] grid. */
    fun isInside(
        rect: Rect,
        rows: Int,
        cols: Int,
    ): Boolean = TODO("check grid bounds")

    /** All cells inside [rect] that hold a numeric clue in [clues]. */
    fun clueCellsIn(
        rect: Rect,
        clues: Grid<Int?>,
    ): List<Cell> = TODO("find clues inside rect")

    /** Whether [rect] is inside [clues], has a single clue, and its area equals that clue. */
    fun isValidRectangle(
        rect: Rect,
        clues: Grid<Int?>,
    ): Boolean = TODO("validate single rectangle")

    /** Whether [rectangles] partition [clues] with no overlap and every rectangle matches its single clue. */
    fun solves(
        clues: Grid<Int?>,
        rectangles: List<Rect>,
    ): Boolean = TODO("check full partition")
}
