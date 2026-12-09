package dev.game.core.games.digitspan

import dev.game.core.game.Category
import dev.game.core.game.Game
import dev.game.core.game.GameInfo
import dev.game.core.game.Outcome

/** Digits light one at a time; type them in order, or backwards in reverse mode (T06). */
class DigitSpanGame : Game<DigitSpanParams, DigitSpanState, SpanAnswer> {
    override val info: GameInfo = GameInfo("digit-span", "Span de dígitos", Category.MEMORY, maxLevel = 10)

    override fun generate(
        level: Int,
        seed: Long,
    ): DigitSpanParams = TODO()

    override fun apply(
        state: DigitSpanState,
        action: SpanAnswer,
    ): DigitSpanState = TODO()

    override fun outcome(state: DigitSpanState): Outcome = TODO()

    override fun metrics(state: DigitSpanState): Map<String, Int> = TODO()

    companion object {
        /** Dark time between two digits. */
        const val GAP_MILLIS = 250L

        /** How long each digit stays lit at [level], in `1..10`: from 1000 ms down to 500 ms. */
        fun litMillis(level: Int): Long = TODO()

        /** The canonical answer of [params]. */
        fun answerOf(params: DigitSpanParams): List<Int> = TODO()
    }
}
