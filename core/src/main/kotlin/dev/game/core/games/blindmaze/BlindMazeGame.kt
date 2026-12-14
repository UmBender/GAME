package dev.game.core.games.blindmaze

import dev.game.core.game.Category
import dev.game.core.game.Game
import dev.game.core.game.GameInfo
import dev.game.core.game.GameOption
import dev.game.core.game.Outcome

/**
 * Labirinto invisível (T39): a perfect maze flashes briefly, then its interior
 * walls vanish while the player navigates from `(0, 0)` to `(side - 1, side - 1)`
 * from memory.
 */
class BlindMazeGame : Game<BlindMazeParams, BlindMazeState, BlindMazeAction> {
    override val info: GameInfo =
        GameInfo(
            id = "blind_maze",
            name = "Labirinto invisível",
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
    ): BlindMazeParams = TODO()

    override fun generate(
        level: Int,
        seed: Long,
        options: Map<String, Int>,
    ): BlindMazeParams = TODO()

    override fun apply(
        state: BlindMazeState,
        action: BlindMazeAction,
    ): BlindMazeState = TODO()

    override fun outcome(state: BlindMazeState): Outcome = TODO()

    override fun metrics(state: BlindMazeState): Map<String, Int> = TODO()

    companion object {
        const val SIDE_OPTION = "side"
        const val MAX_LEVEL = 5
        val SIDE_VALUES = listOf(5, 6, 7, 8)
        private val LEVEL_SIDES = listOf(5, 5, 6, 7, 8)

        /** Default maze side for [level] in `1..5`. */
        fun sideFor(level: Int): Int {
            require(level in 1..MAX_LEVEL) { "level must be in 1..$MAX_LEVEL: $level" }
            return LEVEL_SIDES[level - 1]
        }

        /** Flash display duration in milliseconds for [level] in `1..5`. */
        fun displayMillisFor(level: Int): Long = TODO()

        /** Maximum allowed wall bumps before losing for [level] in `1..5`. */
        fun bumpLimitFor(level: Int): Int = TODO()
    }
}
