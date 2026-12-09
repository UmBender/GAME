package dev.game.core.games.digitspan

import dev.game.core.Rng
import dev.game.core.game.Category
import dev.game.core.game.Game
import dev.game.core.game.GameInfo
import dev.game.core.game.Outcome

/** Digits light one at a time; type them in order, or backwards in reverse mode (T06). */
class DigitSpanGame : Game<DigitSpanParams, DigitSpanState, SpanAnswer> {
    override val info: GameInfo = GameInfo("digit-span", "Span de dígitos", Category.MEMORY, maxLevel = MAX_LEVEL)

    override fun generate(
        level: Int,
        seed: Long,
    ): DigitSpanParams {
        val lit = litMillis(level)
        val rng = Rng(seed)
        val digits = mutableListOf(rng.nextInt(0, LAST_DIGIT))
        repeat(level + LENGTH_OVER_LEVEL - 1) {
            // Draw among the nine digits other than the previous one.
            val drawn = rng.nextInt(0, LAST_DIGIT - 1)
            digits += if (drawn >= digits.last()) drawn + 1 else drawn
        }
        val reverse = level >= REVERSE_FROM_LEVEL && rng.nextInt(0, 1) == 1
        val mode = if (reverse) SpanMode.REVERSE else SpanMode.DIRECT
        return DigitSpanParams(level, seed, digits, mode, lit)
    }

    override fun apply(
        state: DigitSpanState,
        action: SpanAnswer,
    ): DigitSpanState {
        require(state.answer == null) { "the match is over" }
        require(action.digits.size == state.digits.size) {
            "an answer has ${state.digits.size} digits: ${action.digits}"
        }
        require(action.digits.all { it in 0..LAST_DIGIT }) { "digits are 0 to 9: ${action.digits}" }
        return state.copy(answer = action.digits)
    }

    override fun outcome(state: DigitSpanState): Outcome {
        val answer = state.answer ?: return Outcome.Playing
        return if (DigitSpanChecker.firstError(state.expected, answer) == null) Outcome.Won else Outcome.Lost
    }

    override fun metrics(state: DigitSpanState): Map<String, Int> =
        mapOf(
            "Dígitos" to state.digits.size,
            "Inverso" to if (state.mode == SpanMode.REVERSE) 1 else 0,
            "Erro na posição" to (state.answer?.let { DigitSpanChecker.firstError(state.expected, it) } ?: 0),
        )

    companion object {
        /** Dark time between two digits. */
        const val GAP_MILLIS = 250L

        /** How long each digit stays lit at [level], in `1..10`: from 1000 ms down to 500 ms. */
        fun litMillis(level: Int): Long {
            require(level in 1..MAX_LEVEL) { "level must be in 1..$MAX_LEVEL: $level" }
            // The exact line from 1000 to 500, rounded down: 888.9 ms is 888.
            val steps = (MAX_LEVEL - 1).toLong()
            return (FIRST_LIT_MILLIS * steps - (level - 1) * (FIRST_LIT_MILLIS - LAST_LIT_MILLIS)) / steps
        }

        /** The canonical answer of [params]. */
        fun answerOf(params: DigitSpanParams): List<Int> = params.mode.expected(params.digits)

        private const val MAX_LEVEL = 10
        private const val LENGTH_OVER_LEVEL = 2
        private const val LAST_DIGIT = 9
        private const val REVERSE_FROM_LEVEL = 5
        private const val FIRST_LIT_MILLIS = 1_000L
        private const val LAST_LIT_MILLIS = 500L
    }
}
