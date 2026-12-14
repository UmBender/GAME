package dev.game.core.games.cornerqueen

/**
 * Pure integer Wythoff P-positions (cold positions): `(a_k, b_k)` and `(b_k, a_k)`
 * where `a_0 = b_0 = 0`, `a_k` is the smallest unused non-negative integer, and
 * `b_k = a_k + k`.
 */
object CornerQueenTheory {
    /** Whether [pos] is a cold (P) position. */
    fun isCold(pos: QueenPos): Boolean = pos in coldPairs(maxOf(pos.x, pos.y))

    /** All cold positions `(x, y)` with `max(x, y) <= limit`. */
    fun coldPairs(limit: Int): List<QueenPos> {
        require(limit >= 0) { "limit must be non-negative: $limit" }
        val pairs = mutableListOf(QueenPos(0, 0))
        val used = mutableSetOf(0)
        var nextA = 1
        var k = 1
        while (true) {
            while (nextA in used) {
                nextA++
            }
            val a = nextA
            val b = a + k
            if (b > limit) break
            pairs += QueenPos(a, b)
            pairs += QueenPos(b, a)
            used += a
            used += b
            k++
        }
        return pairs
    }

    /** All cold positions inside a `side × side` board (`0 <= x, y < side`). */
    fun coldPositions(side: Int): Set<QueenPos> {
        require(side > 0) { "side must be positive: $side" }
        return coldPairs(side - 1).toSet()
    }
}
