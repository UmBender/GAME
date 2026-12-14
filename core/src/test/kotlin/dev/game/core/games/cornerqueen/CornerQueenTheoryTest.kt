package dev.game.core.games.cornerqueen

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class CornerQueenTheoryTest {
    @Test
    fun `first cold positions are the known pairs`() {
        val known =
            listOf(
                QueenPos(0, 0),
                QueenPos(1, 2),
                QueenPos(2, 1),
                QueenPos(3, 5),
                QueenPos(5, 3),
                QueenPos(4, 7),
                QueenPos(7, 4),
                QueenPos(6, 10),
                QueenPos(10, 6),
                QueenPos(8, 13),
                QueenPos(13, 8),
            )

        CornerQueenTheory.coldPairs(13) shouldContainExactlyInAnyOrder known
        known.forEach { CornerQueenTheory.isCold(it) shouldBe true }
        listOf(
            QueenPos(0, 1),
            QueenPos(1, 0),
            QueenPos(1, 1),
            QueenPos(2, 2),
            QueenPos(3, 4),
            QueenPos(6, 9),
        ).forEach { CornerQueenTheory.isCold(it) shouldBe false }
    }

    @Test
    fun `cold positions on a board fit within side`() {
        CornerQueenTheory.coldPositions(side = 8) shouldContainExactlyInAnyOrder
            setOf(
                QueenPos(0, 0),
                QueenPos(1, 2),
                QueenPos(2, 1),
                QueenPos(3, 5),
                QueenPos(5, 3),
                QueenPos(4, 7),
                QueenPos(7, 4),
            )
    }

    @Test
    fun `theory rejects negative limits and non-positive board sides`() {
        shouldThrow<IllegalArgumentException> { CornerQueenTheory.coldPairs(-1) }
        shouldThrow<IllegalArgumentException> { CornerQueenTheory.coldPositions(0) }
        shouldThrow<IllegalArgumentException> { QueenPos(-1, 0) }
        shouldThrow<IllegalArgumentException> { QueenPos(0, -1) }
    }
}
