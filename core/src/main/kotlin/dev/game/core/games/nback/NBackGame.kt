package dev.game.core.games.nback

import dev.game.core.Rng
import dev.game.core.game.Category
import dev.game.core.game.Game
import dev.game.core.game.GameInfo
import dev.game.core.game.GameOption
import dev.game.core.game.Outcome
import dev.game.core.progress.LevelRule

/** Dual N-Back: tap when the position or the digit repeats the one N steps back (T09). */
class NBackGame : Game<NBackParams, NBackState, NBackAction> {
    override val info: GameInfo =
        GameInfo(
            "dual-n-back",
            "Dual N-Back",
            Category.MEMORY,
            maxLevel = MAX_LEVEL,
            options =
                listOf(
                    GameOption(
                        id = "steps",
                        label = "Passos",
                        values = (ELIGIBLE_STEPS..MAX_STEPS step STEPS_STEP).toList(),
                        fromLevel = { ELIGIBLE_STEPS },
                    ),
                ),
        )

    override val levelRule: LevelRule = NBackLadder

    override fun generate(
        level: Int,
        seed: Long,
    ): NBackParams {
        val rng = Rng(seed)
        val positions = sequence(level, 0..LAST_POSITION, rng.split())
        val digits = sequence(level, FIRST_DIGIT..LAST_DIGIT, rng.split())
        return NBackParams(level, seed, positions.zip(digits, ::Stimulus))
    }

    override fun apply(
        state: NBackState,
        action: NBackAction,
    ): NBackState {
        if (state.isOver) return state
        val timed = state.copy(elapsedMillis = maxOf(state.elapsedMillis, action.atMillis))
        return if (action is NBackAction.Press && !timed.isOver) press(timed, action) else timed
    }

    /** Marks the step running when [action] happened on its channel. */
    private fun press(
        state: NBackState,
        action: NBackAction.Press,
    ): NBackState {
        val step = stepAt(action.atMillis, state.stimuli.size)
        return when (action.channel) {
            NBackChannel.POSITION -> state.copy(positionPresses = state.positionPresses + step)
            NBackChannel.DIGIT -> state.copy(digitPresses = state.digitPresses + step)
        }
    }

    override fun outcome(state: NBackState): Outcome =
        when {
            !state.isOver -> Outcome.Playing
            positionAccuracy(state) + digitAccuracy(state) >= 2 * NBackLadder.UP_FROM -> Outcome.Won
            else -> Outcome.Lost
        }

    override fun metrics(state: NBackState): Map<String, Int> =
        mapOf(
            N_METRIC to state.n,
            POSITION_METRIC to positionAccuracy(state),
            DIGIT_METRIC to digitAccuracy(state),
        )

    private fun positionAccuracy(state: NBackState): Int =
        scoreChannel(state.stimuli.map { it.position }, state.n, state.positionPresses).accuracy

    private fun digitAccuracy(state: NBackState): Int =
        scoreChannel(state.stimuli.map { it.digit }, state.n, state.digitPresses).accuracy

    /**
     * The values of one channel: `20 + n` of them, of which 5 to 7 of the
     * last 20 repeat the one [n] steps back and the others differ from it.
     */
    private fun sequence(
        n: Int,
        range: IntRange,
        rng: Rng,
    ): List<Int> {
        val open = MutableList(ELIGIBLE_STEPS) { n + it }
        val count = rng.nextInt(MIN_TARGETS, MAX_TARGETS)
        val targets = List(count) { open.removeAt(rng.nextInt(0, open.lastIndex)) }.toSet()
        val values = mutableListOf<Int>()
        repeat(ELIGIBLE_STEPS + n) { step ->
            values +=
                when {
                    step < n -> rng.nextInt(range.first, range.last)
                    step in targets -> values[step - n]
                    else -> other(values[step - n], range, rng)
                }
        }
        return values
    }

    /** A value of [range] other than [value]. */
    private fun other(
        value: Int,
        range: IntRange,
        rng: Rng,
    ): Int {
        val pick = rng.nextInt(range.first, range.last - 1)
        return if (pick >= value) pick + 1 else pick
    }

    companion object {
        private const val MAX_LEVEL = 9

        /** Steps that have something N steps back to repeat. */
        private const val ELIGIBLE_STEPS = 20

        /** The longest match the steps option declares, in [STEPS_STEP] increments. */
        private const val MAX_STEPS = 40
        private const val STEPS_STEP = 10
        private const val MIN_TARGETS = 5
        private const val MAX_TARGETS = 7
        private const val LAST_POSITION = 8
        private const val FIRST_DIGIT = 1
        private const val LAST_DIGIT = 9

        /** How long a step lasts. */
        const val STEP_MILLIS = 2500L

        /** How long the cell stays lit at the start of a step. */
        const val LIT_MILLIS = 500L

        /** Labels of the match record metrics. */
        const val N_METRIC = "N"
        const val POSITION_METRIC = "Precisão da posição (%)"
        const val DIGIT_METRIC = "Precisão do dígito (%)"
    }
}
