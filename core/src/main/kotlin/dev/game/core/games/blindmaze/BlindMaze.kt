package dev.game.core.games.blindmaze

import dev.game.core.flash.Exposure
import dev.game.core.flash.FlashConfig
import dev.game.core.game.GameParams
import dev.game.core.grid.Cell

/**
 * An interior wall separating two orthogonally adjacent cells, normalized in
 * row-major order ([first] before [second]).
 */
data class MazeWall(
    val first: Cell,
    val second: Cell,
) {
    init {
        val dr = second.row - first.row
        val dc = second.col - first.col
        require((dr == 1 && dc == 0) || (dr == 0 && dc == 1)) {
            "wall must separate orthogonally adjacent cells in row-major order: $first, $second"
        }
    }

    companion object {
        /** Canonical interior wall between orthogonally adjacent cells [a] and [b]. */
        fun between(
            a: Cell,
            b: Cell,
        ): MazeWall =
            if (a.row < b.row || (a.row == b.row && a.col < b.col)) {
                MazeWall(a, b)
            } else {
                MazeWall(b, a)
            }
    }
}

/**
 * Generated parameters for a blind maze match at [level] from [seed]:
 * a [side] × [side] perfect maze with interior [walls], [start] at `(0, 0)`,
 * [exit] at `(side - 1, side - 1)`, [displayMillis] flash exposure, and
 * [bumpLimit] maximum allowed wall bumps before losing.
 */
data class BlindMazeParams(
    override val level: Int,
    override val seed: Long,
    val side: Int,
    val walls: Set<MazeWall>,
    val displayMillis: Long,
    val bumpLimit: Int,
    val start: Cell = Cell(0, 0),
    val exit: Cell = Cell(side - 1, side - 1),
) : GameParams<BlindMazeState> {
    override val initialState: BlindMazeState
        get() =
            BlindMazeState(
                level = level,
                side = side,
                walls = walls,
                displayMillis = displayMillis,
                bumpLimit = bumpLimit,
                start = start,
                exit = exit,
                current = start,
            )
}

/**
 * Live state of a blind maze match: the player starts at [start], navigates
 * toward [exit] from [current], reveals [revealedWalls] on each bump ([bumps]),
 * and counts open-passage moves in [steps] until reaching [exit], exceeding
 * [bumpLimit], or giving up ([gaveUp]).
 */
data class BlindMazeState(
    val level: Int,
    val side: Int,
    val walls: Set<MazeWall>,
    val displayMillis: Long,
    val bumpLimit: Int,
    val start: Cell = Cell(0, 0),
    val exit: Cell = Cell(side - 1, side - 1),
    val current: Cell = start,
    val revealedWalls: Set<MazeWall> = emptySet(),
    val steps: Int = 0,
    val bumps: Int = 0,
    val gaveUp: Boolean = false,
) {
    /** Flash timing configuration driven by the injected match clock (ADR-T04-1). */
    val flashConfig: FlashConfig get() = FlashConfig(Exposure.Whole(displayMillis))
}

/** Player actions in a blind maze match. */
sealed interface BlindMazeAction {
    /** Tapped [cell] at [atMillis] ms after the maze was first shown. */
    data class Tap(
        val cell: Cell,
        val atMillis: Long,
    ) : BlindMazeAction

    /** Gave up the match (ADR-T11-1). */
    data object GiveUp : BlindMazeAction
}
