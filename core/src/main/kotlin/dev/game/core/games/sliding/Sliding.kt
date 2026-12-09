package dev.game.core.games.sliding

import dev.game.core.game.GameParams
import dev.game.core.grid.Cell
import dev.game.core.grid.Grid

/** What the player does: tap a cell, or give up (ADR-T11-1). */
sealed interface SlidingAction {
    /** Slides the tiles between [cell] and the empty cell, when they share a row or a column. */
    data class Tap(
        val cell: Cell,
    ) : SlidingAction

    /** Ends the match as a loss. */
    data object GiveUp : SlidingAction
}

/** What a level asks: a [side] × [side] board scrambled by [scramble] steps of the empty cell. */
data class SlidingLevel(
    val side: Int,
    val scramble: Int,
)

/**
 * A match of the sliding puzzle: the [board] (`0` is the empty cell), the
 * [scramble] steps that shuffled it, the player's [moves] so far and
 * whether the player [gaveUp].
 */
data class SlidingState(
    val board: Grid<Int>,
    val scramble: Int,
    val moves: Int = 0,
    val gaveUp: Boolean = false,
)

/** A [side] × [side] board whose empty cell walked [path] from the bottom-right corner of the solved board. */
data class SlidingParams(
    override val level: Int,
    override val seed: Long,
    val side: Int,
    val path: List<Cell>,
) : GameParams<SlidingState> {
    override val initialState: SlidingState
        get() = SlidingState(board = path.fold(SlidingRules.solved(side), SlidingRules::slide), scramble = path.size)
}
