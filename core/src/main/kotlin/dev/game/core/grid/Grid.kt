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
    val cells: List<Cell> get() = TODO()

    operator fun contains(cell: Cell): Boolean = TODO("$cell")

    operator fun get(cell: Cell): T = TODO("$cell")

    /** A copy with [value] at [cell]. */
    fun set(
        cell: Cell,
        value: T,
    ): Grid<T> = TODO("$cell $value")

    /** A copy with the values of [a] and [b] exchanged. */
    fun swap(
        a: Cell,
        b: Cell,
    ): Grid<T> = TODO("$a $b")

    /** A grid of the same shape with [transform] applied to every cell. */
    fun <R> map(transform: (Cell, T) -> R): Grid<R> = TODO("$transform")

    /** The orthogonal neighbors of [cell] inside the grid, in row-major order. */
    fun neighbors4(cell: Cell): List<Cell> = TODO("$cell")

    /** The orthogonal and diagonal neighbors of [cell] inside the grid, in row-major order. */
    fun neighbors8(cell: Cell): List<Cell> = TODO("$cell")

    /** The values, one list per row. */
    fun toRows(): List<List<T>> = TODO()

    override fun equals(other: Any?): Boolean = TODO("$other")

    override fun hashCode(): Int = TODO()

    override fun toString(): String = TODO()

    companion object {
        /** A [rows] × [cols] grid (both at least 1) with [init] at each cell. */
        fun <T> of(
            rows: Int,
            cols: Int,
            init: (Cell) -> T,
        ): Grid<T> = TODO("$rows $cols $init")

        /** A grid from non-empty rows of the same length. */
        fun <T> fromRows(rows: List<List<T>>): Grid<T> = TODO("$rows")
    }
}
