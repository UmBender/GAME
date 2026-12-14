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
    ): List<Cell> = TODO()
}
