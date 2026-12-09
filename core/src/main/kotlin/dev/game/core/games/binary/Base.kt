package dev.game.core.games.binary

/** A number base of the binary blitz. */
enum class Base(
    val radix: Int,
) {
    BINARY(BINARY_RADIX),
    DECIMAL(DECIMAL_RADIX),
    HEX(HEX_RADIX),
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

private const val BINARY_RADIX = 2
private const val DECIMAL_RADIX = 10
private const val HEX_RADIX = 16
