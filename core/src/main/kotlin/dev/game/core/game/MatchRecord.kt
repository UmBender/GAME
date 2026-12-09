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
)
