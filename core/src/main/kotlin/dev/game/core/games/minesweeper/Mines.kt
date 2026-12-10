package dev.game.core.games.minesweeper

import dev.game.core.game.GameParams
import dev.game.core.grid.Cell

/** A board size of the `board` option (T34). */
data class MinesSize(
    val rows: Int,
    val cols: Int,
    val mines: Int,
) {
    companion object {
        /** The size of `board` option [value]: 1 → 9 × 9, 2 → 16 × 16, 3 → 16 × 30. */
        fun of(value: Int): MinesSize = TODO()
    }
}

/** A field of [rows] × [cols] with [mines]. */
data class MinesBoard(
    val rows: Int,
    val cols: Int,
    val mines: Set<Cell>,
) {
    /** How many cells hold no mine. */
    val safeCount: Int get() = TODO()

    /** The up to eight cells around [cell]. */
    fun neighbours(cell: Cell): List<Cell> = TODO()

    /** How many mines touch [cell]. */
    fun count(cell: Cell): Int = TODO()
}

/** What the generator built: the field, the first opening and how many attempts it took. */
data class MinesLayout(
    val board: MinesBoard,
    val start: Cell,
    val attempts: Int,
    val fallback: Boolean,
)

/** A match in progress; [openings] counts the player's open and chord actions. */
data class MinesState(
    val board: MinesBoard,
    val open: Set<Cell>,
    val start: Cell,
    val flags: Set<Cell> = emptySet(),
    val boardOption: Int = 1,
    val openings: Int = 0,
    val exploded: Cell? = null,
    val gaveUp: Boolean = false,
) {
    companion object {
        /** The first state: [start] and its region already open. */
        fun opening(
            board: MinesBoard,
            start: Cell,
            boardOption: Int,
        ): MinesState = TODO()
    }
}

sealed interface MinesAction {
    data class Open(
        val cell: Cell,
    ) : MinesAction

    data class Flag(
        val cell: Cell,
    ) : MinesAction

    data class Chord(
        val cell: Cell,
    ) : MinesAction

    data object GiveUp : MinesAction
}

data class MinesParams(
    override val level: Int,
    override val seed: Long,
    val boardOption: Int,
    val layout: MinesLayout,
) : GameParams<MinesState> {
    override val initialState: MinesState get() = TODO()
}
