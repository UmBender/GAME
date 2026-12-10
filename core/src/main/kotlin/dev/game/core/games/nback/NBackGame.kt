package dev.game.core.games.nback

import dev.game.core.game.Category
import dev.game.core.game.Game
import dev.game.core.game.GameInfo
import dev.game.core.game.Outcome
import dev.game.core.progress.LevelRule

/** Dual N-Back: tap when the position or the digit repeats the one N steps back (T09). */
class NBackGame : Game<NBackParams, NBackState, NBackAction> {
    override val info: GameInfo = GameInfo("dual-n-back", "Dual N-Back", Category.MEMORY, maxLevel = MAX_LEVEL)

    override val levelRule: LevelRule = NBackLadder

    override fun generate(
        level: Int,
        seed: Long,
    ): NBackParams = TODO()

    override fun apply(
        state: NBackState,
        action: NBackAction,
    ): NBackState = TODO()

    override fun outcome(state: NBackState): Outcome = TODO()

    override fun metrics(state: NBackState): Map<String, Int> = TODO()

    companion object {
        private const val MAX_LEVEL = 9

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
