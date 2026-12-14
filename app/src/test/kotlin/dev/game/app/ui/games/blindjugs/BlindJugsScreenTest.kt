package dev.game.app.ui.games.blindjugs

import androidx.activity.ComponentActivity
import androidx.compose.material3.Text
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.game.app.ui.match.MatchScreen
import dev.game.core.Clock
import dev.game.core.game.MatchRecord
import dev.game.core.game.MatchResult
import dev.game.core.games.blindjugs.BlindJugsGame
import dev.game.core.games.blindjugs.BlindJugsRules
import dev.game.core.games.blindjugs.BlindJugsStep
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** The smallest common phone, as in the other game screen tests. */
@Config(qualifiers = "w360dp-h640dp")
@RunWith(AndroidJUnit4::class)
class BlindJugsScreenTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val clock = Clock { compose.mainClock.currentTime }
    private val records = mutableListOf<MatchRecord>()
    private val game = BlindJugsGame()

    private fun startMatch(
        level: Int = 1,
        seed: Long = SEED,
    ) {
        compose.setContent {
            MatchScreen(
                playable = blindJugsPlayable,
                level = level,
                seed = seed,
                clock = clock,
                onFinished = { records += it },
            )
        }
        compose.waitForIdle()
    }

    @Test
    fun `jugs hide current volume during play`() {
        val params = game.generate(level = 1, seed = SEED)
        startMatch(level = 1, seed = SEED)

        compose.onNodeWithText("Alvo: ${params.target} L").assertIsDisplayed()
        compose.onNodeWithText("Jogadas: 0 / ${params.moveLimit}").assertIsDisplayed()
        params.capacities.forEachIndexed { index, cap ->
            compose.onNodeWithText("Jarra ${index + 1}").assertIsDisplayed()
            compose.onNodeWithText("Capacidade: $cap L").assertIsDisplayed()
        }
        compose.onNodeWithText("Encher").assertIsNotEnabled()
        compose.onNodeWithText("Esvaziar").assertIsNotEnabled()
        compose.onNodeWithText("Declarar alvo").assertIsNotEnabled()

        compose.onNodeWithText("Jarra 1").performClick()
        compose.waitForIdle()
        compose.onNodeWithText("Encher").assertIsEnabled()
        compose.onNodeWithText("Encher").performClick()
        compose.waitForIdle()

        compose.onNodeWithText("Jogadas: 1 / ${params.moveLimit}").assertIsDisplayed()
        compose.onNodeWithText("Volume: ${params.capacities[0]} L").assertDoesNotExist()
        compose.onNodeWithText("Volume: 0 L").assertDoesNotExist()
    }

    @Test
    fun `filling pouring and declaring finishes the match`() {
        val params = game.generate(level = 1, seed = SEED)
        val path = BlindJugsRules.shortestPath(params.capacities, params.target)!!
        startMatch(level = 1, seed = SEED)

        var volumes = List(params.capacities.size) { 0 }
        var selected: Int? = null

        for (step in path) {
            when (step) {
                is BlindJugsStep.Fill -> {
                    if (selected != step.index) {
                        compose.onNodeWithText("Jarra ${step.index + 1}").performClick()
                        selected = step.index
                    }
                    compose.onNodeWithText("Encher").performClick()
                    volumes = BlindJugsRules.fill(volumes, params.capacities, step.index)
                }

                is BlindJugsStep.Empty -> {
                    if (selected != step.index) {
                        compose.onNodeWithText("Jarra ${step.index + 1}").performClick()
                        selected = step.index
                    }
                    compose.onNodeWithText("Esvaziar").performClick()
                    volumes = BlindJugsRules.empty(volumes, step.index)
                }

                is BlindJugsStep.Pour -> {
                    if (selected != step.from) {
                        compose.onNodeWithText("Jarra ${step.from + 1}").performClick()
                    }
                    compose.onNodeWithText("Jarra ${step.to + 1}").performClick()
                    selected = null
                    volumes = BlindJugsRules.pour(volumes, params.capacities, step.from, step.to)
                }
            }
            compose.waitForIdle()
        }

        val targetJug = volumes.indexOf(params.target)
        if (selected != targetJug) {
            compose.onNodeWithText("Jarra ${targetJug + 1}").performClick()
        }
        compose.onNodeWithText("Declarar alvo").performClick()
        compose.waitForIdle()

        assertEquals(listOf(MatchResult.Won), records.map { it.result })
        assertEquals(params.minMoves, records.single().metrics["Jogadas"])
        assertEquals(params.target, records.single().metrics["Alvo"])
    }

    @Test
    fun `wrong declare and give up lose and reveal actual volumes`() {
        val params = game.generate(level = 1, seed = SEED)
        startMatch(level = 1, seed = SEED)

        compose.onNodeWithText("Jarra 1").performClick()
        compose.onNodeWithText("Encher").performClick()
        compose.onNodeWithText("Declarar alvo").performClick()
        compose.waitForIdle()

        assertEquals(listOf(MatchResult.Lost), records.map { it.result })
        compose.onNodeWithText("Volume: ${params.capacities[0]} L").assertIsDisplayed()
        compose.onNodeWithText("Volume: 0 L").assertIsDisplayed()
    }

    @Test
    fun `giving up loses and reveals actual volumes`() {
        val params = game.generate(level = 1, seed = SEED)
        startMatch(level = 1, seed = SEED)

        compose.onNodeWithText("Jarra 2").performClick()
        compose.onNodeWithText("Encher").performClick()
        compose.onNodeWithText("Desistir").performClick()
        compose.waitForIdle()

        assertEquals(listOf(MatchResult.Lost), records.map { it.result })
        compose.onNodeWithText("Volume: 0 L").assertIsDisplayed()
        compose.onNodeWithText("Volume: ${params.capacities[1]} L").assertIsDisplayed()
    }

    @Test
    fun `reveal shows target and shortest bfs solution`() {
        val params = game.generate(level = 1, seed = SEED)
        val path = BlindJugsRules.shortestPath(params.capacities, params.target)!!
        val stepsText =
            path.joinToString(", ") { step ->
                when (step) {
                    is BlindJugsStep.Fill -> "Encher J${step.index + 1}"
                    is BlindJugsStep.Empty -> "Esvaziar J${step.index + 1}"
                    is BlindJugsStep.Pour -> "J${step.from + 1} → J${step.to + 1}"
                }
            }
        val expected = "Alvo ${params.target} L (mínimo ${params.minMoves}): $stepsText"
        var revealed = ""

        compose.setContent {
            revealed = blindJugsPlayable.reveal(params).orEmpty()
            Text(revealed)
        }

        assertEquals(expected, revealed)
    }

    private companion object {
        const val SEED = 40L
    }
}
