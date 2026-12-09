package dev.game.core.progress

import dev.game.core.game.MatchRecord
import dev.game.core.game.MatchResult

/** How a game's progress changes after a match (ADR-T03-2). */
fun interface LevelRule {
    /** The progress after [record]; the level stays in `1..maxLevel`. */
    fun next(
        progress: GameProgress,
        record: MatchRecord,
        maxLevel: Int,
    ): GameProgress
}

/**
 * The default rule: a win goes up one level, the second loss in a row goes
 * down one, and an abandoned match changes nothing.
 */
object LevelLadder : LevelRule {
    /** Losses in a row that take a level away. */
    const val LOSSES_TO_DROP = 2

    override fun next(
        progress: GameProgress,
        record: MatchRecord,
        maxLevel: Int,
    ): GameProgress =
        when (record.result) {
            MatchResult.Abandoned -> {
                progress
            }

            MatchResult.Won -> {
                progress.moveTo(progress.level + 1, maxLevel, lossStreak = 0)
            }

            MatchResult.Lost -> {
                val streak = progress.lossStreak + 1
                if (streak >= LOSSES_TO_DROP) {
                    progress.moveTo(progress.level - 1, maxLevel, lossStreak = 0)
                } else {
                    progress.moveTo(progress.level, maxLevel, lossStreak = streak)
                }
            }
        }

    private fun GameProgress.moveTo(
        level: Int,
        maxLevel: Int,
        lossStreak: Int,
    ): GameProgress {
        val clamped = level.coerceIn(1, maxLevel)
        return GameProgress(level = clamped, best = maxOf(best, clamped), lossStreak = lossStreak)
    }
}
