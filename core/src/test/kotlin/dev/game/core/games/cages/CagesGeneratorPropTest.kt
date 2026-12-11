package dev.game.core.games.cages

import dev.game.core.PropConfig
import dev.game.core.game.Outcome
import dev.game.core.grid.Cell
import dev.game.core.latin.LatinRules
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.ints.shouldBeInRange
import io.kotest.matchers.ints.shouldBeLessThanOrEqual
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.element
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.long
import io.kotest.property.checkAll
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Test
import kotlin.math.abs

class CagesGeneratorPropTest {
    private val game = CagesGame()
    private val levels = Arb.int(1, 5)
    private val sizes = Arb.element(4, 5, 6, 7)

    private fun generate(
        seed: Long,
        level: Int,
        size: Int,
    ) = game.generate(level, seed, mapOf("size" to size))

    private fun connected(cells: Set<Cell>): Boolean {
        val reached = mutableSetOf(cells.first())
        val queue = ArrayDeque(reached)
        while (queue.isNotEmpty()) {
            val cell = queue.removeFirst()
            cells
                .filter { abs(it.row - cell.row) + abs(it.col - cell.col) == 1 && reached.add(it) }
                .forEach { queue.add(it) }
        }
        return reached == cells
    }

    @Test
    fun `cages partition the grid into connected regions for any seed level and size`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), levels, sizes) { seed, level, size ->
                val params = generate(seed, level, size)

                listOf(params.solution.rows, params.solution.cols) shouldBe listOf(size, size)
                params.cages.flatMap { it.cells } shouldContainExactlyInAnyOrder params.solution.cells
                params.cages.forEach { connected(it.cells) shouldBe true }
                params.cages.count { it.cells.size == 1 } shouldBeLessThanOrEqual size * size / 10
            }
        }
    }

    @Test
    fun `operations and cage sizes fit the level for any seed level and size`() {
        val maxSizes = listOf(2, 3, 3, 3, 4)
        val operations =
            listOf(
                setOf(CageOp.ADD),
                setOf(CageOp.ADD, CageOp.SUBTRACT),
                setOf(CageOp.ADD, CageOp.SUBTRACT, CageOp.MULTIPLY),
                CageOp.entries.toSet(),
                CageOp.entries.toSet(),
            )
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), levels, sizes) { seed, level, size ->
                generate(seed, level, size).cages.forEach { cage ->
                    cage.cells.size shouldBeInRange 1..maxSizes[level - 1]
                    (cage.op == null) shouldBe (cage.cells.size == 1)
                    cage.op?.let { (it in operations[level - 1]) shouldBe true }
                    if (cage.op == CageOp.SUBTRACT || cage.op == CageOp.DIVIDE) cage.cells.size shouldBe 2
                }
            }
        }
    }

    @Test
    fun `answer meets every cage target for any seed level and size`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), levels, sizes) { seed, level, size ->
                val params = generate(seed, level, size)
                val start = params.initialState
                val answer = params.solution.map { _, digit -> digit as Int? }

                params.level shouldBe level
                params.seed shouldBe seed
                start.cages shouldBe params.cages
                start.values.cells.count { start.values[it] != null } shouldBe 0
                answer.cells.forEach { params.solution[it] shouldBeInRange 1..size }
                LatinRules.conflicts(answer) shouldBe emptySet()
                params.cages.forEach { cage ->
                    CageChecker.meets(cage, cage.cells.map { params.solution[it] }) shouldBe true
                }
                game.outcome(start) shouldBe Outcome.Playing
                game.outcome(start.copy(values = answer)) shouldBe Outcome.Won
            }
        }
    }

    @Test
    fun `same seed yields same puzzle for any seed level and size`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), levels, sizes) { seed, level, size ->
                generate(seed, level, size) shouldBe generate(seed, level, size)
            }
        }
    }
}
