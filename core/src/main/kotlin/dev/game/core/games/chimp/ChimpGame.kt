package dev.game.core.games.chimp

import dev.game.core.Rng
import dev.game.core.flash.Exposure
import dev.game.core.flash.FlashConfig
import dev.game.core.game.Category
import dev.game.core.game.Game
import dev.game.core.game.GameInfo
import dev.game.core.game.Outcome
import dev.game.core.grid.Cell

/**
 * The chimp test: numbers 1 to N show on the board until the player taps
 * the 1; then the rest are covered and must be tapped in order (T07).
 */
class ChimpGame : Game<ChimpParams, ChimpState, ChimpTap> {
    override val info: GameInfo = GameInfo("chimp-test", "Teste do chimpanzé", Category.MEMORY, maxLevel = MAX_LEVEL)

    override fun generate(
        level: Int,
        seed: Long,
    ): ChimpParams = ChimpParams(level, seed, distinctCells(Rng(seed), countFor(level)))

    /** The tap rules of the T07 note, in order (ADR-T07-1). */
    override fun apply(
        state: ChimpState,
        action: ChimpTap,
    ): ChimpState {
        require(outcome(state) == Outcome.Playing) { "the match is over" }
        require(action.atMillis >= 0) { "a tap cannot come before the board: ${action.atMillis} ms" }
        val number = state.board[action.cell]
        val next = state.reached + 1
        return when {
            number == next && state.reached == 0 -> state.copy(reached = next, memorizeMillis = action.atMillis)
            number == next -> state.copy(reached = next)
            state.reached == 0 -> state
            number != null && number < next -> state
            else -> state.copy(missed = action.cell)
        }
    }

    override fun outcome(state: ChimpState): Outcome =
        when {
            state.missed != null -> Outcome.Lost
            state.reached == state.count -> Outcome.Won
            else -> Outcome.Playing
        }

    override fun metrics(state: ChimpState): Map<String, Int> =
        mapOf(
            "Números" to state.count,
            "Alcançado" to state.reached,
            "Memorização (ms)" to state.memorizeMillis.toInt(),
        )

    companion object {
        /** The board stands upright (ADR-T07-1). */
        const val ROWS = 8
        const val COLS = 5

        /** The whole board shows until the first tap that counts, the 1 (ADR-T04-1, ADR-T07-1). */
        val FLASH: FlashConfig = FlashConfig(Exposure.Whole(), endsOnInput = true)

        /** How many numbers level [level], in `1..12`, shows: 4 to 15. */
        fun countFor(level: Int): Int {
            require(level in 1..MAX_LEVEL) { "level must be in 1..$MAX_LEVEL: $level" }
            return level + COUNT_OVER_LEVEL
        }

        /** [count] distinct cells of the board: the first [count] of a partial Fisher–Yates shuffle. */
        private fun distinctCells(
            rng: Rng,
            count: Int,
        ): List<Cell> {
            val cells = MutableList(ROWS * COLS) { Cell(it / COLS, it % COLS) }
            for (index in 0 until count) {
                val other = rng.nextInt(index, cells.size - 1)
                cells[index] = cells[other].also { cells[other] = cells[index] }
            }
            return cells.take(count)
        }

        private const val MAX_LEVEL = 12
        private const val COUNT_OVER_LEVEL = 3
    }
}
