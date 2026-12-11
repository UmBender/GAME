package dev.game.core.games.bridges

import dev.game.core.game.GameParams
import dev.game.core.grid.Cell

/** A pair of islands, [a] before [b] by row and then column; [of] orders them. */
data class Link(
    val a: Cell,
    val b: Cell,
) {
    companion object {
        /** The link between [x] and [y], whatever their order. */
        fun of(
            x: Cell,
            y: Cell,
        ): Link = if (x.row < y.row || (x.row == y.row && x.col <= y.col)) Link(x, y) else Link(y, x)
    }
}

/** What the player does: cycle the bridges between two islands, or give up (ADR-T11-1). */
sealed interface BridgesAction {
    /** Cycles the bridges between [first] and [second]. */
    data class Connect(
        val first: Cell,
        val second: Cell,
    ) : BridgesAction

    /** Ends the match as a loss. */
    data object GiveUp : BridgesAction
}

/**
 * What a level asks: a board of [side] (unless the option says otherwise)
 * with [islandPercent] of its cells as islands, whether pairs may have
 * [doubles], and the [extraPercent] of bridges beyond a tree.
 */
data class BridgesLevel(
    val side: Int,
    val islandPercent: Int,
    val doubles: Boolean,
    val extraPercent: Int,
)

/**
 * A match of bridges: the number of each of the [islands], whether pairs may
 * have [doubles], the [bridges] drawn so far (a pair without a bridge has no
 * entry), the player's [taps] and whether the player [gaveUp].
 */
data class BridgesState(
    val side: Int,
    val islands: Map<Cell, Int>,
    val doubles: Boolean,
    val bridges: Map<Link, Int> = emptyMap(),
    val taps: Int = 0,
    val gaveUp: Boolean = false,
)

/** The [islands] of a board and the [solution] their numbers were counted from. */
data class BridgesParams(
    override val level: Int,
    override val seed: Long,
    val side: Int,
    val islands: Map<Cell, Int>,
    val solution: Map<Link, Int>,
) : GameParams<BridgesState> {
    override val initialState: BridgesState
        get() = BridgesState(side, islands, BridgesGame.levelFor(level).doubles)
}
