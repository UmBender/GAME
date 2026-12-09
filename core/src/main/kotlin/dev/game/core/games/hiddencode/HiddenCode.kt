package dev.game.core.games.hiddencode

import dev.game.core.game.GameParams

/** What a level asks: a secret of [length] symbols out of [alphabet], with or without [repeats]. */
data class CodeRules(
    val length: Int,
    val alphabet: Int,
    val repeats: Boolean,
)

/** A guess of the player: one symbol in `0 until alphabet` per position of the secret. */
data class HiddenCodeGuess(
    val symbols: List<Int>,
)

/** The latest guess and its feedback: the only one the match keeps. */
data class LastGuess(
    val symbols: List<Int>,
    val feedback: Feedback,
)

/**
 * A match of the hidden code: the [secret], the [rules] of its level, how
 * many guesses were used and the [last] one. Earlier guesses are not kept.
 */
data class HiddenCodeState(
    val secret: List<Int>,
    val rules: CodeRules,
    val guessesUsed: Int = 0,
    val last: LastGuess? = null,
) {
    val guessesLeft: Int get() = HiddenCodeGame.MAX_GUESSES - guessesUsed
}

data class HiddenCodeParams(
    override val level: Int,
    override val seed: Long,
    val rules: CodeRules,
    val secret: List<Int>,
) : GameParams<HiddenCodeState> {
    override val initialState: HiddenCodeState get() = HiddenCodeState(secret, rules)
}
