package dev.game.core.games.lightsout

import dev.game.core.game.GameParams
import dev.game.core.grid.Cell
import dev.game.core.grid.Grid

/** What the player does: tap a cell, or give up (ADR-T11-1). */
sealed interface LightsOutAction {
    /** Toggles [cell] and its orthogonal neighbors. */
    data class Tap(
        val cell: Cell,
    ) : LightsOutAction

    /** Ends the match as a loss. */
    data object GiveUp : LightsOutAction
}

/** What a level asks: a [side] × [side] board scrambled by [scramble] taps on distinct cells. */
data class LightsOutLevel(
    val side: Int,
    val scramble: Int,
)

/**
 * A match of lights out: the [board] (`true` is lit), the player's [taps]
 * so far, the [par] (taps of the scramble) and whether the player
 * [gaveUp].
 */
data class LightsOutState(
    val board: Grid<Boolean>,
    val par: Int,
    val taps: Int = 0,
    val gaveUp: Boolean = false,
)

/** A [side] × [side] board scrambled from dark by tapping the [scramble] cells. */
data class LightsOutParams(
    override val level: Int,
    override val seed: Long,
    val side: Int,
    val scramble: List<Cell>,
) : GameParams<LightsOutState> {
    override val initialState: LightsOutState
        get() {
            val dark = Grid.of(side, side) { false }
            return LightsOutState(board = scramble.fold(dark, LightsOutRules::tap), par = scramble.size)
        }
}
