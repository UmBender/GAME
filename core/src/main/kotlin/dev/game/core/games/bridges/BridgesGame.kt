package dev.game.core.games.bridges

import dev.game.core.game.Category
import dev.game.core.game.Game
import dev.game.core.game.GameInfo
import dev.game.core.game.GameOption
import dev.game.core.game.Outcome

/**
 * Bridges: the player joins numbered islands with straight bridges until
 * every number is met and all islands are connected (T28).
 */
class BridgesGame : Game<BridgesParams, BridgesState, BridgesAction> {
    override val info: GameInfo =
        GameInfo(
            "bridges",
            "Pontes",
            Category.LOGIC,
            maxLevel = LEVELS.size,
            options =
                listOf(
                    GameOption(
                        id = "side",
                        label = "Lado",
                        values = listOf(7, 9, 11, 13),
                        exposed = true,
                        fromLevel = { levelFor(it).side },
                    ),
                ),
        )

    override fun generate(
        level: Int,
        seed: Long,
    ): BridgesParams = TODO()

    override fun generate(
        level: Int,
        seed: Long,
        options: Map<String, Int>,
    ): BridgesParams = TODO()

    override fun apply(
        state: BridgesState,
        action: BridgesAction,
    ): BridgesState = TODO()

    override fun outcome(state: BridgesState): Outcome = TODO()

    override fun metrics(state: BridgesState): Map<String, Int> = TODO()

    companion object {
        /** Level `n` is `LEVELS[n - 1]` (table in the T28 note). */
        private val LEVELS =
            listOf(
                BridgesLevel(side = 7, islandPercent = 12, doubles = false, extraPercent = 0),
                BridgesLevel(side = 7, islandPercent = 15, doubles = true, extraPercent = 0),
                BridgesLevel(side = 9, islandPercent = 18, doubles = true, extraPercent = 10),
                BridgesLevel(side = 11, islandPercent = 20, doubles = true, extraPercent = 20),
                BridgesLevel(side = 13, islandPercent = 22, doubles = true, extraPercent = 30),
            )

        /** The rules of [level], in `1..5`. */
        fun levelFor(level: Int): BridgesLevel {
            require(level in 1..LEVELS.size) { "level must be in 1..${LEVELS.size}: $level" }
            return LEVELS[level - 1]
        }

        /** How many islands a board of [side] aims for at [level]. */
        fun islandTarget(
            level: Int,
            side: Int,
        ): Int = TODO()
    }
}
