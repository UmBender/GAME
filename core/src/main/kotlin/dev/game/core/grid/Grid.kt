package dev.game.core.grid

/** A grid position, counted from 0; `(0, 0)` is the top-left corner (ADR-T05-1). */
data class Cell(
    val row: Int,
    val col: Int,
)

/**
 * An immutable [rows] × [cols] grid of [T] (ADR-T05-1). Lists of cells
 * come in row-major order; a cell outside the grid is an
 * [IllegalArgumentException] naming the cell and the grid size.
 */
class Grid<T> private constructor(
    val rows: Int,
    val cols: Int,
    private val values: List<T>,
) {
    /** Every cell, in row-major order. */
    val cells: List<Cell> get() = List(rows * cols) { Cell(it / cols, it % cols) }

    operator fun contains(cell: Cell): Boolean = cell.row in 0 until rows && cell.col in 0 until cols

    operator fun get(cell: Cell): T = values[indexOf(cell)]

    /** A copy with [value] at [cell]. */
    fun set(
        cell: Cell,
        value: T,
    ): Grid<T> {
        val index = indexOf(cell)
        return Grid(rows, cols, values.toMutableList().also { it[index] = value })
    }

    /** A copy with the values of [a] and [b] exchanged. */
    fun swap(
        a: Cell,
        b: Cell,
    ): Grid<T> {
        val first = indexOf(a)
        val second = indexOf(b)
        val swapped = values.toMutableList()
        swapped[first] = values[second]
        swapped[second] = values[first]
        return Grid(rows, cols, swapped)
    }

    /** A grid of the same shape with [transform] applied to every cell. */
    fun <R> map(transform: (Cell, T) -> R): Grid<R> = Grid(rows, cols, cells.map { transform(it, get(it)) })

    /** The values, one list per row. */
    fun toRows(): List<List<T>> = values.chunked(cols)

    override fun equals(other: Any?): Boolean =
        other is Grid<*> && rows == other.rows && cols == other.cols && values == other.values

    override fun hashCode(): Int = (rows * HASH_BASE + cols) * HASH_BASE + values.hashCode()

    override fun toString(): String = "Grid($rows × $cols, ${toRows()})"

    companion object {
        private const val HASH_BASE = 31

        /** A [rows] × [cols] grid (both at least 1) with [init] at each cell. */
        fun <T> of(
            rows: Int,
            cols: Int,
            init: (Cell) -> T,
        ): Grid<T> {
            require(rows >= 1 && cols >= 1) { "a grid has at least 1 row and 1 column: $rows × $cols" }
            return Grid(rows, cols, List(rows * cols) { init(Cell(it / cols, it % cols)) })
        }

        /** A grid from non-empty rows of the same length. */
        fun <T> fromRows(rows: List<List<T>>): Grid<T> {
            require(rows.isNotEmpty() && rows.first().isNotEmpty()) { "a grid has at least 1 row and 1 column" }
            val cols = rows.first().size
            require(rows.all { it.size == cols }) { "every row must have $cols cells: ${rows.map { it.size }}" }
            return Grid(rows.size, cols, rows.flatten())
        }
    }
}

/** The index of [cell] in the row-major values; fails if it is outside the grid. */
private fun Grid<*>.indexOf(cell: Cell): Int {
    requireInside(cell)
    return cell.row * cols + cell.col
}

/** Fails with the cell and the grid size when [cell] is outside the grid (ADR-T05-1). */
internal fun Grid<*>.requireInside(cell: Cell) {
    require(cell in this) { "cell (${cell.row}, ${cell.col}) is outside the $rows × $cols grid" }
}
