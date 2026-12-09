package dev.game.core.games.chimp

import dev.game.core.game.GameParams
import dev.game.core.grid.Cell
import dev.game.core.grid.Grid

/** A tap on [cell], [atMillis] ms after the board first showed (ADR-T07-1). */
data class ChimpTap(
    val cell: Cell,
    val atMillis: Long,
)

/**
 * A match of the chimp test: the [board] (each cell's number, or null when
 * empty), the last number tapped in order ([reached], 0 before the 1), how
 * long the player memorized before tapping the 1 ([memorizeMillis]) and
 * the cell of a wrong tap ([missed]), which loses.
 */
data class ChimpState(
    val board: Grid<Int?>,
    val reached: Int = 0,
    val memorizeMillis: Long = 0L,
    val missed: Cell? = null,
) {
    /** How many numbers the board holds. */
    val count: Int get() = board.cells.count { board[it] != null }
}

/** Numbers 1 to N on the board: `positions[i]` holds the number `i + 1`. */
data class ChimpParams(
    override val level: Int,
    override val seed: Long,
    val positions: List<Cell>,
) : GameParams<ChimpState> {
    override val initialState: ChimpState
        get() {
            val numbers = positions.withIndex().associate { (index, cell) -> cell to index + 1 }
            return ChimpState(Grid.of(ChimpGame.ROWS, ChimpGame.COLS) { numbers[it] })
        }
}
