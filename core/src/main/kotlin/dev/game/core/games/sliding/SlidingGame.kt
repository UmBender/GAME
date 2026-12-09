package dev.game.core.games.sliding

import dev.game.core.game.Category
import dev.game.core.game.Game
import dev.game.core.game.GameInfo
import dev.game.core.game.Outcome

/** The sliding puzzle: slide numbered tiles into row order (T12). */
class SlidingGame : Game<SlidingParams, SlidingState, SlidingAction> {
    override val info: GameInfo = GameInfo("sliding", "Deslizante", Category.LOGIC, maxLevel = LEVEL_COUNT)

    override fun generate(
        level: Int,
        seed: Long,
    ): SlidingParams = TODO("$level $seed")

    override fun apply(
        state: SlidingState,
        action: SlidingAction,
    ): SlidingState = TODO("$state $action")

    override fun outcome(state: SlidingState): Outcome = TODO("$state")

    override fun metrics(state: SlidingState): Map<String, Int> = TODO("$state")

    companion object {
        private const val LEVEL_COUNT = 6

        /** The board of [level], in `1..6`. */
        fun levelFor(level: Int): SlidingLevel = TODO("$level")
    }
}
