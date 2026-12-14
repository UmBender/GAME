package dev.game.core.games.skyscrapers

import dev.game.core.game.Category
import dev.game.core.game.Game
import dev.game.core.game.GameInfo
import dev.game.core.game.GameOption
import dev.game.core.game.Outcome

/** Skyscrapers: a latin square with building visibility clues along all four borders (T43). */
class SkyscrapersGame : Game<SkyscrapersParams, SkyscrapersState, SkyscrapersAction> {
    override val info: GameInfo =
        GameInfo(
            "skyscrapers",
            "Arranha-céus",
            Category.LOGIC,
            maxLevel = SIZES_BY_LEVEL.size,
            options =
                listOf(
                    GameOption(
                        id = SIZE,
                        label = "Tamanho",
                        values = SIZES,
                        exposed = true,
                        fromLevel = { SIZES_BY_LEVEL[it - 1] },
                    ),
                ),
        )

    override fun generate(
        level: Int,
        seed: Long,
    ): SkyscrapersParams = TODO()

    override fun generate(
        level: Int,
        seed: Long,
        options: Map<String, Int>,
    ): SkyscrapersParams = TODO()

    override fun apply(
        state: SkyscrapersState,
        action: SkyscrapersAction,
    ): SkyscrapersState = TODO()

    override fun outcome(state: SkyscrapersState): Outcome = TODO()

    override fun metrics(state: SkyscrapersState): Map<String, Int> = TODO()

    companion object {
        /** The id of the size option (ADR-T22-1). */
        const val SIZE = "size"

        private val SIZES = listOf(4, 5, 6)
        private val SIZES_BY_LEVEL = listOf(4, 4, 5, 5, 6)

        /** How many cells of a [size] × [size] board are given at [level]. */
        fun givenCount(
            level: Int,
            size: Int,
        ): Int = TODO()

        /** How many border clues of a [size] × [size] board are revealed at [level]. */
        fun clueCount(
            level: Int,
            size: Int,
        ): Int = TODO()
    }
}
