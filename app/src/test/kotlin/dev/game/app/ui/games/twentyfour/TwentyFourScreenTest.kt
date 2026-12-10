package dev.game.app.ui.games.twentyfour

import androidx.activity.ComponentActivity
import androidx.compose.material3.Text
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.game.app.ui.match.MatchScreen
import dev.game.app.ui.result.ResultScreen
import dev.game.core.Clock
import dev.game.core.game.MatchRecord
import dev.game.core.game.MatchResult
import dev.game.core.games.twentyfour.Combination
import dev.game.core.games.twentyfour.Fraction
import dev.game.core.games.twentyfour.Operator
import dev.game.core.games.twentyfour.TwentyFourGame
import dev.game.core.games.twentyfour.TwentyFourSolver
import dev.game.core.games.twentyfour.combine
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** The smallest common phone, as in the other game screen tests. */
@Config(qualifiers = "w360dp-h640dp")
@RunWith(AndroidJUnit4::class)
class TwentyFourScreenTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val clock = Clock { compose.mainClock.currentTime }
    private val numbers = TwentyFourGame.roundAt(1, SEED, 0)

    private fun startMatch() {
        compose.setContent {
            MatchScreen(
                playable = twentyFourPlayable,
                level = 1,
                seed = SEED,
                clock = clock,
                onFinished = {},
            )
        }
    }

    private fun card(index: Int) = compose.onNodeWithContentDescription("Carta ${index + 1}")

    private fun tapCard(index: Int) {
        card(index).performClick()
        compose.waitForIdle()
    }

    private fun tapText(text: String) {
        compose.onNodeWithText(text).performClick()
        compose.waitForIdle()
    }

    private fun play(step: Combination) {
        tapCard(step.first)
        tapText(step.operator.symbol)
        tapCard(step.second)
    }

    @Test
    fun `tapping card operator card combines them`() {
        startMatch()
        compose.onNodeWithText("Rodada 1 / 5").assertIsDisplayed()
        numbers.forEachIndexed { index, number -> card(index).assertTextEquals(number.toString()) }
        listOf("Desfazer", "Recomeçar", "Pular", "Desistir").forEach {
            compose.onNodeWithText(it).assertIsDisplayed()
        }

        play(Combination(0, Operator.ADD, 1))

        card(0).assertTextEquals((numbers[0] + numbers[1]).toString())
        card(2).assertTextEquals(numbers[3].toString())
        card(3).assertDoesNotExist()
    }

    @Test
    fun `reaching twenty four starts the next round`() {
        startMatch()

        TwentyFourSolver.solve(numbers)!!.forEach(::play)

        compose.onNodeWithText("Rodada 2 / 5").assertIsDisplayed()
        val next = TwentyFourGame.roundAt(1, SEED, 1)
        next.forEachIndexed { index, number -> card(index).assertTextEquals(number.toString()) }
    }

    @Test
    fun `wrong last card is marked until undone`() {
        startMatch()
        // Adds or multiplies the first two cards three times, whichever does not end on 24.
        val steps =
            listOf(Operator.ADD, Operator.MULTIPLY, Operator.SUBTRACT)
                .map { operator -> List(3) { Combination(0, operator, 1) } }
                .first { steps ->
                    steps.fold(numbers.map { Fraction.of(it.toLong()) }) { cards, step ->
                        combine(cards, step)!!
                    } != listOf(Fraction.of(24))
                }

        steps.forEach(::play)

        card(0).assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Errada"))
        compose.onNodeWithText("Rodada 1 / 5").assertIsDisplayed()
        tapText("Desfazer")
        card(1).assertIsDisplayed()
    }

    @Test
    fun `reveal lists a solution for every round`() {
        val params = TwentyFourGame().generate(1, SEED, mapOf(TwentyFourGame.ROUNDS to 10))
        compose.setContent { Text(twentyFourPlayable.reveal(params).orEmpty()) }
        val lines =
            (0 until 10).map { round ->
                val numbers = TwentyFourGame.roundAt(1, SEED, round)
                val solution = TwentyFourSolver.expression(numbers, TwentyFourSolver.solve(numbers)!!)
                "Rodada ${round + 1}: $solution"
            }

        compose.onNodeWithText("Uma solução de cada rodada:\n" + lines.joinToString("\n")).assertIsDisplayed()
    }

    @Test
    fun `result buttons are reachable below a long reveal`() {
        compose.setContent {
            ResultScreen(
                gameName = "Jogo do 24",
                record = MatchRecord("twenty_four", 1, SEED, 1_000L, MatchResult.Lost, mapOf("Pulos" to 15)),
                reveal = List(15) { "Rodada ${it + 1}: 1 + 1" }.joinToString("\n"),
                onAgain = {},
                onBack = {},
            )
        }

        compose.onNodeWithText("De novo").performScrollTo().assertIsDisplayed()
    }

    private companion object {
        const val SEED = 24L
    }
}
