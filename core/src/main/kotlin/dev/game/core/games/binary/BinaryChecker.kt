package dev.game.core.games.binary

/** Whether a typed text is the answer. */
object BinaryChecker {
    /**
     * True when [text] writes [answer] in [base]: leading zeros and the case
     * of hexadecimal letters do not matter; signs, prefixes, spaces and
     * other bases do.
     */
    fun accepts(
        answer: Int,
        base: Base,
        text: String,
    ): Boolean = TODO()
}
