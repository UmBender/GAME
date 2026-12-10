package dev.game.core.games.nback

import dev.game.core.game.MatchRecord
import dev.game.core.progress.GameProgress
import dev.game.core.progress.LevelRule

/**
 * The ladder of Dual N-Back (ADR-T03-2): a mean accuracy of the two channels
 * of 80 % or more goes up one N, below 50 % goes down one, anything between
 * stays; an abandoned match changes nothing.
 */
object NBackLadder : LevelRule {
    override fun next(
        progress: GameProgress,
        record: MatchRecord,
        maxLevel: Int,
    ): GameProgress = TODO()
}
