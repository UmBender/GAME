package dev.game.core.games.cornerqueen

/**
 * Pure integer Wythoff P-positions (cold positions): `(a_k, b_k)` and `(b_k, a_k)`
 * where `a_0 = b_0 = 0`, `a_k` is the smallest unused non-negative integer, and
 * `b_k = a_k + k`.
 */
object CornerQueenTheory {
    /** Whether [pos] is a cold (P) position. */
    fun isCold(pos: QueenPos): Boolean = TODO()

    /** All cold positions `(x, y)` with `max(x, y) <= limit`. */
    fun coldPairs(limit: Int): List<QueenPos> = TODO()

    /** All cold positions inside a `side × side` board (`0 <= x, y < side`). */
    fun coldPositions(side: Int): Set<QueenPos> = TODO()
}
