package dev.game.core.games.latinblocks

import dev.game.core.game.GameParams
import dev.game.core.grid.Cell
import dev.game.core.grid.Grid
import dev.game.core.latin.BlockShape

/** What the player does: write, note or erase in a cell, or give up (ADR-T11-1). */
sealed interface LatinBlocksAction {
    /** Writes [digit] in [cell]. */
    data class Place(
        val cell: Cell,
        val digit: Int,
    ) : LatinBlocksAction

    /** Turns the pencil mark [digit] of an empty [cell] on or off. */
    data class Note(
        val cell: Cell,
        val digit: Int,
    ) : LatinBlocksAction

    /** Empties [cell] of its digit and pencil marks. */
    data class Erase(
        val cell: Cell,
    ) : LatinBlocksAction

    /** Ends the match as a loss. */
    data object GiveUp : LatinBlocksAction
}

/**
 * A match: the [givens] that never change, the [values] on the board
 * (givens included), the pencil [notes], the digit changes ([moves]), how
 * many placed digits repeated ([conflicts]) and whether the player
 * [gaveUp].
 */
data class LatinBlocksState(
    val blocks: BlockShape,
    val givens: Grid<Int?>,
    val values: Grid<Int?>,
    val notes: Grid<Set<Int>>,
    val moves: Int = 0,
    val conflicts: Int = 0,
    val gaveUp: Boolean = false,
)

/** A puzzle: the [givens] taken from a [solution] with the given [blocks]. */
data class LatinBlocksParams(
    override val level: Int,
    override val seed: Long,
    val blocks: BlockShape,
    val solution: Grid<Int>,
    val givens: Grid<Int?>,
) : GameParams<LatinBlocksState> {
    override val initialState: LatinBlocksState
        get() = LatinBlocksState(blocks, givens, values = givens, notes = givens.map { _, _ -> emptySet() })
}
