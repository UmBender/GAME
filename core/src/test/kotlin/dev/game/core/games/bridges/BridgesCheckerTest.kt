package dev.game.core.games.bridges

import dev.game.core.grid.Cell
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class BridgesCheckerTest {
    private val topLeft = Cell(0, 0)
    private val topRight = Cell(0, 2)
    private val bottomLeft = Cell(2, 0)
    private val bottomRight = Cell(2, 2)

    private val top = Link.of(topLeft, topRight)
    private val bottom = Link.of(bottomLeft, bottomRight)
    private val left = Link.of(topLeft, bottomLeft)
    private val right = Link.of(topRight, bottomRight)

    private fun square(
        a: Int,
        b: Int,
        c: Int,
        d: Int,
    ) = mapOf(topLeft to a, topRight to b, bottomLeft to c, bottomRight to d)

    @Test
    fun `checker accepts any valid solution`() {
        val islands = square(3, 3, 3, 3)
        val doubledAcross = mapOf(top to 2, bottom to 2, left to 1, right to 1)
        val doubledDown = mapOf(top to 1, bottom to 1, left to 2, right to 2)
        val cycle = mapOf(top to 1, bottom to 1, left to 1, right to 1)

        BridgesRules.solves(islands, doubledAcross) shouldBe true
        BridgesRules.solves(islands, doubledDown) shouldBe true
        BridgesRules.solves(square(2, 2, 2, 2), cycle) shouldBe true
    }

    @Test
    fun `checker rejects near misses`() {
        val twos = square(2, 2, 2, 2)
        // one bridge short of the cycle: wrong degree
        BridgesRules.solves(twos, mapOf(top to 1, bottom to 1, left to 1)) shouldBe false
        // every degree right, but two separate pairs
        BridgesRules.solves(twos, mapOf(top to 2, bottom to 2)) shouldBe false
        // three bridges on a pair
        BridgesRules.solves(mapOf(topLeft to 3, topRight to 3), mapOf(top to 3)) shouldBe false
        // a bridge over an island
        BridgesRules.solves(
            mapOf(topLeft to 1, Cell(0, 1) to 0, topRight to 1),
            mapOf(top to 1),
        ) shouldBe false
        // two crossing bridges, joined so everything else holds
        val a = Cell(0, 1)
        val b = Cell(2, 1)
        val c = Cell(1, 0)
        val d = Cell(1, 2)
        val e = Cell(0, 0)
        BridgesRules.solves(
            mapOf(a to 2, b to 1, c to 2, d to 1, e to 2),
            mapOf(Link.of(a, b) to 1, Link.of(c, d) to 1, Link.of(e, a) to 1, Link.of(e, c) to 1),
        ) shouldBe false
    }
}
