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
    ): Boolean {
        val digits = text.lowercase()
        val allowed = DIGITS.take(base.radix)
        if (digits.isEmpty() || !digits.all { it in allowed }) return false
        return digits.trimStart('0').ifEmpty { "0" } == answer.toString(base.radix)
    }

    private const val DIGITS = "0123456789abcdef"
}
