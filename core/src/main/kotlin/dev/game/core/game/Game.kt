package dev.game.core.game

import dev.game.core.progress.LevelLadder
import dev.game.core.progress.LevelRule

/** The two groups of games shown on the home screen, in display order. */
enum class Category { MEMORY, LOGIC }

/** Whether a match is still going, and how it ended. */
enum class Outcome { Playing, Won, Lost }

/**
 * What the registry knows about a game: a stable [id], the Portuguese
 * [name], its [category] and the highest level it offers.
 */
data class GameInfo(
    val id: String,
    val name: String,
    val category: Category,
    val maxLevel: Int,
    val options: List<GameOption> = emptyList(),
) {
    init {
        require(id.isNotBlank()) { "game id must not be blank" }
        require(name.isNotBlank()) { "game name must not be blank: $id" }
        require(maxLevel >= 1) { "max level must be at least 1: $id has $maxLevel" }
        require(options.map { it.id }.toSet().size == options.size) { "option ids must not repeat: $id" }
        for (option in options) {
            for (level in 1..maxLevel) {
                require(
                    option.fromLevel(level) in option.values,
                ) { "option ${option.id} of $id has no allowed value at level $level" }
            }
        }
    }
}

/** What [Game.generate] returns: the level and seed that made it, and the initial state. */
interface GameParams<S> {
    val level: Int
    val seed: Long
    val initialState: S
}

/**
 * The contract every game implements (ADR-T02-1). [P] are the generated
 * parameters, [S] the state of a match and [A] a player action.
 */
interface Game<P : GameParams<S>, S, A> {
    val info: GameInfo

    /** Builds a match for [level] (in `1..maxLevel`) from [seed]; the same inputs give the same params. */
    fun generate(
        level: Int,
        seed: Long,
    ): P

    /** Builds a match for [level] and resolved [options] (ADR-T22-1); hidden options reproduce [generate]. */
    fun generate(
        level: Int,
        seed: Long,
        options: Map<String, Int>,
    ): P = generate(level, seed)

    /** The state after [action]; pure, so the same state and action give the same result. */
    fun apply(
        state: S,
        action: A,
    ): S

    fun outcome(state: S): Outcome

    /** Game-specific numbers for the match record, labelled in Portuguese. */
    fun metrics(state: S): Map<String, Int>

    /** How the level changes after a match; the common ladder unless a game overrides it (ADR-T03-2). */
    val levelRule: LevelRule get() = LevelLadder
}
