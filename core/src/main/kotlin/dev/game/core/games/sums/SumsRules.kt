package dev.game.core.games.sums

import dev.game.core.grid.Grid

/** The rules of row and column sums: only the cells that are on count. */
object SumsRules {
    /** The sum of the cells [on] in each row of [numbers], top to bottom. */
    fun rowSums(
        numbers: Grid<Int>,
        on: Grid<Boolean>,
    ): List<Int> = numbers.toRows().zip(on.toRows(), ::lineSum)

    /** The sum of the cells [on] in each column of [numbers], left to right. */
    fun colSums(
        numbers: Grid<Int>,
        on: Grid<Boolean>,
    ): List<Int> {
        val values = numbers.toRows()
        val mask = on.toRows()
        return List(numbers.cols) { col -> lineSum(values.map { it[col] }, mask.map { it[col] }) }
    }

    /** Whether the cells [on] reach every row and column target, whichever mask made them. */
    fun solves(
        numbers: Grid<Int>,
        on: Grid<Boolean>,
        rowTargets: List<Int>,
        colTargets: List<Int>,
    ): Boolean = rowSums(numbers, on) == rowTargets && colSums(numbers, on) == colTargets

    private fun lineSum(
        numbers: List<Int>,
        on: List<Boolean>,
    ): Int = numbers.indices.sumOf { if (on[it]) numbers[it] else 0 }
}
