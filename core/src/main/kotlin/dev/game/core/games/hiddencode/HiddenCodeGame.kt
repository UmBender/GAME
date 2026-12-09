package dev.game.core.games.hiddencode

import dev.game.core.game.Category
import dev.game.core.game.Game
import dev.game.core.game.GameInfo
import dev.game.core.game.Outcome

/**
 * Find a secret code from the exact and misplaced counts of each guess;
 * only the last guess is kept, so the rest must be remembered (T10).
 */
class HiddenCodeGame : Game<HiddenCodeParams, HiddenCodeState, HiddenCodeGuess> {
    override val info: GameInfo = GameInfo("hidden-code", "Senha oculta", Category.MEMORY, maxLevel = 8)

    override fun generate(
        level: Int,
        seed: Long,
    ): HiddenCodeParams = TODO()

    override fun apply(
        state: HiddenCodeState,
        action: HiddenCodeGuess,
    ): HiddenCodeState = TODO()

    override fun outcome(state: HiddenCodeState): Outcome = TODO()

    override fun metrics(state: HiddenCodeState): Map<String, Int> = TODO()

    companion object {
        /** Guesses a match allows at every level. */
        const val MAX_GUESSES = 10

        /** The rules of [level], in `1..8`. */
        fun rulesFor(level: Int): CodeRules = TODO()
    }
}
