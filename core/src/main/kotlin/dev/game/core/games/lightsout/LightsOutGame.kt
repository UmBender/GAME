package dev.game.core.games.lightsout

import dev.game.core.game.Category
import dev.game.core.game.Game
import dev.game.core.game.GameInfo
import dev.game.core.game.Outcome

/**
 * Lights out: a tap toggles a cell and its orthogonal neighbors, and the
 * goal is to turn every light off. The board is scrambled from dark, so
 * it always has a solution (T11).
 */
class LightsOutGame : Game<LightsOutParams, LightsOutState, LightsOutAction> {
    override val info: GameInfo = GameInfo("lights-out", "Apaga-luzes", Category.LOGIC, maxLevel = LEVELS.size)

    override fun generate(
        level: Int,
        seed: Long,
    ): LightsOutParams = TODO()

    override fun apply(
        state: LightsOutState,
        action: LightsOutAction,
    ): LightsOutState = TODO()

    override fun outcome(state: LightsOutState): Outcome = TODO()

    override fun metrics(state: LightsOutState): Map<String, Int> = TODO()

    companion object {
        /** Level `n` is `LEVELS[n - 1]` (table in the T11 note). */
        private val LEVELS =
            listOf(
                LightsOutLevel(side = 3, scramble = 3),
                LightsOutLevel(side = 4, scramble = 5),
                LightsOutLevel(side = 5, scramble = 7),
                LightsOutLevel(side = 6, scramble = 9),
                LightsOutLevel(side = 7, scramble = 11),
            )

        /** The board of [level], in `1..5`. */
        fun levelFor(level: Int): LightsOutLevel = TODO()
    }
}
