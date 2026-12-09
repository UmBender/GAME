package dev.game.core.games.digitspan

import dev.game.core.flash.Exposure
import dev.game.core.flash.FlashConfig
import dev.game.core.game.GameParams

/** Whether the digits are typed in the order shown or backwards. */
enum class SpanMode {
    DIRECT,
    REVERSE,
    ;

    /** What the player must type after seeing [shown]. */
    fun expected(shown: List<Int>): List<Int> = if (this == REVERSE) shown.reversed() else shown
}

/** The digits the player typed, sent when the last one is typed. */
data class SpanAnswer(
    val digits: List<Int>,
)

/** A match: the [digits] shown, the [mode], how they are shown ([flash]) and the [answer], once given. */
data class DigitSpanState(
    val digits: List<Int>,
    val mode: SpanMode,
    val flash: FlashConfig,
    val answer: List<Int>? = null,
) {
    val expected: List<Int> get() = mode.expected(digits)
}

data class DigitSpanParams(
    override val level: Int,
    override val seed: Long,
    val digits: List<Int>,
    val mode: SpanMode,
    val litMillis: Long,
) : GameParams<DigitSpanState> {
    /** One digit at a time, lit [litMillis], dark between digits (ADR-T04-1). */
    val flash: FlashConfig get() = FlashConfig(Exposure.Sequence(digits.size, litMillis, DigitSpanGame.GAP_MILLIS))

    override val initialState: DigitSpanState get() = DigitSpanState(digits, mode, flash)
}
