package dev.game.core.games.flashmines

import dev.game.core.game.Category
import dev.game.core.game.Game
import dev.game.core.game.GameInfo
import dev.game.core.game.GameOption
import dev.game.core.game.Outcome

/**
 * Campo minado relâmpago (T38): mines flash briefly, then vanish while the
 * player crosses orthogonally from row 0 to the bottom row from memory.
 */
class FlashMinesGame : Game<FlashMinesParams, FlashMinesState, FlashMinesAction> {
    override val info: GameInfo =
        GameInfo(
            id = "flash_mines",
            name = "Campo minado relâmpago",
            category = Category.MEMORY,
            maxLevel = MAX_LEVEL,
            options =
                listOf(
                    GameOption(
                        id = SIDE_OPTION,
                        label = "Lado",
                        values = SIDE_VALUES,
                        exposed = true,
                        fromLevel = ::sideFor,
                    ),
                ),
        )

    override fun generate(
        level: Int,
        seed: Long,
    ): FlashMinesParams = TODO()

    override fun generate(
        level: Int,
        seed: Long,
        options: Map<String, Int>,
    ): FlashMinesParams = TODO()

    override fun apply(
        state: FlashMinesState,
        action: FlashMinesAction,
    ): FlashMinesState = TODO()

    override fun outcome(state: FlashMinesState): Outcome = TODO()

    override fun metrics(state: FlashMinesState): Map<String, Int> = TODO()

    companion object {
        const val SIDE_OPTION = "side"
        const val MAX_LEVEL = 5
        val SIDE_VALUES = listOf(5, 6, 7)
        private val LEVEL_SIDES = listOf(5, 5, 6, 6, 7)

        /** Default board side for [level] in `1..5`. */
        fun sideFor(level: Int): Int {
            require(level in 1..MAX_LEVEL) { "level must be in 1..$MAX_LEVEL: $level" }
            return LEVEL_SIDES[level - 1]
        }

        /** Mine density percentage for [level] in `1..5`. */
        fun densityPercentFor(level: Int): Int = TODO()

        /** Flash display duration in milliseconds for [level] in `1..5`. */
        fun displayMillisFor(level: Int): Long = TODO()

        /** Number of mines for [level] and board [side], leaving room for a safe path. */
        fun mineCountFor(
            level: Int,
            side: Int,
        ): Int = TODO()
    }
}
