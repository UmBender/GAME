package dev.game.core.games.pattern

import dev.game.core.game.GameParams
import dev.game.core.grid.Cell

/** The axis a symmetric pattern mirrors on. */
enum class PatternAxis {
    /** Left and right mirror each other. */
    VERTICAL,

    /** Top and bottom mirror each other. */
    HORIZONTAL,
    ;

    /** The cell across this axis from [cell] on a [side] × [side] grid. */
    fun mirror(
        cell: Cell,
        side: Int,
    ): Cell =
        when (this) {
            VERTICAL -> Cell(cell.row, side - 1 - cell.col)
            HORIZONTAL -> Cell(side - 1 - cell.row, cell.col)
        }
}

/** The painted cells of level [level] on a [side] × [side] grid; [axis] is null for a random pattern. */
data class VisualPatternParams(
    override val level: Int,
    override val seed: Long,
    val side: Int,
    val pattern: Set<Cell>,
    val axis: PatternAxis?,
) : GameParams<VisualPatternState> {
    override val initialState: VisualPatternState
        get() = VisualPatternState(side, VisualPatternGame.exposureMillisFor(level), pattern)
}

/**
 * A match: the [pattern] shown for [exposureMillis] and what the player
 * has [painted]. [confirmed] with errors is the review, which [finished]
 * ends (ADR-T08-1).
 */
data class VisualPatternState(
    val side: Int,
    val exposureMillis: Long,
    val pattern: Set<Cell>,
    val painted: Set<Cell> = emptySet(),
    val confirmed: Boolean = false,
    val finished: Boolean = false,
) {
    /** Cells painted by mistake plus cells of the pattern left blank. */
    val errors: Int get() = (painted - pattern).size + (pattern - painted).size
}

/** What the player does. */
sealed interface VisualPatternAction {
    /** Paints [cell], or clears it if already painted. */
    data class Toggle(
        val cell: Cell,
    ) : VisualPatternAction

    /** "Pronto": checks what is painted. */
    data object Confirm : VisualPatternAction

    /** "Continuar": leaves the review of a wrong answer. */
    data object Finish : VisualPatternAction
}
