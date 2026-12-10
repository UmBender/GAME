package dev.game.core.games.bridges

import dev.game.core.grid.Cell
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class BridgesRulesTest {
    private val islands = setOf(Cell(0, 0), Cell(0, 2), Cell(0, 4), Cell(4, 0), Cell(2, 1), Cell(2, 4), Cell(4, 1))

    @Test
    fun `aligned pair without island between can be bridged`() {
        val table =
            listOf(
                Triple(Cell(0, 0), Cell(0, 2), true),
                Triple(Cell(0, 2), Cell(0, 0), true),
                Triple(Cell(0, 0), Cell(4, 0), true),
                Triple(Cell(2, 1), Cell(2, 4), true),
                // an island between them
                Triple(Cell(0, 0), Cell(0, 4), false),
                // not aligned
                Triple(Cell(0, 0), Cell(2, 1), false),
                // the same island
                Triple(Cell(0, 0), Cell(0, 0), false),
                // not an island
                Triple(Cell(0, 0), Cell(2, 0), false),
            )

        table.forEach { (a, b, expected) ->
            Triple(a, b, BridgesRules.canConnect(islands, a, b)) shouldBe Triple(a, b, expected)
        }
    }

    @Test
    fun `crossing bridge is refused`() {
        val across = Link.of(Cell(2, 1), Cell(2, 4))
        val down = Link.of(Cell(0, 2), Cell(4, 2))
        val cross = setOf(Cell(0, 2), Cell(4, 2), Cell(2, 1), Cell(2, 4))

        BridgesRules.crosses(across, down) shouldBe true
        BridgesRules.crosses(down, across) shouldBe true
        BridgesRules.canBridge(cross, mapOf(across to 1), down) shouldBe false
        BridgesRules.canBridge(cross, mapOf(down to 2), across) shouldBe false
        BridgesRules.canBridge(cross, emptyMap(), down) shouldBe true
        // a pair that already has a bridge can always be cycled
        BridgesRules.canBridge(cross, mapOf(down to 1), down) shouldBe true
    }

    @Test
    fun `bridges that only share an island or run side by side do not cross`() {
        val top = Link.of(Cell(0, 0), Cell(0, 2))
        val left = Link.of(Cell(0, 0), Cell(4, 0))
        val bottom = Link.of(Cell(4, 0), Cell(4, 2))
        val endsAbove = Link.of(Cell(1, 1), Cell(3, 1))

        BridgesRules.crosses(top, left) shouldBe false
        BridgesRules.crosses(top, bottom) shouldBe false
        BridgesRules.crosses(top, endsAbove) shouldBe false
    }

    @Test
    fun `tapping a pair cycles the bridge count`() {
        val link = Link.of(Cell(0, 2), Cell(0, 0))

        link shouldBe Link(Cell(0, 0), Cell(0, 2))
        val one = BridgesRules.cycle(emptyMap(), link, doubles = true)
        val two = BridgesRules.cycle(one, link, doubles = true)
        one shouldBe mapOf(link to 1)
        two shouldBe mapOf(link to 2)
        BridgesRules.cycle(two, link, doubles = true) shouldBe emptyMap()
        BridgesRules.cycle(one, link, doubles = false) shouldBe emptyMap()
    }

    @Test
    fun `degree adds the bridges at an island`() {
        val bridges =
            mapOf(
                Link.of(Cell(0, 0), Cell(0, 2)) to 2,
                Link.of(Cell(0, 0), Cell(4, 0)) to 1,
            )

        BridgesRules.degree(bridges, Cell(0, 0)) shouldBe 3
        BridgesRules.degree(bridges, Cell(0, 2)) shouldBe 2
        BridgesRules.degree(bridges, Cell(0, 4)) shouldBe 0
    }
}
