package dev.game.core.games.latinblocks

import dev.game.core.game.Category
import dev.game.core.game.Game
import dev.game.core.game.GameInfo
import dev.game.core.game.GameOption
import dev.game.core.game.Outcome
import dev.game.core.latin.BlockShape

/** Latin square with blocks: complete the grid so rows, columns and blocks hold `1..N` once (T25). */
class LatinBlocksGame : Game<LatinBlocksParams, LatinBlocksState, LatinBlocksAction> {
    override val info: GameInfo =
        GameInfo(
            "latin_blocks",
            "Quadrado latino",
            Category.LOGIC,
            maxLevel = SIZES_BY_LEVEL.size,
            options =
                listOf(
                    GameOption(
                        id = SIZE,
                        label = "Tamanho",
                        values = SIZES_BY_LEVEL.distinct(),
                        exposed = true,
                        fromLevel = { SIZES_BY_LEVEL[it - 1] },
                    ),
                ),
        )

    override fun generate(
        level: Int,
        seed: Long,
    ): LatinBlocksParams = TODO()

    override fun generate(
        level: Int,
        seed: Long,
        options: Map<String, Int>,
    ): LatinBlocksParams = TODO()

    override fun apply(
        state: LatinBlocksState,
        action: LatinBlocksAction,
    ): LatinBlocksState = TODO()

    override fun outcome(state: LatinBlocksState): Outcome = TODO()

    override fun metrics(state: LatinBlocksState): Map<String, Int> = TODO()

    companion object {
        /** The id of the size option (ADR-T22-1). */
        const val SIZE = "size"

        /** The default size of level `n` is `SIZES_BY_LEVEL[n - 1]`. */
        private val SIZES_BY_LEVEL = listOf(4, 6, 9, 9, 9)

        /** The block shape of a board of [size] 4, 6 or 9. */
        fun blocksFor(size: Int): BlockShape = TODO()

        /** How many cells of a [size] × [size] board are given at [level]. */
        fun givenCount(
            level: Int,
            size: Int,
        ): Int = TODO()
    }
}
