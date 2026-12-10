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
    init {
        require(id.isNotBlank()) { "option id must not be blank" }
        require(label.isNotBlank()) { "option label must not be blank: $id" }
        require(values.isNotEmpty()) { "option values must not be empty: $id" }
        require(values.toSet().size == values.size) { "option values must not repeat: $id has $values" }
        require(valueTexts.keys.all { it in values }) { "value texts must be of allowed values: $id" }
    }

    /** The text shown for [value]: its own text, or the number. */
    fun textOf(value: Int): String = valueTexts[value] ?: value.toString()
}

/** One value for each option of [info] at [level], taking allowed [chosen] values of exposed options. */
fun resolveOptions(
    info: GameInfo,
    level: Int,
    chosen: Map<String, Int>,
): Map<String, Int> =
    info.options.associate { option ->
        val choice = chosen[option.id]
        option.id to
            if (option.exposed && choice != null && choice in option.values) choice else option.fromLevel(level)
    }
