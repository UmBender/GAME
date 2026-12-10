package dev.game.core.games.nback

import dev.game.core.game.MatchRecord
import dev.game.core.game.MatchResult
import dev.game.core.progress.GameProgress
import dev.game.core.progress.LevelRule

/**
 * The ladder of Dual N-Back (ADR-T03-2): a mean accuracy of the two channels
 * of 80 % or more goes up one N, below 50 % goes down one, anything between
 * stays; an abandoned match changes nothing.
 */
object NBackLadder : LevelRule {
    /** Mean accuracy that goes up one N and wins the match. */
    const val UP_FROM = 80

    /** Mean accuracy below which N goes down. */
    const val DOWN_BELOW = 50

    override fun next(
        progress: GameProgress,
        record: MatchRecord,
        maxLevel: Int,
    ): GameProgress {
        if (record.result == MatchResult.Abandoned) return progress
        val position = record.metrics.getValue(NBackGame.POSITION_METRIC)
        val digit = record.metrics.getValue(NBackGame.DIGIT_METRIC)
        // Twice the mean, so no half is lost to integer division.
        val sum = position + digit
        val step =
            when {
                sum >= 2 * UP_FROM -> 1
                sum < 2 * DOWN_BELOW -> -1
                else -> 0
            }
        val level = (progress.level + step).coerceIn(1, maxLevel)
        return GameProgress(level = level, best = maxOf(progress.best, level))
    }
}
