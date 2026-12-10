package dev.game.core.games.bridges

import dev.game.core.grid.Cell

/** The rules of the bridges: which pairs can be joined and when a board is solved. */
object BridgesRules {
    /** Whether [a] and [b] are two of [islands], aligned, with no island between them. */
    fun canConnect(
        islands: Set<Cell>,
        a: Cell,
        b: Cell,
    ): Boolean = TODO()

    /** Whether one of [x] and [y] cuts through the other. */
    fun crosses(
        x: Link,
        y: Link,
    ): Boolean = TODO()

    /** Whether [link] can be cycled: joinable, and either already drawn or crossing none of [bridges]. */
    fun canBridge(
        islands: Set<Cell>,
        bridges: Map<Link, Int>,
        link: Link,
    ): Boolean = TODO()

    /** [bridges] with the count of [link] moved on: 0, 1, 2 (only with [doubles]), 0. */
    fun cycle(
        bridges: Map<Link, Int>,
        link: Link,
        doubles: Boolean,
    ): Map<Link, Int> = TODO()

    /** How many bridges leave [island]. */
    fun degree(
        bridges: Map<Link, Int>,
        island: Cell,
    ): Int = TODO()

    /** Whether [bridges] meet every number of [islands], at most two a pair, uncrossed and all connected. */
    fun solves(
        islands: Map<Cell, Int>,
        bridges: Map<Link, Int>,
    ): Boolean = TODO()
}
