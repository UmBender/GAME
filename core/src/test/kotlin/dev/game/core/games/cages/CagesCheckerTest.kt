package dev.game.core.games.cages

import dev.game.core.games.cages.CagesFixtures.answer
import dev.game.core.games.cages.CagesFixtures.cages
import dev.game.core.games.cages.CagesFixtures.grid
import dev.game.core.games.cages.CagesFixtures.otherSolution
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class CagesCheckerTest {
    @Test
    fun `checker accepts any valid solution`() {
        CagesChecker.solves(answer, cages) shouldBe true
        CagesChecker.solves(otherSolution, cages) shouldBe true
        CagesChecker.wrongCages(otherSolution, cages) shouldBe emptyList()
    }

    @Test
    fun `checker rejects near misses`() {
        val misses =
            mapOf(
                "empty cell" to grid("1234", "2143", "3412", "432."),
                "column repeat" to grid("2134", "2143", "3412", "4321"),
                "row repeat" to grid("1212", "2143", "3412", "4321"),
                "wrong cages" to grid("3412", "2143", "1234", "4321"),
                "digit above the size" to grid("1254", "2143", "3412", "4321"),
            )

        misses.forEach { (name, values) -> withClue(name) { CagesChecker.solves(values, cages) shouldBe false } }
    }

    @Test
    fun `only full cages that miss their target are wrong`() {
        // The first pair is full and wrong (1 and 3), the second is half empty, the third is right.
        val values = grid("134.", "21..", "....", "....")

        CagesChecker.wrongCages(values, cages) shouldBe listOf(cages[0])
    }
}
