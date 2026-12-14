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
    ): Boolean = rect.top >= 0 && rect.left >= 0 && rect.bottom < rows && rect.right < cols

    /** All cells inside [rect] that hold a numeric clue in [clues]. */
    fun clueCellsIn(
        rect: Rect,
        clues: Grid<Int?>,
    ): List<Cell> = rect.cells().filter { it in clues && clues[it] != null }

    /** Whether [rect] is inside [clues], has a single clue, and its area equals that clue. */
    fun isValidRectangle(
        rect: Rect,
        clues: Grid<Int?>,
    ): Boolean {
        if (!isInside(rect, clues.rows, clues.cols)) return false
        val cluesInRect = clueCellsIn(rect, clues)
        return cluesInRect.size == 1 && clues[cluesInRect.single()] == rect.area
    }

    /** Whether [rectangles] partition [clues] with no overlap and every rectangle matches its single clue. */
    fun solves(
        clues: Grid<Int?>,
        rectangles: List<Rect>,
    ): Boolean {
        if (!rectangles.all { isValidRectangle(it, clues) }) return false
        val covered = HashSet<Cell>(clues.rows * clues.cols)
        for (rect in rectangles) {
            for (cell in rect.cells()) {
                if (!covered.add(cell)) return false
            }
        }
        return covered.size == clues.rows * clues.cols
    }
}
