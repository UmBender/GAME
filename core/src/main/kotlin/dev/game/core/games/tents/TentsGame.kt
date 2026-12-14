package dev.game.core.games.tents

import dev.game.core.game.Category
import dev.game.core.game.Game
import dev.game.core.game.GameInfo
import dev.game.core.game.GameOption
import dev.game.core.game.Outcome

/** Tents and Trees: place tents next to trees with no touching tents and matching border totals (T44). */
class TentsGame : Game<TentsParams, TentsState, TentsAction> {
    override val info: GameInfo =
        GameInfo(
            id = "tents",
            name = "Barracas e árvores",
            category = Category.LOGIC,
            maxLevel = LEVELS.size,
            options =
                listOf(
                    GameOption(
                        id = SIDE,
                        label = "Lado",
                        values = SIDES,
                        exposed = true,
                        fromLevel = { LEVELS[it - 1].side },
                    ),
                ),
        )

    override fun generate(
        level: Int,
        seed: Long,
    ): TentsParams = generate(level, seed, emptyMap())

    override fun generate(
        level: Int,
        seed: Long,
        options: Map<String, Int>,
    ): TentsParams = TODO()

    override fun apply(
        state: TentsState,
        action: TentsAction,
    ): TentsState = TODO()

    override fun outcome(state: TentsState): Outcome = TODO()

    override fun metrics(state: TentsState): Map<String, Int> = TODO()

    private data class TentsLevel(
        val side: Int,
        val tentPercent: Int,
        val cluePercent: Int,
    )

    companion object {
        /** The id of the grid side option (ADR-T22-1). */
        const val SIDE = "side"

        private val SIDES = listOf(6, 8, 10)
        private val LEVELS =
            listOf(
                TentsLevel(side = 6, tentPercent = 14, cluePercent = 100),
                TentsLevel(side = 6, tentPercent = 20, cluePercent = 100),
                TentsLevel(side = 8, tentPercent = 17, cluePercent = 100),
                TentsLevel(side = 8, tentPercent = 18, cluePercent = 85),
                TentsLevel(side = 10, tentPercent = 18, cluePercent = 80),
            )

        /** Number of tents/trees placed on a [side] × [side] board at [level]. */
        fun targetTents(
            level: Int,
            side: Int,
        ): Int = TODO()

        /** Number of border clues revealed on a [side] × [side] board at [level]. */
        fun clueCount(
            level: Int,
            side: Int,
        ): Int = TODO()
    }
}
