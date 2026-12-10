package dev.game.core.games.pairs

import dev.game.core.game.Category
import dev.game.core.game.Game
import dev.game.core.game.GameInfo
import dev.game.core.game.GameOption
import dev.game.core.game.Outcome

/** Hidden pairs: every card shows for a while, then the pairs are found from memory (T31). */
class HiddenPairsGame : Game<PairsParams, PairsState, PairsAction> {
    override val info: GameInfo =
        GameInfo(
            "hidden_pairs",
            "Pares ocultos",
            Category.MEMORY,
            maxLevel = LEVELS.size,
            options =
                listOf(
                    GameOption(
                        id = "pairs",
                        label = "Pares",
                        values = LEVELS.map { it.pairs },
                        fromLevel = { levelRow(it).pairs },
                    ),
                ),
        )

    override fun generate(
        level: Int,
        seed: Long,
    ): PairsParams = TODO()

    override fun apply(
        state: PairsState,
        action: PairsAction,
    ): PairsState = TODO()

    override fun outcome(state: PairsState): Outcome = TODO()

    override fun metrics(state: PairsState): Map<String, Int> = TODO()

    companion object {
        /** How long a wrong pair stays visible. */
        const val FLIP_BACK_MILLIS = 800L

        private val LEVELS =
            listOf(
                PairsLevel(pairs = 6, rows = 3, cols = 4, peekMillis = 6000, allowedMistakes = 6),
                PairsLevel(pairs = 8, rows = 4, cols = 4, peekMillis = 7000, allowedMistakes = 6),
                PairsLevel(pairs = 10, rows = 4, cols = 5, peekMillis = 8000, allowedMistakes = 6),
                PairsLevel(pairs = 12, rows = 4, cols = 6, peekMillis = 8000, allowedMistakes = 5),
                PairsLevel(pairs = 15, rows = 5, cols = 6, peekMillis = 9000, allowedMistakes = 5),
                PairsLevel(pairs = 18, rows = 6, cols = 6, peekMillis = 10000, allowedMistakes = 4),
            )

        /** The row of the level table for [level]. */
        fun levelRow(level: Int): PairsLevel {
            require(level in 1..LEVELS.size) { "level must be in 1..${LEVELS.size}: $level" }
            return LEVELS[level - 1]
        }
    }
}
