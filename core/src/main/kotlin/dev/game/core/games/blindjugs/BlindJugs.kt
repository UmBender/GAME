package dev.game.core.games.blindjugs

import dev.game.core.game.GameParams

/** A single volume-changing operation in a blind jugs solution. */
sealed interface BlindJugsStep {
    /** Fills jug [index] up to its capacity. */
    data class Fill(
        val index: Int,
    ) : BlindJugsStep

    /** Empties jug [index] to zero. */
    data class Empty(
        val index: Int,
    ) : BlindJugsStep

    /** Pours from jug [from] into jug [to] until [from] is empty or [to] is full. */
    data class Pour(
        val from: Int,
        val to: Int,
    ) : BlindJugsStep
}

/** Player actions in a blind jugs match. */
sealed interface BlindJugsAction {
    /** Fills jug [index] up to its capacity. */
    data class Fill(
        val index: Int,
    ) : BlindJugsAction

    /** Empties jug [index] to zero. */
    data class Empty(
        val index: Int,
    ) : BlindJugsAction

    /** Pours from jug [from] into jug [to] (`from == to` is a no-op). */
    data class Pour(
        val from: Int,
        val to: Int,
    ) : BlindJugsAction

    /** Declares that jug [index] currently holds [BlindJugsState.target]. */
    data class Declare(
        val index: Int,
    ) : BlindJugsAction

    /** Gives up the match (ADR-T11-1). */
    data object GiveUp : BlindJugsAction
}

/**
 * Generated parameters for a blind jugs match at [level] from [seed]:
 * jugs with [capacities] in liters, [target] volume reachable in [minMoves]
 * operations, and maximum [moveLimit] operations allowed before losing.
 */
data class BlindJugsParams(
    override val level: Int,
    override val seed: Long,
    val capacities: List<Int>,
    val target: Int,
    val minMoves: Int,
    val moveLimit: Int,
) : GameParams<BlindJugsState> {
    override val initialState: BlindJugsState
        get() =
            BlindJugsState(
                level = level,
                capacities = capacities,
                volumes = List(capacities.size) { 0 },
                target = target,
                minMoves = minMoves,
                moveLimit = moveLimit,
            )
}

/**
 * Live state of a blind jugs match: jugs have [capacities] and hidden current
 * [volumes], targeting [target] (minimum [minMoves], limit [moveLimit]).
 * [volumesRevealed] turns `true` on loss (`Declare` mismatch, move limit
 * exceeded, or [gaveUp]).
 */
data class BlindJugsState(
    val level: Int,
    val capacities: List<Int>,
    val volumes: List<Int>,
    val target: Int,
    val minMoves: Int,
    val moveLimit: Int,
    val moves: Int = 0,
    val declaredJug: Int? = null,
    val gaveUp: Boolean = false,
    val volumesRevealed: Boolean = false,
)
