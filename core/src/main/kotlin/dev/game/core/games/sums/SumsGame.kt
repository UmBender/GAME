package dev.game.core.games.sums

import dev.game.core.game.Category
import dev.game.core.game.Game
import dev.game.core.game.GameInfo
import dev.game.core.game.Outcome

/**
 * Row and column sums: the player turns cells off until the numbers left
 * on add up to the target of every row and column (T13).
 */
class SumsGame : Game<SumsParams, SumsState, SumsAction> {
    override val info: GameInfo = GameInfo("sums", "Somas de linha e coluna", Category.LOGIC, maxLevel = MAX_LEVEL)

    override fun generate(
        level: Int,
        seed: Long,
    ): SumsParams = TODO()

    override fun apply(
        state: SumsState,
        action: SumsAction,
    ): SumsState = TODO()

    override fun outcome(state: SumsState): Outcome = TODO()

    override fun metrics(state: SumsState): Map<String, Int> = TODO()

    companion object {
        private const val MAX_LEVEL = 5

        /** The board of [level], in `1..5`. */
        fun levelFor(level: Int): SumsLevel = TODO()
    }
}
