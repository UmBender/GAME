package dev.game.core

/** Monotonic time source in milliseconds, injected wherever time is read (ADR-0002). */
fun interface Clock {
    fun nowMillis(): Long
}

/** Clock for tests: stands still until [advance] is called. */
class FakeClock(
    startMillis: Long = 0L,
) : Clock {
    override fun nowMillis(): Long = TODO()

    /** Moves the clock forward by [millis]; negative values are rejected. */
    fun advance(millis: Long): Unit = TODO()
}
