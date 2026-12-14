package dev.game.core.games.cornerqueen

import dev.game.core.game.GameParams
import dev.game.core.grid.Cell

/**
 * Position on the board measured as distance to the bottom-left corner `(0, 0)`
 * in columns ([x]) and rows ([y]).
 */
data class QueenPos(
    val x: Int,
    val y: Int,
) {
    init {
        require(x >= 0 && y >= 0) { "coordinates must be non-negative: ($x, $y)" }
    }

    /** Maps this position to a top-left-origin [Cell] on a [side] × [side] board (ADR-T05-1). */
    fun toCell(side: Int): Cell {
        require(side > 0) { "side must be positive: $side" }
        require(x < side && y < side) { "position ($x, $y) is outside $side × $side board" }
        return Cell(row = side - 1 - y, col = x)
    }

    companion object {
        /** Maps a top-left-origin [cell] on a [side] × [side] board to `(x, y)` (ADR-T05-1). */
        fun fromCell(
            cell: Cell,
            side: Int,
        ): QueenPos {
            require(side > 0) { "side must be positive: $side" }
            require(cell.row in 0 until side && cell.col in 0 until side) {
                "cell (${cell.row}, ${cell.col}) is outside $side × $side board"
            }
            return QueenPos(x = cell.col, y = side - 1 - cell.row)
        }
    }
}

/** Whose move it is. */
enum class Turn { PLAYER, APP }

/** The player's first non-cold move and the cold reply that was available from [from]. */
data class CornerQueenMistake(
    val from: QueenPos,
    val played: QueenPos,
    val best: QueenPos,
)

/** What happens in a match: a player move, the app's reply (ADR-T14-1), or giving up. */
sealed interface CornerQueenAction {
    /** The player moves the queen to [to]; only on the player's turn. */
    data class Move(
        val to: QueenPos,
    ) : CornerQueenAction

    /** The app replies by its strategy; only on the app's turn. */
    data object Reply : CornerQueenAction

    /** The player gives up and loses the match. */
    data object GiveUp : CornerQueenAction
}

/**
 * State of a Corner Queen match on a [side] × [side] board with the queen at
 * [queen], whose [turn] it is, whether the cold-cell [showHint] applies, move
 * counts, first mistake tracking, [lastReply] from the app, and [gaveUp].
 */
data class CornerQueenState(
    val side: Int,
    val queen: QueenPos,
    val turn: Turn = Turn.PLAYER,
    val showHint: Boolean = false,
    val playerMoves: Int = 0,
    val firstMistakeAt: Int = 0,
    val firstMistake: CornerQueenMistake? = null,
    val lastReply: QueenPos? = null,
    val gaveUp: Boolean = false,
)

/** Parameters generated for one match of Corner Queen. */
data class CornerQueenParams(
    override val level: Int,
    override val seed: Long,
    val side: Int,
    val start: QueenPos,
    val showHint: Boolean = false,
) : GameParams<CornerQueenState> {
    override val initialState: CornerQueenState
        get() = CornerQueenState(side = side, queen = start, showHint = showHint)
}
