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
    ): NimMove {
        val nonEmpty = piles.indices.filter { piles[it] > 0 }
        require(nonEmpty.isNotEmpty()) { "no stick left: $piles" }
        val sum = NimRules.nimSum(piles)
        if (sum == 0) return NimMove(nonEmpty[rng.nextInt(0, nonEmpty.size - 1)], count = 1)
        // Some pile has the highest bit of the sum, so xor-ing it with the sum makes it smaller.
        val pile = piles.indices.first { (piles[it] xor sum) < piles[it] }
        return NimMove(pile, piles[pile] - (piles[pile] xor sum))
    }
}
