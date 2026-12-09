package dev.game.core.games.nim

import dev.game.core.game.GameParams

/** Takes [count] sticks from pile [pile], counted from 0. */
data class NimMove(
    val pile: Int,
    val count: Int,
)

/** Whose move it is. */
enum class Turn { PLAYER, APP }

/** What happens in a match: the player's move, or the app's reply (ADR-T14-1). */
sealed interface NimAction {
    /** The player takes sticks; only on the player's turn. */
    data class Take(
        val move: NimMove,
    ) : NimAction

    /** The app replies by its strategy; only on the app's turn. */
    data object Reply : NimAction
}

/** What a level asks: [piles] piles of `1..maxSize` sticks each. */
data class NimLevel(
    val piles: Int,
    val maxSize: Int,
)

/**
 * A match of nim: the sticks left in each of the [piles], whose [turn] it
 * is and the seed of the app's next draw (ADR-T14-1). [playerMoves] counts
 * the player's moves, [firstMistakeAt] is the number, from 1, of the first
 * one that left a nonzero xor (0 for none), and [lastReply] is the app's
 * latest move.
 */
data class NimState(
    val piles: List<Int>,
    val turn: Turn,
    val replySeed: Long,
    val playerMoves: Int = 0,
    val firstMistakeAt: Int = 0,
    val lastReply: NimMove? = null,
)

data class NimParams(
    override val level: Int,
    override val seed: Long,
    val piles: List<Int>,
    val replySeed: Long,
) : GameParams<NimState> {
    override val initialState: NimState get() = NimState(piles, Turn.PLAYER, replySeed)
}
