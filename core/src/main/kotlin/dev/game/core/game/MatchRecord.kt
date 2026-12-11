package dev.game.core.game

/** How a finished match ended. */
enum class MatchResult { Won, Lost, Abandoned }

/** Everything needed to show and replay a finished match. */
data class MatchRecord(
    val gameId: String,
    val level: Int,
    val seed: Long,
    val durationMillis: Long,
    val result: MatchResult,
    val metrics: Map<String, Int>,
    val options: Map<String, Int> = emptyMap(),
) {
    init {
        require(level >= 1) { "level must be at least 1: $level" }
        require(durationMillis >= 0) { "duration must not be negative: $durationMillis ms" }
    }
}
