package dev.game.core.games.inequalities

import dev.game.core.game.Category
import dev.game.core.game.Game
import dev.game.core.game.GameInfo
import dev.game.core.game.GameOption
import dev.game.core.game.Outcome

/** Futoshiki / inequalities: a latin square with `<` and `>` clues between adjacent cells (T42). */
class InequalitiesGame : Game<InequalitiesParams, InequalitiesState, InequalitiesAction> {
    override val info: GameInfo =
        GameInfo(
            "inequalities",
            "Desigualdades",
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
    ): InequalitiesParams = TODO()

    override fun generate(
        level: Int,
        seed: Long,
        options: Map<String, Int>,
    ): InequalitiesParams = TODO()

    override fun apply(
        state: InequalitiesState,
        action: InequalitiesAction,
    ): InequalitiesState = TODO()

    override fun outcome(state: InequalitiesState): Outcome = TODO()

    override fun metrics(state: InequalitiesState): Map<String, Int> = TODO()

    companion object {
        /** The id of the size option (ADR-T22-1). */
        const val SIZE = "size"

        private val SIZES = listOf(4, 5, 6, 7)
        private val SIZES_BY_LEVEL = listOf(4, 5, 5, 6, 7)

        /** How many cells of a [size] × [size] board are given at [level]. */
        fun givenCount(
            level: Int,
            size: Int,
        ): Int = TODO()

        /** How many inequality clues of a [size] × [size] board are revealed at [level]. */
        fun clueCount(
            level: Int,
            size: Int,
        ): Int = TODO()
    }
}
