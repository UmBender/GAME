package dev.game.core

/** Monotonic time source in milliseconds, injected wherever time is read (ADR-0002). */
fun interface Clock {
    fun nowMillis(): Long
}

/** Clock for tests: stands still until [advance] is called. */
class FakeClock(
    startMillis: Long = 0L,
) : Clock {
    private var now: Long = startMillis

    override fun nowMillis(): Long = now

    /** Moves the clock forward by [millis]; negative values are rejected. */
    fun advance(millis: Long) {
        require(millis >= 0) { "a clock cannot go back: $millis ms" }
        now += millis
    }
}
