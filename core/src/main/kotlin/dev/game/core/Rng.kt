package dev.game.core

/**
 * Seeded random number generator: the only source of randomness in `core`
 * (ADR-0002). SplitMix64, written by hand so a seed yields the same
 * sequence on every Kotlin version (ADR-T01-1).
 */
class Rng(
    seed: Long,
) {
    /** Next 64-bit value of the sequence. */
    fun nextLong(): Long = TODO()

    /** Uniform value in `[from, to]`, both inclusive. Throws if `from > to`. */
    fun nextInt(
        from: Int,
        to: Int,
    ): Int = TODO()

    /** A new generator whose stream is derived from, and independent of, this one. */
    fun split(): Rng = TODO()
}
