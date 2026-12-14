package dev.game.core.games.sequence

import dev.game.core.grid.Cell

/** How a sequence of cells is transformed before the player repeats it (T32). */
enum class SequenceTransform {
    NONE,
    REVERSE,
    MIRROR_HORIZONTAL,
    ROTATE_90_CW,
    MIRROR_AND_REVERSE,
    ;

    /** Maps [sequence] on a [side] × [side] grid according to this transformation. */
    fun apply(
        sequence: List<Cell>,
        side: Int,
    ): List<Cell> {
        val mapped = sequence.map { mapCell(it, side) }
        return when (this) {
            NONE, MIRROR_HORIZONTAL, ROTATE_90_CW -> mapped
            REVERSE, MIRROR_AND_REVERSE -> mapped.reversed()
        }
    }

    private fun mapCell(
        cell: Cell,
        side: Int,
    ): Cell =
        when (this) {
            NONE, REVERSE -> cell
            MIRROR_HORIZONTAL, MIRROR_AND_REVERSE -> Cell(cell.row, side - 1 - cell.col)
            ROTATE_90_CW -> Cell(cell.col, side - 1 - cell.row)
        }
}
