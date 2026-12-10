package dev.game.core.games.pattern

import dev.game.core.game.Category
import dev.game.core.game.Game
import dev.game.core.game.GameInfo
import dev.game.core.game.Outcome

/** Visual pattern: painted cells show briefly and the player paints them back (T08). */
class VisualPatternGame : Game<VisualPatternParams, VisualPatternState, VisualPatternAction> {
    override val info: GameInfo = GameInfo("visual-pattern", "Padrão visual", Category.MEMORY, maxLevel = MAX_LEVEL)

    override fun generate(
        level: Int,
        seed: Long,
    ): VisualPatternParams = TODO("generate $level $seed")

    override fun apply(
        state: VisualPatternState,
        action: VisualPatternAction,
    ): VisualPatternState = TODO("apply $action to $state")

    override fun outcome(state: VisualPatternState): Outcome = TODO("outcome of $state")

    override fun metrics(state: VisualPatternState): Map<String, Int> = TODO("metrics of $state")

    companion object {
        private const val MAX_LEVEL = 12

        /** The side of the grid at [level]: 3 to 8. */
        fun sideFor(level: Int): Int = TODO("side of $level")

        /** How many cells [level] paints. */
        fun cellsFor(level: Int): Int = TODO("cells of $level")

        /** How long [level] shows the pattern: 1500 ms down to 800 ms. */
        fun exposureMillisFor(level: Int): Long = TODO("exposure of $level")
    }
}
