package dev.game.app.ui.games.robots

import androidx.activity.ComponentActivity
import androidx.compose.material3.Text
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.game.app.ui.match.MatchScreen
import dev.game.core.Clock
import dev.game.core.game.MatchRecord
import dev.game.core.game.MatchResult
import dev.game.core.games.robots.Direction
import dev.game.core.games.robots.RobotMove
import dev.game.core.games.robots.RobotsGame
import dev.game.core.games.robots.RobotsRules
import dev.game.core.grid.Cell
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** The smallest common phone, as in the other game screen tests. */
@Config(qualifiers = "w360dp-h640dp")
@RunWith(AndroidJUnit4::class)
class RobotsScreenTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val clock = Clock { compose.mainClock.currentTime }
    private val records = mutableListOf<MatchRecord>()
    private val params = RobotsGame().generate(level = 1, seed = SEED)

    private val first = params.solution.first()
    private val from = params.robots[first.robot]
    private val to = RobotsRules.slide(params.board, params.robots, first.robot, first.direction)

    private fun startMatch() {
        compose.setContent {
            MatchScreen(
                playable = robotsPlayable,
                level = 1,
                seed = SEED,
                clock = clock,
                onFinished = { records += it },
            )
        }
    }

    private fun cellNode(cell: Cell) =
        compose.onNodeWithContentDescription("Linha ${cell.row + 1}, coluna ${cell.col + 1}")

    private fun hasState(
        cell: Cell,
        state: String,
    ) {
        cellNode(cell).assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, state))
    }

    private fun arrow(direction: Direction) =
        compose.onNodeWithContentDescription(
            when (direction) {
                Direction.UP -> "Mover para cima"
                Direction.DOWN -> "Mover para baixo"
                Direction.LEFT -> "Mover para a esquerda"
                Direction.RIGHT -> "Mover para a direita"
            },
        )

    private fun move(
        cell: Cell,
        move: RobotMove,
    ) {
        cellNode(cell).performClick()
        arrow(move.direction).performClick()
        compose.waitForIdle()
    }

    private fun press(text: String) {
        compose.onNodeWithText(text).performClick()
        compose.waitForIdle()
    }

    private fun showsMoves(moves: Int) {
        compose.onNodeWithText("Movimentos: $moves / par ${params.par}").assertIsDisplayed()
    }

    @Test
    fun `selecting a robot and a direction moves it`() {
        startMatch()
        showsMoves(0)
        arrow(first.direction).assertIsNotEnabled()
        hasState(from, "Robô vermelho")
        hasState(params.target, "Alvo")

        cellNode(from).performClick()
        hasState(from, "Robô vermelho, selecionado")
        arrow(first.direction).performClick()
        compose.waitForIdle()

        showsMoves(1)
        hasState(from, "Vazia")
        hasState(to, "Robô vermelho, selecionado")
    }

    @Test
    fun `swiping a robot moves it`() {
        startMatch()

        cellNode(from).performTouchInput {
            val delta =
                when (first.direction) {
                    Direction.UP -> Offset(0f, -2f * height)
                    Direction.DOWN -> Offset(0f, 2f * height)
                    Direction.LEFT -> Offset(-2f * width, 0f)
                    Direction.RIGHT -> Offset(2f * width, 0f)
                }
            swipe(center, center + delta)
        }
        compose.waitForIdle()

        showsMoves(1)
        hasState(to, "Robô vermelho, selecionado")
    }

    @Test
    fun `undo and restart move the robot back`() {
        startMatch()

        move(from, first)
        press("Desfazer")

        showsMoves(1)
        cellNode(to).assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Vazia"))

        move(from, first)
        press("Recomeçar")

        showsMoves(2)
        cellNode(to).assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Vazia"))
    }

    @Test
    fun `reaching the target wins`() {
        startMatch()

        var robots = params.robots
        for (step in params.solution) {
            move(robots[step.robot], step)
            val stop = RobotsRules.slide(params.board, robots, step.robot, step.direction)
            robots = robots.toMutableList().also { it[step.robot] = stop }
        }

        assertEquals(listOf(MatchResult.Won), records.map { it.result })
        assertEquals(
            mapOf("Movimentos" to params.par, "Caminho" to params.par, "Par" to params.par),
            records.single().metrics,
        )
    }

    @Test
    fun `give up loses the match`() {
        startMatch()

        press("Desistir")

        assertEquals(listOf(MatchResult.Lost), records.map { it.result })
    }

    @Test
    fun `reveal lists a minimal solution`() {
        val colors = listOf("Vermelho", "Azul", "Verde")
        val ways =
            mapOf(
                Direction.UP to "para cima",
                Direction.DOWN to "para baixo",
                Direction.LEFT to "para a esquerda",
                Direction.RIGHT to "para a direita",
            )
        val lines =
            params.solution
                .mapIndexed { index, step -> "${index + 1}. ${colors[step.robot]} ${ways[step.direction]}" }
                .joinToString("\n")

        compose.setContent { Text(robotsPlayable.reveal(params).orEmpty()) }

        compose.onNodeWithText("Uma solução mínima:\n$lines").assertIsDisplayed()
    }

    private companion object {
        const val SEED = 2026L
    }
}
