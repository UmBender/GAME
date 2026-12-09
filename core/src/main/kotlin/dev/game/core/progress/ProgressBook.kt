package dev.game.core.progress

import dev.game.core.game.Game
import dev.game.core.game.MatchRecord

/** Every game's progress and the history of matches, oldest first. */
data class ProgressBook(
    val progress: Map<String, GameProgress> = emptyMap(),
    val history: List<MatchRecord> = emptyList(),
) {
    /** The progress of [gameId]; a game never played starts at level 1. */
    fun progressOf(gameId: String): GameProgress = TODO()

    /** The book after [record] of [game], by the game's own level rule. */
    fun record(
        record: MatchRecord,
        game: Game<*, *, *>,
    ): ProgressBook = TODO()
}

/** Where the [ProgressBook] is kept between app runs. */
interface ProgressStorage {
    fun load(): ProgressBook

    fun save(book: ProgressBook)
}

/** Storage for tests: keeps the book in memory, like `FakeClock`. */
class InMemoryProgressStorage(
    initial: ProgressBook = ProgressBook(),
) : ProgressStorage {
    override fun load(): ProgressBook = TODO()

    override fun save(book: ProgressBook): Unit = TODO()
}
