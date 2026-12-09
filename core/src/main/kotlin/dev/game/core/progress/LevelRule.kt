package dev.game.core.progress

import dev.game.core.game.MatchRecord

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
    override fun next(
        progress: GameProgress,
        record: MatchRecord,
        maxLevel: Int,
    ): GameProgress = TODO()
}
