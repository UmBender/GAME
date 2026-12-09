package dev.game.core.games.chimp

import dev.game.core.flash.Exposure
import dev.game.core.flash.FlashConfig
import dev.game.core.game.Category
import dev.game.core.game.Game
import dev.game.core.game.GameInfo
import dev.game.core.game.Outcome

/**
 * The chimp test: numbers 1 to N show on the board until the player taps
 * the 1; then the rest are covered and must be tapped in order (T07).
 */
class ChimpGame : Game<ChimpParams, ChimpState, ChimpTap> {
    override val info: GameInfo = GameInfo("chimp-test", "Teste do chimpanzé", Category.MEMORY, maxLevel = MAX_LEVEL)

    override fun generate(
        level: Int,
        seed: Long,
    ): ChimpParams = TODO()

    override fun apply(
        state: ChimpState,
        action: ChimpTap,
    ): ChimpState = TODO()

    override fun outcome(state: ChimpState): Outcome = TODO()

    override fun metrics(state: ChimpState): Map<String, Int> = TODO()

    companion object {
        /** The board stands upright (ADR-T07-1). */
        const val ROWS = 8
        const val COLS = 5

        /** The whole board shows until the first tap that counts, the 1 (ADR-T04-1, ADR-T07-1). */
        val FLASH: FlashConfig = FlashConfig(Exposure.Whole(), endsOnInput = true)

        /** How many numbers level [level], in `1..12`, shows: 4 to 15. */
        fun countFor(level: Int): Int = TODO()

        private const val MAX_LEVEL = 12
    }
}
