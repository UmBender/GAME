package dev.game.core.games.flashmines

import dev.game.core.flash.Exposure
import dev.game.core.flash.FlashConfig
import dev.game.core.game.GameParams
import dev.game.core.grid.Cell

/**
 * Generated parameters for a flash mines match at [level] from [seed]:
 * a [side] × [side] board, the safe [start] cell on row 0, the [mines] set,
 * and [displayMillis] for the initial flash exposure.
 */
data class FlashMinesParams(
    override val level: Int,
    override val seed: Long,
    val side: Int,
    val start: Cell,
    val mines: Set<Cell>,
    val displayMillis: Long,
) : GameParams<FlashMinesState> {
    override val initialState: FlashMinesState
        get() =
            FlashMinesState(
                level = level,
                side = side,
                start = start,
                current = start,
                mines = mines,
                displayMillis = displayMillis,
                visited = setOf(start),
            )
}

/**
 * Live state of a flash mines match: the player starts at [start] on row 0,
 * currently stands at [current], has [visited] safe cells in [steps] moves,
 * and loses on [steppedMine] or [gaveUp].
 */
data class FlashMinesState(
    val level: Int,
    val side: Int,
    val start: Cell,
    val current: Cell,
    val mines: Set<Cell>,
    val displayMillis: Long,
    val visited: Set<Cell> = setOf(start),
    val steps: Int = 0,
    val steppedMine: Cell? = null,
    val gaveUp: Boolean = false,
) {
    /** Flash timing configuration driven by the injected match clock (ADR-T04-1). */
    val flashConfig: FlashConfig get() = FlashConfig(Exposure.Whole(displayMillis))
}

/** Player actions in a flash mines match. */
sealed interface FlashMinesAction {
    /** Tapped [cell] at [atMillis] ms after the board was first shown. */
    data class Tap(
        val cell: Cell,
        val atMillis: Long,
    ) : FlashMinesAction

    /** Gave up the match (ADR-T11-1). */
    data object GiveUp : FlashMinesAction
}
