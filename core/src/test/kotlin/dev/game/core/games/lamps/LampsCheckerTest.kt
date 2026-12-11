package dev.game.core.games.lamps

import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class LampsCheckerTest {
    @Test
    fun `checker accepts any valid solution`() {
        val accepted =
            listOf(
                // Two solutions of the same open board.
                lampsBoard("L.", ".L"),
                lampsBoard(".L", "L."),
                // Dots are only notes.
                lampsBoard("Lx", "xL"),
                lampsBoard("L2L"),
                // Two solutions of the same numbered board.
                lampsBoard("L1.", "..L"),
                lampsBoard(".1L", "L.."),
            )

        accepted.forEach { board ->
            withClue(board) { LampsRules.solved(board) shouldBe true }
        }
    }

    @Test
    fun `checker rejects near misses`() {
        val rejected =
            mapOf(
                "dark cell" to lampsBoard("L.", ".."),
                "dot instead of lamp" to lampsBoard("L.", ".x"),
                "lamps see each other" to lampsBoard("LL", ".L"),
                "wall has fewer lamps" to lampsBoard("L2.", "..L"),
                "wall has more lamps" to lampsBoard("L1L"),
                "numbered zero wall touched" to lampsBoard("L0L"),
            )

        rejected.forEach { (reason, board) ->
            withClue(reason) { LampsRules.solved(board) shouldBe false }
        }
    }
}
