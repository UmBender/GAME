package dev.game.core.games.nim

import dev.game.core.game.Category
import dev.game.core.game.Game
import dev.game.core.game.GameInfo
import dev.game.core.game.Outcome

/**
 * Nim against the app: take sticks from one pile per move, and whoever
 * takes the last one wins. The match starts with a nonzero xor, so the
 * player can always win by leaving the xor zero (T14).
 */
class NimGame : Game<NimParams, NimState, NimAction> {
    override val info: GameInfo = GameInfo("nim", "Nim contra o app", Category.LOGIC, maxLevel = LEVELS.size)

    override fun generate(
        level: Int,
        seed: Long,
    ): NimParams = TODO()

    override fun apply(
        state: NimState,
        action: NimAction,
    ): NimState = TODO()

    override fun outcome(state: NimState): Outcome = TODO()

    override fun metrics(state: NimState): Map<String, Int> = TODO()

    companion object {
        /** Level `n` is `LEVELS[n - 1]` (table in the T14 note). */
        private val LEVELS =
            listOf(
                NimLevel(piles = 3, maxSize = 7),
                NimLevel(piles = 4, maxSize = 7),
                NimLevel(piles = 4, maxSize = 15),
                NimLevel(piles = 5, maxSize = 15),
                NimLevel(piles = 5, maxSize = 31),
                NimLevel(piles = 6, maxSize = 31),
            )

        /** The piles of [level], in `1..6`. */
        fun levelFor(level: Int): NimLevel = TODO()
    }
}
