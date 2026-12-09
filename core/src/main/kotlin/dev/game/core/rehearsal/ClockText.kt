package dev.game.core.rehearsal

/**
 * Writes an elapsed time as a scoreboard clock: `m:ss` under one hour, `h:mm:ss` from
 * one hour on. Fractions of a second are dropped.
 *
 * @throws IllegalArgumentException if [millis] is negative.
 */
fun formatClock(millis: Long): String = TODO("T18 behaviour: format $millis")
