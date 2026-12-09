package dev.game.app

import android.os.SystemClock
import dev.game.core.Clock

/** The device clock: the only place in `app` that reads system time (ADR-0002). */
object RealClock : Clock {
    override fun nowMillis(): Long = SystemClock.elapsedRealtime()
}
