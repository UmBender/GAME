package dev.game.core

/**
 * Seeded random number generator: the only source of randomness in `core`
 * (ADR-0002). SplitMix64, written by hand so a seed yields the same
 * sequence on every Kotlin version (ADR-T01-1).
 */
class Rng(
    seed: Long,
) {
    private var state: Long = seed

    /** Next 64-bit value of the sequence. */
    fun nextLong(): Long {
        state += GOLDEN_GAMMA
        var z = state
        z = (z xor (z ushr SHIFT_1)) * MIX_1
        z = (z xor (z ushr SHIFT_2)) * MIX_2
        return z xor (z ushr SHIFT_3)
    }

    /** Uniform value in `[from, to]`, both inclusive. Throws if `from > to`. */
    fun nextInt(
        from: Int,
        to: Int,
    ): Int {
        require(from <= to) { "from ($from) must not be greater than to ($to)" }
        val bound = to.toLong() - from.toLong() + 1
        // Reject the top of the range so every value is equally likely.
        val limit = Long.MAX_VALUE - Long.MAX_VALUE % bound
        var candidate: Long
        do {
            candidate = nextLong() ushr 1
        } while (candidate >= limit)
        return (from + candidate % bound).toInt()
    }

    /** A new generator whose stream is derived from, and independent of, this one. */
    fun split(): Rng = Rng(nextLong())

    private companion object {
        const val GOLDEN_GAMMA = -0x61c8864680b583ebL
        const val MIX_1 = -0x40a7b892e31b1a47L
        const val MIX_2 = -0x6b2fb644ecceee15L
        const val SHIFT_1 = 30
        const val SHIFT_2 = 27
        const val SHIFT_3 = 31
    }
}
