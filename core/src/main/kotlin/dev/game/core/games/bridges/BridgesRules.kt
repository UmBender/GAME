package dev.game.core.games.bridges

import dev.game.core.grid.Cell

/** The rules of the bridges: which pairs can be joined and when a board is solved. */
object BridgesRules {
    /** Whether [a] and [b] are two of [islands], aligned, with no island between them. */
    fun canConnect(
        islands: Set<Cell>,
        a: Cell,
        b: Cell,
    ): Boolean =
        a != b &&
            a in islands &&
            b in islands &&
            (a.row == b.row || a.col == b.col) &&
            between(Link.of(a, b)).none { it in islands }

    /** The cells strictly between the ends of an aligned [link]. */
    fun between(link: Link): List<Cell> =
        if (link.a.row == link.b.row) {
            (link.a.col + 1 until link.b.col).map { Cell(link.a.row, it) }
        } else {
            (link.a.row + 1 until link.b.row).map { Cell(it, link.a.col) }
        }

    /** Whether one of [x] and [y] cuts through the other. */
    fun crosses(
        x: Link,
        y: Link,
    ): Boolean = between(x).any { it in between(y) } && isHorizontal(x) != isHorizontal(y)

    /** Whether [link] runs along a row. */
    fun isHorizontal(link: Link): Boolean = link.a.row == link.b.row

    /** Whether [link] can be cycled: joinable, and either already drawn or crossing none of [bridges]. */
    fun canBridge(
        islands: Set<Cell>,
        bridges: Map<Link, Int>,
        link: Link,
    ): Boolean =
        canConnect(islands, link.a, link.b) &&
            (link in bridges || bridges.keys.none { crosses(it, link) })

    /** [bridges] with the count of [link] moved on: 0, 1, 2 (only with [doubles]), 0. */
    fun cycle(
        bridges: Map<Link, Int>,
        link: Link,
        doubles: Boolean,
    ): Map<Link, Int> {
        val next = (bridges[link] ?: 0) + 1
        val most = if (doubles) MAX_PER_PAIR else 1
        return if (next > most) bridges - link else bridges + (link to next)
    }

    /** How many bridges leave [island]. */
    fun degree(
        bridges: Map<Link, Int>,
        island: Cell,
    ): Int = bridges.entries.sumOf { (link, count) -> if (link.a == island || link.b == island) count else 0 }

    /** Whether [bridges] meet every number of [islands], at most two a pair, uncrossed and all connected. */
    fun solves(
        islands: Map<Cell, Int>,
        bridges: Map<Link, Int>,
    ): Boolean =
        islands.all { (island, number) -> degree(bridges, island) == number } &&
            bridges.all { (link, count) ->
                count in 1..MAX_PER_PAIR &&
                    canConnect(islands.keys, link.a, link.b) &&
                    bridges.keys.none { crosses(it, link) }
            } &&
            connected(islands.keys, bridges.keys)

    /** Whether [links] lead from any of [islands] to all the others. */
    private fun connected(
        islands: Set<Cell>,
        links: Set<Link>,
    ): Boolean {
        val reached = islands.take(1).toMutableSet()
        do {
            val next =
                links
                    .filter { (it.a in reached) != (it.b in reached) }
                    .flatMap { listOf(it.a, it.b) }
            reached += next
        } while (next.isNotEmpty())
        return reached.size == islands.size
    }

    /** The most bridges a pair of islands can have. */
    const val MAX_PER_PAIR = 2
}
