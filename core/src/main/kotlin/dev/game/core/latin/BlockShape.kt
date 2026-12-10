package dev.game.core.latin

/** Blocks of [rows] × [cols] cells that tile a square of side [size]. */
data class BlockShape(
    val rows: Int,
    val cols: Int,
) {
    /** The side of the square, which is also the number of cells of a block. */
    val size: Int get() = rows * cols
}
