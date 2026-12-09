package dev.game.core.flash

import dev.game.core.Clock

/**
 * The phases of a memory game from [config], timed by [clock] from
 * creation: memorize, the optional transform, then recall (ADR-T04-1).
 */
class FlashPhases(
    val config: FlashConfig,
    private val clock: Clock,
) {
    private val startedAt: Long = clock.nowMillis()
    private val slot: Slot = slotOf(config.exposure)

    /** When memorizing ends, in ms since creation; null until an input ends an untimed exposure. */
    private var memorizeEnd: Long? = memorizeMillis(config.exposure)

    /** The phase at the clock's current time. */
    fun phase(): FlashPhase {
        val elapsed = elapsed()
        val end = memorizeEnd
        return when {
            end == null || elapsed < end -> FlashPhase.Memorize(visibleItemAt(elapsed))
            elapsed < end + config.transformMillis -> FlashPhase.Transform
            else -> FlashPhase.Recall
        }
    }

    /** Takes an input at the current time and says what it did. */
    fun input(): FlashInput =
        when (phase()) {
            is FlashPhase.Memorize ->
                if (config.endsOnInput) {
                    memorizeEnd = elapsed()
                    FlashInput.EndsMemorize
                } else {
                    FlashInput.Ignored
                }
            FlashPhase.Transform -> FlashInput.Ignored
            FlashPhase.Recall -> FlashInput.Accepted
        }

    /** How long until the phase or the visible item changes, or null if only an input (or nothing) changes it. */
    fun millisToNextChange(): Long? {
        val elapsed = elapsed()
        val end = memorizeEnd ?: return null
        val transformEnd = end + config.transformMillis
        return when {
            elapsed < end -> minOf(itemChangeAfter(elapsed), end) - elapsed
            elapsed < transformEnd -> transformEnd - elapsed
            else -> null
        }
    }

    private fun elapsed(): Long = clock.nowMillis() - startedAt

    private fun visibleItemAt(elapsed: Long): Int? =
        if (elapsed % slot.totalMillis < slot.onMillis) (elapsed / slot.totalMillis).toInt() else null

    /** When the lit item next goes dark or the next one lights. */
    private fun itemChangeAfter(elapsed: Long): Long {
        val slotStart = elapsed / slot.totalMillis * slot.totalMillis
        return slotStart + if (elapsed - slotStart < slot.onMillis) slot.onMillis else slot.totalMillis
    }

    /** One item's time: lit for [onMillis], then dark until [totalMillis]. */
    private class Slot(
        val onMillis: Long,
        val totalMillis: Long,
    )

    private companion object {
        /** A whole exposure is a single item that stays lit until memorizing ends. */
        fun slotOf(exposure: Exposure): Slot =
            when (exposure) {
                is Exposure.Whole -> Slot(onMillis = Long.MAX_VALUE, totalMillis = Long.MAX_VALUE)
                is Exposure.Sequence -> Slot(exposure.onMillis, exposure.onMillis + exposure.gapMillis)
            }

        fun memorizeMillis(exposure: Exposure): Long? =
            when (exposure) {
                is Exposure.Whole -> exposure.millis
                is Exposure.Sequence -> exposure.count * exposure.onMillis + (exposure.count - 1) * exposure.gapMillis
            }
    }
}
