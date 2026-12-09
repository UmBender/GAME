package dev.game.core.progress

/**
 * Where a player stands in one game: the current [level], the highest
 * level reached ([best]) and how many matches in a row were lost.
 */
data class GameProgress(
    val level: Int = 1,
    val best: Int = level,
    val lossStreak: Int = 0,
) {
    init {
        require(level >= 1) { "level must be at least 1: $level" }
        require(best >= level) { "best ($best) must not be below the level ($level)" }
        require(lossStreak >= 0) { "loss streak must not be negative: $lossStreak" }
    }
}
