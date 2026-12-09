package dev.game.core.games.hiddencode

import dev.game.core.Rng
import dev.game.core.game.Category
import dev.game.core.game.Game
import dev.game.core.game.GameInfo
import dev.game.core.game.Outcome

/**
 * Find a secret code from the exact and misplaced counts of each guess;
 * only the last guess is kept, so the rest must be remembered (T10).
 */
class HiddenCodeGame : Game<HiddenCodeParams, HiddenCodeState, HiddenCodeGuess> {
    override val info: GameInfo = GameInfo("hidden-code", "Senha oculta", Category.MEMORY, maxLevel = LEVELS.size)

    override fun generate(
        level: Int,
        seed: Long,
    ): HiddenCodeParams {
        val rules = rulesFor(level)
        val rng = Rng(seed)
        val secret =
            if (rules.repeats) {
                List(rules.length) { rng.nextInt(0, rules.alphabet - 1) }
            } else {
                val unused = MutableList(rules.alphabet) { it }
                List(rules.length) { unused.removeAt(rng.nextInt(0, unused.size - 1)) }
            }
        return HiddenCodeParams(level, seed, rules, secret)
    }

    override fun apply(
        state: HiddenCodeState,
        action: HiddenCodeGuess,
    ): HiddenCodeState {
        require(outcome(state) == Outcome.Playing) { "the match is over" }
        val symbols = action.symbols
        require(symbols.size == state.rules.length) { "a guess has ${state.rules.length} symbols: $symbols" }
        require(symbols.all { it in 0 until state.rules.alphabet }) {
            "symbols are in 0 until ${state.rules.alphabet}: $symbols"
        }
        return state.copy(
            guessesUsed = state.guessesUsed + 1,
            last = LastGuess(symbols, feedback(state.secret, symbols)),
        )
    }

    override fun outcome(state: HiddenCodeState): Outcome =
        when {
            state.last?.feedback?.exact == state.rules.length -> Outcome.Won
            state.guessesLeft <= 0 -> Outcome.Lost
            else -> Outcome.Playing
        }

    override fun metrics(state: HiddenCodeState): Map<String, Int> =
        mapOf(
            "Palpites" to state.guessesUsed,
            "Casas" to state.rules.length,
            "Símbolos" to state.rules.alphabet,
        )

    companion object {
        /** Guesses a match allows at every level. */
        const val MAX_GUESSES = 10

        /** Level `n` is `LEVELS[n - 1]` (table in the T10 note). */
        private val LEVELS =
            listOf(
                CodeRules(length = 3, alphabet = 6, repeats = false),
                CodeRules(length = 4, alphabet = 6, repeats = false),
                CodeRules(length = 4, alphabet = 6, repeats = true),
                CodeRules(length = 4, alphabet = 8, repeats = true),
                CodeRules(length = 5, alphabet = 8, repeats = false),
                CodeRules(length = 5, alphabet = 8, repeats = true),
                CodeRules(length = 5, alphabet = 10, repeats = true),
                CodeRules(length = 6, alphabet = 10, repeats = true),
            )

        /** The rules of [level], in `1..8`. */
        fun rulesFor(level: Int): CodeRules {
            require(level in 1..LEVELS.size) { "level must be in 1..${LEVELS.size}: $level" }
            return LEVELS[level - 1]
        }
    }
}
