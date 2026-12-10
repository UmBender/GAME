package dev.game.core.progress

import dev.game.core.game.Game
import dev.game.core.game.MatchRecord

/** Every game's progress and the history of matches, oldest first. */
data class ProgressBook(
    val progress: Map<String, GameProgress> = emptyMap(),
    val history: List<MatchRecord> = emptyList(),
    val chosen: Map<String, Map<String, Int>> = emptyMap(),
) {
    /** The last options the player chose for [gameId]. */
    fun chosenOf(gameId: String): Map<String, Int> = chosen[gameId].orEmpty()

    /** The book with [options] as the choice for [gameId]. */
    fun choose(
        gameId: String,
        options: Map<String, Int>,
    ): ProgressBook = copy(chosen = chosen + (gameId to options))

    /** The matches of [gameId] played with exactly [options], oldest first. */
    fun historyOf(
        gameId: String,
        options: Map<String, Int>,
    ): List<MatchRecord> = history.filter { it.gameId == gameId && it.options == options }

    /** The progress of [gameId]; a game never played starts at level 1. */
    fun progressOf(gameId: String): GameProgress = progress[gameId] ?: GameProgress()

    /** The book after [record] of [game], by the game's own level rule. */
    fun record(
        record: MatchRecord,
        game: Game<*, *, *>,
    ): ProgressBook {
        val gameId = game.info.id
        require(record.gameId == gameId) { "record of ${record.gameId} given with game $gameId" }
        val next = game.levelRule.next(progressOf(gameId), record, game.info.maxLevel)
        return ProgressBook(progress = progress + (gameId to next), history = history + record)
    }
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
    private var book: ProgressBook = initial

    override fun load(): ProgressBook = book

    override fun save(book: ProgressBook) {
        this.book = book
    }
}
