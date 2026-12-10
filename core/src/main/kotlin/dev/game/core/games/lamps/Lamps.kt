package dev.game.core.games.lamps

import dev.game.core.game.GameParams
import dev.game.core.grid.Cell
import dev.game.core.grid.Grid

/** What the player has put on a white cell; a dot is a "no lamp here" note. */
enum class LampsMark { EMPTY, LAMP, DOT }

/** A cell of the board: white, or a black wall with an optional [Wall.number]. */
sealed interface LampsSquare {
    data class White(
        val mark: LampsMark,
    ) : LampsSquare

    data class Wall(
        val number: Int?,
    ) : LampsSquare
}

data class LampsState(
    val board: Grid<LampsSquare>,
    val taps: Int,
    val gaveUp: Boolean,
)

/** A match: [answer] holds the lamp cells of one solution (others may exist). */
data class LampsParams(
    override val level: Int,
    override val seed: Long,
    val answer: Set<Cell>,
    override val initialState: LampsState,
) : GameParams<LampsState>

sealed interface LampsAction {
    /** Cycles a white cell: empty, lamp, dot. */
    data class Tap(
        val cell: Cell,
    ) : LampsAction

    data object GiveUp : LampsAction
}

/** A row of the level table: the default side and the share of walls that show a number. */
data class LampsLevel(
    val side: Int,
    val numberedPercent: Int,
)
