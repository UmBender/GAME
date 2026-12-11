package dev.game.core.latin

import dev.game.core.Rng
import dev.game.core.grid.Grid

/** Random latin squares: each of `1..N` once in every row and column (T25). */
object LatinSquare {
    /** A [size] × [size] latin square drawn from [rng]; with [blocks] (of the same size), each block is latin too. */
    fun generate(
        size: Int,
        rng: Rng,
        blocks: BlockShape? = null,
    ): Grid<Int> {
        // Without blocks, one-row blocks leave rows and columns free to permute.
        val shape = blocks ?: BlockShape(1, size)
        require(shape.size == size) { "blocks of $shape do not fit a square of side $size" }
        val digits = shuffled(size, rng)
        val rows = lineOrder(groups = shape.cols, width = shape.rows, rng = rng)
        val cols = lineOrder(groups = shape.rows, width = shape.cols, rng = rng)
        return Grid.of(size, size) { digits[base(rows[it.row], cols[it.col], shape)] + 1 }
    }

    /** The shifted pattern: a valid square of `0 until N` for [shape]. */
    private fun base(
        row: Int,
        col: Int,
        shape: BlockShape,
    ): Int = (shape.cols * (row % shape.rows) + row / shape.rows + col) % shape.size

    /** Shuffles the [groups] of [width] lines, and the lines inside each group. */
    private fun lineOrder(
        groups: Int,
        width: Int,
        rng: Rng,
    ): List<Int> = shuffled(groups, rng).flatMap { group -> shuffled(width, rng).map { group * width + it } }

    /** `0 until count` in an order drawn from [rng] (Fisher–Yates). */
    private fun shuffled(
        count: Int,
        rng: Rng,
    ): List<Int> {
        val values = MutableList(count) { it }
        for (index in 0 until count - 1) {
            val other = rng.nextInt(index, count - 1)
            values[index] = values[other].also { values[other] = values[index] }
        }
        return values
    }
}
