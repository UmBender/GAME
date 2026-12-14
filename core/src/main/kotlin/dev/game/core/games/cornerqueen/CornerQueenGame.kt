package dev.game.core.games.cornerqueen

import dev.game.core.game.Category
import dev.game.core.game.Game
import dev.game.core.game.GameInfo
import dev.game.core.game.GameOption
import dev.game.core.game.Outcome

/**
 * Rainha no canto contra o app (Wythoff's game, T33): move the queen left,
 * down, or diagonally down-left; whoever reaches `(0, 0)` wins.
 */
class CornerQueenGame : Game<CornerQueenParams, CornerQueenState, CornerQueenAction> {
    override val info: GameInfo =
        GameInfo(
            id = "corner_queen",
            name = "Rainha no canto",
            category = Category.LOGIC,
            maxLevel = LEVEL_SIDES.size,
            options =
                listOf(
                    GameOption(
                        id = SIDE_OPTION,
                        label = "Lado",
                        values = LEVEL_SIDES,
                        exposed = false,
                        fromLevel = ::levelFor,
                    ),
                ),
        )

    override fun generate(
        level: Int,
        seed: Long,
    ): CornerQueenParams = TODO()

    override fun generate(
        level: Int,
        seed: Long,
        options: Map<String, Int>,
    ): CornerQueenParams = TODO()

    override fun apply(
        state: CornerQueenState,
        action: CornerQueenAction,
    ): CornerQueenState = TODO()

    override fun outcome(state: CornerQueenState): Outcome = TODO()

    override fun metrics(state: CornerQueenState): Map<String, Int> = TODO()

    companion object {
        const val SIDE_OPTION = "side"
        const val HINT_MAX_LEVEL = 2
        private val LEVEL_SIDES = listOf(8, 12, 16, 20, 25)

        /** Board side for [level] in `1..5`. */
        fun levelFor(level: Int): Int {
            require(level in 1..LEVEL_SIDES.size) { "level must be in 1..${LEVEL_SIDES.size}: $level" }
            return LEVEL_SIDES[level - 1]
        }
    }
}
