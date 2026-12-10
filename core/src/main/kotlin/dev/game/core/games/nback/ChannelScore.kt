package dev.game.core.games.nback

/** How the taps of one channel went. */
data class ChannelScore(
    val hits: Int,
    val falseAlarms: Int,
    val misses: Int,
) {
    /** Hits over hits, false alarms and misses, in whole percent; 100 when all three are zero. */
    val accuracy: Int get() = TODO()
}

/**
 * Scores one channel: [values] is what each step showed and [presses] the
 * steps tapped, where a repeated step counts once. A step is a target when
 * it shows the same value as [n] steps before.
 */
fun scoreChannel(
    values: List<Int>,
    n: Int,
    presses: Collection<Int>,
): ChannelScore = TODO()
