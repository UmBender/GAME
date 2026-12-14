package dev.game.core.games.tents

import dev.game.core.grid.Cell
import dev.game.core.grid.Grid
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class TentsCheckerTest {
    private fun treesGrid(
        side: Int,
        vararg trees: Cell,
    ): Grid<Boolean> {
        val treeSet = trees.toSet()
        return Grid.of(side, side) { it in treeSet }
    }

    private fun marksGrid(
        side: Int,
        vararg tents: Cell,
    ): Grid<CellMark> {
        val tentSet = tents.toSet()
        return Grid.of(side, side) { if (it in tentSet) CellMark.TENT else CellMark.EMPTY }
    }

    @Test
    fun `checker accepts any valid tent placement`() {
        val trees = treesGrid(4, Cell(0, 1), Cell(2, 1))
        val rowTargets = listOf<Int?>(1, 0, 1, 0)
        val colTargets = listOf<Int?>(1, 0, 1, 0)

        val firstPlacement = setOf(Cell(0, 0), Cell(2, 2))
        val secondPlacement = setOf(Cell(0, 2), Cell(2, 0))

        TentsRules.solves(trees, firstPlacement, rowTargets, colTargets) shouldBe true
        TentsRules.solves(trees, secondPlacement, rowTargets, colTargets) shouldBe true
        val marks = marksGrid(4, Cell(0, 0), Cell(2, 2))
        TentsRules.rowTentCounts(marks) shouldBe listOf(1, 0, 1, 0)
        TentsRules.colTentCounts(marks) shouldBe listOf(1, 0, 1, 0)
        TentsRules.solves(trees, marks, rowTargets, colTargets) shouldBe true
        TentsRules.solves(
            trees,
            secondPlacement,
            listOf(null, 0, 1, null),
            listOf(1, null, null, 0),
        ) shouldBe true
    }

    @Test
    fun `checker rejects diagonal touch count mismatch and broken matching`() {
        val baseTrees = treesGrid(4, Cell(0, 1), Cell(2, 1))
        val baseRows = listOf<Int?>(1, 0, 1, 0)
        val baseCols = listOf<Int?>(1, 0, 1, 0)

        withClue("tent on tree") {
            TentsRules.solves(baseTrees, setOf(Cell(0, 1), Cell(2, 2)), baseRows, baseCols) shouldBe false
        }

        withClue("orthogonal touch") {
            val orthoTrees = treesGrid(4, Cell(1, 0), Cell(1, 1))
            val orthoMarks = marksGrid(4, Cell(0, 0), Cell(0, 1))
            TentsRules.touchingTents(orthoMarks) shouldBe setOf(Cell(0, 0), Cell(0, 1))
            TentsRules.solves(orthoTrees, orthoMarks, listOf(2, 0, 0, 0), listOf(1, 1, 0, 0)) shouldBe false
        }

        withClue("diagonal touch") {
            val diagTrees = treesGrid(4, Cell(0, 1), Cell(1, 0))
            val diagMarks = marksGrid(4, Cell(0, 0), Cell(1, 1))
            TentsRules.touchingTents(diagMarks) shouldBe setOf(Cell(0, 0), Cell(1, 1))
            TentsRules.solves(diagTrees, diagMarks, listOf(1, 1, 0, 0), listOf(1, 1, 0, 0)) shouldBe false
        }

        withClue("row target mismatch") {
            TentsRules.solves(baseTrees, setOf(Cell(0, 0), Cell(2, 2)), listOf(2, 0, 0, 0), baseCols) shouldBe false
        }

        withClue("col target mismatch") {
            TentsRules.solves(baseTrees, setOf(Cell(0, 0), Cell(2, 2)), baseRows, listOf(2, 0, 0, 0)) shouldBe false
        }

        withClue("tent count mismatch when targets are hidden") {
            val noTargets = listOf<Int?>(null, null, null, null)
            TentsRules.solves(baseTrees, setOf(Cell(0, 0)), noTargets, noTargets) shouldBe false
        }

        withClue("each tent touches a tree but no 1-to-1 matching") {
            val sharedTrees = treesGrid(4, Cell(0, 1), Cell(3, 3))
            val sharedTents = setOf(Cell(0, 0), Cell(0, 2))
            TentsRules.hasPerfectMatching(sharedTents, TentsRules.treesIn(sharedTrees)) shouldBe false
            TentsRules.solves(
                sharedTrees,
                sharedTents,
                listOf(2, 0, 0, 0),
                listOf(1, 0, 1, 0),
            ) shouldBe false
        }

        TentsRules.clueStatus(1, null) shouldBe null
        TentsRules.clueStatus(1, 2) shouldBe ClueStatus.OPEN
        TentsRules.clueStatus(2, 2) shouldBe ClueStatus.SATISFIED
        TentsRules.clueStatus(3, 2) shouldBe ClueStatus.VIOLATED
    }
}
