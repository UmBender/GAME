package dev.game.core.games.sums

import dev.game.core.game.GameParams
import dev.game.core.grid.Cell
import dev.game.core.grid.Grid

/** What the player does: turn a cell off or on, or give up (ADR-T11-1). */
sealed interface SumsAction {
    /** Turns [cell] off when it is on, and on when it is off. */
    data class Toggle(
        val cell: Cell,
    ) : SumsAction

    /** Ends the match as a loss. */
    data object GiveUp : SumsAction
}

/**
 * What a level asks: a [side] × [side] board of numbers from 1 to
 * [maxNumber], or also from -[maxNumber] to -1 when it has [negatives].
 */
data class SumsLevel(
    val side: Int,
    val maxNumber: Int,
    val negatives: Boolean,
)

/**
 * A match of row and column sums: the [numbers], which cells are [on], the
 * sum each row and column must reach, the player's [toggles] so far and
 * whether the player [gaveUp].
 */
data class SumsState(
    val numbers: Grid<Int>,
    val on: Grid<Boolean>,
    val rowTargets: List<Int>,
    val colTargets: List<Int>,
    val toggles: Int = 0,
    val gaveUp: Boolean = false,
)

/** The [numbers] of a board and the [solution] its targets were added from (`true` is on). */
data class SumsParams(
    override val level: Int,
    override val seed: Long,
    val numbers: Grid<Int>,
    val solution: Grid<Boolean>,
) : GameParams<SumsState> {
    override val initialState: SumsState
        get() =
            SumsState(
                numbers = numbers,
                on = numbers.map { _, _ -> true },
                rowTargets = SumsRules.rowSums(numbers, solution),
                colTargets = SumsRules.colSums(numbers, solution),
            )
}
