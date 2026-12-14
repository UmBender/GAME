package dev.game.core.games.sequence

import dev.game.core.grid.Cell
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class SequenceTransformTest {
    @Test
    fun `each transform maps cells and order as expected`() {
        val sequence3 = listOf(Cell(0, 0), Cell(0, 1), Cell(1, 2))
        val expected3 =
            mapOf(
                SequenceTransform.NONE to listOf(Cell(0, 0), Cell(0, 1), Cell(1, 2)),
                SequenceTransform.REVERSE to listOf(Cell(1, 2), Cell(0, 1), Cell(0, 0)),
                SequenceTransform.MIRROR_HORIZONTAL to listOf(Cell(0, 2), Cell(0, 1), Cell(1, 0)),
                SequenceTransform.ROTATE_90_CW to listOf(Cell(0, 2), Cell(1, 2), Cell(2, 1)),
                SequenceTransform.MIRROR_AND_REVERSE to listOf(Cell(1, 0), Cell(0, 1), Cell(0, 2)),
            )

        expected3.forEach { (transform, expected) ->
            transform.apply(sequence3, side = 3) shouldBe expected
        }

        val sequence4 = listOf(Cell(0, 1), Cell(2, 0), Cell(3, 3))
        val expected4 =
            mapOf(
                SequenceTransform.NONE to listOf(Cell(0, 1), Cell(2, 0), Cell(3, 3)),
                SequenceTransform.REVERSE to listOf(Cell(3, 3), Cell(2, 0), Cell(0, 1)),
                SequenceTransform.MIRROR_HORIZONTAL to listOf(Cell(0, 2), Cell(2, 3), Cell(3, 0)),
                SequenceTransform.ROTATE_90_CW to listOf(Cell(1, 3), Cell(0, 1), Cell(3, 0)),
                SequenceTransform.MIRROR_AND_REVERSE to listOf(Cell(3, 0), Cell(2, 3), Cell(0, 2)),
            )

        expected4.forEach { (transform, expected) ->
            transform.apply(sequence4, side = 4) shouldBe expected
        }
    }
}
