package dev.game.core.progress

/**
 * Where a player stands in one game: the current [level], the highest
 * level reached ([best]) and how many matches in a row were lost.
 */
data class GameProgress(
    val level: Int = 1,
    val best: Int = level,
    val lossStreak: Int = 0,
)

/** The level before and after a match, shown on the result screen. */
data class LevelChange(
    val from: Int,
    val to: Int,
)
