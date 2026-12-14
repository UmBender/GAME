package dev.game.core.games.arearect

import dev.game.core.game.Category
import dev.game.core.game.Game
import dev.game.core.game.GameInfo
import dev.game.core.game.GameOption
import dev.game.core.game.Outcome

/** Area Rectangles (Shikaku): partition the grid into rectangles whose areas match their single clue (T45). */
class AreaRectGame : Game<AreaRectParams, AreaRectState, AreaRectAction> {
    override val info: GameInfo =
        GameInfo(
            id = "area_rectangles",
            name = "Retângulos de área",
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
    ): AreaRectParams = generate(level, seed, emptyMap())

    override fun generate(
        level: Int,
        seed: Long,
        options: Map<String, Int>,
    ): AreaRectParams = TODO("generate recursive partition")

    override fun apply(
        state: AreaRectState,
        action: AreaRectAction,
    ): AreaRectState = TODO("apply action")

    override fun outcome(state: AreaRectState): Outcome = TODO("compute outcome")

    override fun metrics(state: AreaRectState): Map<String, Int> = TODO("compute metrics")

    private data class AreaRectLevel(
        val side: Int,
        val maxArea: Int,
    )

    companion object {
        /** The id of the grid side option (ADR-T22-1). */
        const val SIDE = "side"

        private val SIDES = listOf(5, 6, 7, 8)
        private val LEVELS =
            listOf(
                AreaRectLevel(side = 5, maxArea = 6),
                AreaRectLevel(side = 5, maxArea = 9),
                AreaRectLevel(side = 6, maxArea = 12),
                AreaRectLevel(side = 7, maxArea = 15),
                AreaRectLevel(side = 8, maxArea = 18),
            )

        /** Maximum allowed rectangle area for [level] in `1..5`. */
        fun maxAreaForLevel(level: Int): Int = TODO("return maxArea for level")
    }
}
