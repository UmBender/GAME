package dev.game.core.games.nim

import dev.game.core.Rng

/** The app's perfect play. */
object NimStrategy {
    /**
     * From a nonzero xor, the move of the first pile, in order, that leaves
     * the xor zero; from a zero xor, one stick of a non-empty pile drawn by
     * [rng]. Throws when no stick is left.
     */
    fun reply(
        piles: List<Int>,
        rng: Rng,
    ): NimMove = TODO()
}
