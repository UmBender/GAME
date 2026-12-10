package dev.game.core.games.nonogram

import dev.game.core.game.Category
import dev.game.core.game.Game
import dev.game.core.game.GameInfo
import dev.game.core.game.GameOption
import dev.game.core.game.Outcome

/** Nonogram: the player fills cells until every row and column shows the runs of its clue (T24). */
class NonogramGame : Game<NonogramParams, NonogramState, NonogramAction> {
    override val info: GameInfo =
        GameInfo(
            "nonogram",
            "Nonograma",
            Category.LOGIC,
            maxLevel = LEVELS.size,
            options =
                listOf(
                    GameOption(
                        id = SIDE,
                        label = "Lado",
                        values = listOf(5, 10, 15),
                        exposed = true,
                        fromLevel = { levelFor(it).side },
                    ),
                ),
        )

    override fun generate(
        level: Int,
        seed: Long,
    ): NonogramParams = TODO()

    override fun generate(
        level: Int,
        seed: Long,
        options: Map<String, Int>,
    ): NonogramParams = TODO()

    override fun apply(
        state: NonogramState,
        action: NonogramAction,
    ): NonogramState = TODO()

    override fun outcome(state: NonogramState): Outcome = TODO()

    override fun metrics(state: NonogramState): Map<String, Int> = TODO()

    companion object {
        private const val SIDE = "side"

        /** Level `n` is `LEVELS[n - 1]` (table in the T24 note). */
        private val LEVELS =
            listOf(
                NonogramLevel(side = 5, density = 65),
                NonogramLevel(side = 5, density = 60),
                NonogramLevel(side = 10, density = 55),
                NonogramLevel(side = 10, density = 50),
                NonogramLevel(side = 15, density = 45),
            )

        /** The grid of [level], in `1..5`. */
        fun levelFor(level: Int): NonogramLevel {
            require(level in 1..LEVELS.size) { "level must be in 1..${LEVELS.size}: $level" }
            return LEVELS[level - 1]
        }
    }
}
