package dev.game.core.games.cages

import dev.game.core.game.Category
import dev.game.core.game.Game
import dev.game.core.game.GameInfo
import dev.game.core.game.GameOption
import dev.game.core.game.Outcome

/** Arithmetic cages: a latin square cut into cages, each with a target and an operation (T26). */
class CagesGame : Game<CagesParams, CagesState, CagesAction> {
    override val info: GameInfo =
        GameInfo(
            "cages",
            "Gaiolas aritméticas",
            Category.LOGIC,
            maxLevel = SIZES_BY_LEVEL.size,
            options =
                listOf(
                    GameOption(
                        id = SIZE,
                        label = "Tamanho",
                        values = listOf(4, 5, 6, 7),
                        exposed = true,
                        fromLevel = { SIZES_BY_LEVEL[it - 1] },
                    ),
                ),
        )

    override fun generate(
        level: Int,
        seed: Long,
    ): CagesParams = generate(level, seed, emptyMap())

    override fun generate(
        level: Int,
        seed: Long,
        options: Map<String, Int>,
    ): CagesParams = TODO()

    override fun apply(
        state: CagesState,
        action: CagesAction,
    ): CagesState = TODO()

    override fun outcome(state: CagesState): Outcome = TODO()

    override fun metrics(state: CagesState): Map<String, Int> = TODO()

    companion object {
        /** The id of the size option (ADR-T22-1). */
        const val SIZE = "size"

        /** The default size of level `n` is `SIZES_BY_LEVEL[n - 1]`. */
        private val SIZES_BY_LEVEL = listOf(4, 4, 5, 6, 6)
    }
}
