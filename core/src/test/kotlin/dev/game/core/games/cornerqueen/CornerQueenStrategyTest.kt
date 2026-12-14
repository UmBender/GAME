package dev.game.core.games.cornerqueen

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class CornerQueenStrategyTest {
    @Test
    fun `reply from hot position picks cold position in left down diagonal order`() {
        // From (2, 2): left reaches (1, 2), down reaches (2, 1), diagonal reaches (0, 0) -> left wins tie.
        CornerQueenStrategy.reply(QueenPos(2, 2)) shouldBe QueenPos(1, 2)

        // From (2, 3): no cold left, down reaches (2, 1), diagonal reaches (1, 2) -> down wins tie.
        CornerQueenStrategy.reply(QueenPos(2, 3)) shouldBe QueenPos(2, 1)

        // From (4, 4): only diagonal reaches (0, 0).
        CornerQueenStrategy.reply(QueenPos(4, 4)) shouldBe QueenPos(0, 0)
    }

    @Test
    fun `reply from nonzero cold position steps one square left`() {
        CornerQueenStrategy.reply(QueenPos(1, 2)) shouldBe QueenPos(0, 2)
        CornerQueenStrategy.reply(QueenPos(5, 3)) shouldBe QueenPos(4, 3)
    }

    @Test
    fun `reply at the corner throws`() {
        shouldThrow<IllegalArgumentException> { CornerQueenStrategy.reply(QueenPos(0, 0)) }
    }
}
