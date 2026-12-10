package dev.game.core.game

/**
 * A match option (ADR-T22-1): a size or duration beside the level. Its
 * value is one of [values]; a hidden option always takes [fromLevel], an
 * [exposed] one takes the player's choice when allowed.
 */
class GameOption(
    val id: String,
    val label: String,
    val values: List<Int>,
    val valueTexts: Map<Int, String> = emptyMap(),
    val exposed: Boolean = false,
    val fromLevel: (Int) -> Int,
) {
    /** The text shown for [value]: its own text, or the number. */
    fun textOf(value: Int): String = TODO()
}

/** One value for each option of [info] at [level], taking allowed [chosen] values of exposed options. */
fun resolveOptions(
    info: GameInfo,
    level: Int,
    chosen: Map<String, Int>,
): Map<String, Int> = TODO()
