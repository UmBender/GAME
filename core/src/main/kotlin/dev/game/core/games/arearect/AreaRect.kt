package dev.game.core.games.arearect

import dev.game.core.game.GameParams
import dev.game.core.grid.Cell
import dev.game.core.grid.Grid

/** An axis-aligned rectangle spanning rows [top]..[bottom] and columns [left]..[right] inclusive. */
data class Rect(
    val top: Int,
    val left: Int,
    val bottom: Int,
    val right: Int,
) {
    init {
        require(top <= bottom) { "top ($top) must be <= bottom ($bottom)" }
        require(left <= right) { "left ($left) must be <= right ($right)" }
    }

    /** Number of rows spanned by this rectangle. */
    val height: Int get() = bottom - top + 1

    /** Number of columns spanned by this rectangle. */
    val width: Int get() = right - left + 1

    /** Number of cells covered by this rectangle. */
    val area: Int get() = height * width

    /** Whether [cell] lies inside this rectangle. */
    operator fun contains(cell: Cell): Boolean = cell.row in top..bottom && cell.col in left..right

    /** Whether this rectangle shares at least one cell with [other]. */
    fun overlaps(other: Rect): Boolean =
        top <= other.bottom && other.top <= bottom && left <= other.right && other.left <= right

    /** All cells in this rectangle in row-major order. */
    fun cells(): List<Cell> =
        (top..bottom).flatMap { row ->
            (left..right).map { col -> Cell(row, col) }
        }

    companion object {
        /** Builds the minimal rectangle spanning opposite corners [a] and [b]. */
        fun fromCorners(
            a: Cell,
            b: Cell,
        ): Rect =
            Rect(
                top = minOf(a.row, b.row),
                left = minOf(a.col, b.col),
                bottom = maxOf(a.row, b.row),
                right = maxOf(a.col, b.col),
            )
    }
}

/** Player actions in an Area Rectangles match (ADR-T11-1). */
sealed interface AreaRectAction {
    /** Places the rectangle spanned by corners [a] and [b], replacing any overlapped rectangles. */
    data class Place(
        val a: Cell,
        val b: Cell,
    ) : AreaRectAction

    /** Removes the rectangle containing [cell], if any. */
    data class Remove(
        val cell: Cell,
    ) : AreaRectAction

    /** Removes the most recently placed rectangle, if any. */
    data object Undo : AreaRectAction

    /** Ends the match as a loss. */
    data object GiveUp : AreaRectAction
}

/**
 * An Area Rectangles match state: fixed [clues] (`null` for blank cells),
 * placed [rectangles], completed [moves], and whether the player [gaveUp].
 */
data class AreaRectState(
    val clues: Grid<Int?>,
    val rectangles: List<Rect> = emptyList(),
    val moves: Int = 0,
    val gaveUp: Boolean = false,
) {
    init {
        require(clues.rows == clues.cols) { "board must be square: ${clues.rows} × ${clues.cols}" }
    }

    /** Side length of the square board. */
    val side: Int get() = clues.rows

    /** Number of rectangles currently placed on the board. */
    val rectangleCount: Int get() = rectangles.size
}

/** Generated puzzle parameters: [clues] grid and generator partition [solution]. */
data class AreaRectParams(
    override val level: Int,
    override val seed: Long,
    val clues: Grid<Int?>,
    val solution: List<Rect>,
) : GameParams<AreaRectState> {
    override val initialState: AreaRectState
        get() = AreaRectState(clues = clues)
}
