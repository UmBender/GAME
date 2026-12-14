package dev.game.app.ui.games.blindmaze

import androidx.activity.ComponentActivity
import androidx.compose.material3.Text
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.game.app.ui.match.MatchScreen
import dev.game.core.Clock
import dev.game.core.game.MatchRecord
import dev.game.core.game.MatchResult
import dev.game.core.games.blindmaze.BlindMazeGame
import dev.game.core.games.blindmaze.BlindMazeRules
import dev.game.core.games.blindmaze.MazeWall
import dev.game.core.grid.Cell
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** The smallest common phone, as in the other game screen tests. */
@Config(qualifiers = "w360dp-h640dp")
@RunWith(AndroidJUnit4::class)
class BlindMazeScreenTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    /** The match clock follows the test's frame clock (ADR-T04-1, ADR-T15-1). */
    private val clock = Clock { compose.mainClock.currentTime }
    private val records = mutableListOf<MatchRecord>()
    private val game = BlindMazeGame()

    private fun startMatch(
        level: Int = 1,
        seed: Long = SEED,
    ) {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            MatchScreen(
                playable = blindMazePlayable,
                level = level,
                seed = seed,
                clock = clock,
                onFinished = { records += it },
            )
        }
        frame()
    }

    private fun frame() {
        compose.mainClock.advanceTimeByFrame()
    }

    private fun advance(millis: Long) {
        compose.mainClock.advanceTimeBy(millis)
        frame()
    }

    private fun cellNode(cell: Cell) =
        compose.onNodeWithContentDescription("Linha ${cell.row + 1}, coluna ${cell.col + 1}")

    private fun assertCellState(
        cell: Cell,
        state: String,
    ) {
        cellNode(cell).assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, state))
    }

    private fun assertCellStateContains(
        cell: Cell,
        substring: String,
    ) {
        cellNode(cell).assert(
            SemanticsMatcher("StateDescription contains '$substring'") { node ->
                val value = node.config.getOrElseNullable(SemanticsProperties.StateDescription) { null }
                value?.contains(substring) == true
            },
        )
    }

    private fun findSeedWithStartWall(level: Int = 1): Long =
        (0L..1_000L).first { candidate ->
            val p = game.generate(level = level, seed = candidate)
            val wallNeighbors =
                listOf(Cell(0, 1), Cell(1, 0)).count { neighbor ->
                    BlindMazeRules.hasWall(p.walls, p.start, neighbor)
                }
            wallNeighbors == 1
        }

    @Test
    fun `walls hide after the flash duration`() {
        val params = game.generate(level = 1, seed = SEED)
        val sampleWall = params.walls.first()

        startMatch(level = 1, seed = SEED)

        compose.onNodeWithText("Memorize o labirinto").assertIsDisplayed()
        compose.onNodeWithText("Batidas restantes: ${params.bumpLimit}").assertIsDisplayed()
        assertCellStateContains(sampleWall.first, "paredes:")
        cellNode(params.start).assertIsNotEnabled()
        cellNode(Cell(0, 1)).assertIsNotEnabled()

        advance(params.displayMillis + FRAME_SLACK)

        compose.onNodeWithText("Passos: 0").assertIsDisplayed()
        assertCellState(params.start, "Posição atual")
        assertCellState(params.exit, "Saída")
        assertCellState(sampleWall.first, expectedBaseLabel(sampleWall.first, params.start, params.exit))
        cellNode(Cell(0, 1)).assertIsEnabled()
    }

    @Test
    fun `tapping an adjacent cell moves or bumps`() {
        val mixedSeed = findSeedWithStartWall(level = 1)
        val params = game.generate(level = 1, seed = mixedSeed)
        val path = BlindMazeRules.findPath(params.side, params.start, params.exit, params.walls)!!
        val walledNeighbor =
            listOf(Cell(0, 1), Cell(1, 0)).first { BlindMazeRules.hasWall(params.walls, params.start, it) }
        val openNeighbor = path[1]

        startMatch(level = 1, seed = mixedSeed)
        advance(params.displayMillis + FRAME_SLACK)

        cellNode(walledNeighbor).performClick()
        frame()

        compose.onNodeWithText("Passos: 0").assertIsDisplayed()
        compose.onNodeWithText("Batidas restantes: ${params.bumpLimit - 1}").assertIsDisplayed()
        assertCellStateContains(params.start, "Posição atual, paredes:")
        assertCellStateContains(walledNeighbor, "paredes:")
        assertEquals(emptyList<MatchRecord>(), records)

        cellNode(openNeighbor).performClick()
        frame()

        compose.onNodeWithText("Passos: 1").assertIsDisplayed()
        assertCellStateContains(openNeighbor, "Posição atual")
        assertCellStateContains(params.start, "Entrada, paredes:")

        path.drop(2).forEach { cell ->
            cellNode(cell).performClick()
            frame()
        }

        assertEquals(listOf(MatchResult.Won), records.map { it.result })
        assertEquals(path.size - 1, records.single().metrics["Passos"])
        assertEquals(1, records.single().metrics["Batidas"])
    }

    @Test
    fun `exceeding bump limit reveals all walls`() {
        val mixedSeed = findSeedWithStartWall(level = 5)
        val params = game.generate(level = 5, seed = mixedSeed)
        val walledNeighbor =
            listOf(Cell(0, 1), Cell(1, 0)).first { BlindMazeRules.hasWall(params.walls, params.start, it) }
        val startWall = MazeWall.between(params.start, walledNeighbor)
        val otherWall = params.walls.first { it != startWall }

        startMatch(level = 5, seed = mixedSeed)
        advance(params.displayMillis + FRAME_SLACK)

        repeat(params.bumpLimit + 1) {
            cellNode(walledNeighbor).performClick()
            frame()
        }

        assertEquals(listOf(MatchResult.Lost), records.map { it.result })
        compose.onNodeWithText("Batidas restantes: 0").assertIsDisplayed()
        assertCellStateContains(otherWall.first, "paredes:")
    }

    @Test
    fun `giving up finishes the match as lost`() {
        startMatch(level = 1, seed = SEED)

        compose.onNodeWithText("Desistir").performClick()
        frame()

        assertEquals(listOf(MatchResult.Lost), records.map { it.result })
    }

    @Test
    fun `reveal shows shortest path from start to exit`() {
        val params = game.generate(level = 1, seed = SEED)
        val path = BlindMazeRules.findPath(params.side, params.start, params.exit, params.walls)!!
        val expected = "Caminho até a saída: " + path.joinToString(" → ") { "(${it.row + 1}, ${it.col + 1})" }
        var revealed = ""

        compose.setContent {
            revealed = blindMazePlayable.reveal(params).orEmpty()
            Text(revealed)
        }

        assertEquals(expected, revealed)
    }

    private fun expectedBaseLabel(
        cell: Cell,
        start: Cell,
        exit: Cell,
    ): String =
        when (cell) {
            start -> "Posição atual"
            exit -> "Saída"
            else -> "Vazia"
        }

    private companion object {
        const val SEED = 39L
        const val FRAME_SLACK = 100L
    }
}
