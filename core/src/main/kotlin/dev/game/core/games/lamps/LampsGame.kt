package dev.game.core.games.lamps

import dev.game.core.game.Category
import dev.game.core.game.Game
import dev.game.core.game.GameInfo
import dev.game.core.game.GameOption
import dev.game.core.game.Outcome
import dev.game.core.game.resolveOptions

/** Light up (T30): place lamps so every white cell is lit and no lamp sees another. */
class LampsGame : Game<LampsParams, LampsState, LampsAction> {
    override val info: GameInfo =
        GameInfo(
            "lamps",
            "Lâmpadas",
            Category.LOGIC,
            maxLevel = LEVELS.size,
            options =
                listOf(
                    GameOption(
                        id = SIDE,
                        label = "Lado",
                        values = listOf(SMALL, MEDIUM, LARGE),
                        exposed = true,
                        fromLevel = { levelFor(it).side },
                    ),
                ),
        )

    override fun generate(
        level: Int,
        seed: Long,
    ): LampsParams = generate(level, seed, resolveOptions(info, level, emptyMap()))

    override fun generate(
        level: Int,
        seed: Long,
        options: Map<String, Int>,
    ): LampsParams = TODO()

    override fun apply(
        state: LampsState,
        action: LampsAction,
    ): LampsState = TODO()

    override fun outcome(state: LampsState): Outcome = TODO()

    override fun metrics(state: LampsState): Map<String, Int> = TODO()

    companion object {
        /** The id of the side option (ADR-T22-1). */
        const val SIDE = "side"

        private const val SMALL = 7
        private const val MEDIUM = 10
        private const val LARGE = 14

        /** Level `n` is `LEVELS[n - 1]` (table in the T30 note). */
        private val LEVELS =
            listOf(
                LampsLevel(side = SMALL, numberedPercent = 100),
                LampsLevel(side = SMALL, numberedPercent = 80),
                LampsLevel(side = MEDIUM, numberedPercent = 60),
                LampsLevel(side = MEDIUM, numberedPercent = 45),
                LampsLevel(side = LARGE, numberedPercent = 30),
            )

        /** The row of [level], in `1..5`. */
        fun levelFor(level: Int): LampsLevel {
            require(level in 1..LEVELS.size) { "level must be in 1..${LEVELS.size}: $level" }
            return LEVELS[level - 1]
        }
    }
}
