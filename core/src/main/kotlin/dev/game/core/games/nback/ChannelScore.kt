package dev.game.core.games.nback

/** How the taps of one channel went. */
data class ChannelScore(
    val hits: Int,
    val falseAlarms: Int,
    val misses: Int,
) {
    /** Hits over hits, false alarms and misses, in whole percent; 100 when all three are zero. */
    val accuracy: Int
        get() {
            val total = hits + falseAlarms + misses
            return if (total == 0) FULL_ACCURACY else hits * FULL_ACCURACY / total
        }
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
): ChannelScore {
    val targets = (n until values.size).filter { values[it] == values[it - n] }.toSet()
    val pressed = presses.toSet()
    val hits = pressed.count { it in targets }
    return ChannelScore(hits = hits, falseAlarms = pressed.size - hits, misses = targets.size - hits)
}

private const val FULL_ACCURACY = 100
