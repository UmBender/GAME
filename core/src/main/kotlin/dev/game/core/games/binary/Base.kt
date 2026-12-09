package dev.game.core.games.binary

/** A number base of the binary blitz. */
enum class Base(
    val radix: Int,
) {
    BINARY(2),
    DECIMAL(10),
    HEX(16),
    ;

    /** [value] in this base, in capitals, with zeros on the left up to [digits]: `HEX.format(10, 4)` is "000A". */
    fun format(
        value: Int,
        digits: Int = 1,
    ): String {
        require(value >= 0) { "negative numbers are out of the game: $value" }
        return value.toString(radix).uppercase().padStart(digits, '0')
    }
}
