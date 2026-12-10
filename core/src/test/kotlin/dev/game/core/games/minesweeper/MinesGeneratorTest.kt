package dev.game.core.games.minesweeper

import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class MinesGeneratorTest {
    @Test
    fun `board sizes follow the option table`() {
        MinesSize.of(1) shouldBe MinesSize(9, 9, 10)
        MinesSize.of(2) shouldBe MinesSize(16, 16, 40)
        MinesSize.of(3) shouldBe MinesSize(16, 30, 99)
    }

    @Test
    fun `exhausted budget falls back to a deterministic board`() {
        val size = MinesSize.of(3)

        val layout = MinesGenerator.generate(size, seed = 7L, budget = 0)

        layout.fallback.shouldBeTrue()
        layout shouldBe MinesGenerator.generate(size, seed = 7L, budget = 0)
        layout.board.rows shouldBe 16
        layout.board.cols shouldBe 30
        layout.board.mines shouldHaveSize 99
        layout.board.count(layout.start) shouldBe 0
        MinesSolver.solve(layout.board, MinesRules.reveal(layout.board, layout.start, emptySet())) shouldHaveSize
            layout.board.safeCount
    }
}
