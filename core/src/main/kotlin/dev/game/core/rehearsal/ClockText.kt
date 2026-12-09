package dev.game.core.rehearsal

/**
 * Writes an elapsed time as a scoreboard clock: `m:ss` under one hour, `h:mm:ss` from
 * one hour on. Fractions of a second are dropped.
 *
 * @throws IllegalArgumentException if [millis] is negative.
 */
fun formatClock(millis: Long): String {
    require(millis >= 0) { "elapsed time must not be negative: $millis" }
    val totalSeconds = millis / MILLIS_PER_SECOND
    val seconds = totalSeconds % SECONDS_PER_MINUTE
    val totalMinutes = totalSeconds / SECONDS_PER_MINUTE
    val minutes = totalMinutes % MINUTES_PER_HOUR
    val hours = totalMinutes / MINUTES_PER_HOUR
    val secondsText = seconds.toString().padStart(2, '0')
    return if (hours == 0L) {
        "$minutes:$secondsText"
    } else {
        "$hours:${minutes.toString().padStart(2, '0')}:$secondsText"
    }
}

private const val MILLIS_PER_SECOND = 1_000L
private const val SECONDS_PER_MINUTE = 60L
private const val MINUTES_PER_HOUR = 60L
