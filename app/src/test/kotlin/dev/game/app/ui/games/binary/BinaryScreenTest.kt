package dev.game.app.ui.games.binary

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.game.app.ui.match.MatchScreen
import dev.game.core.Clock
import dev.game.core.game.MatchRecord
import dev.game.core.game.MatchResult
import dev.game.core.games.binary.Base
import dev.game.core.games.binary.BinaryBlitzGame
import dev.game.core.games.binary.BinaryQuestion
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** The smallest common phone, as in the hidden code screen test (T10). */
@Config(qualifiers = "w360dp-h640dp")
@RunWith(AndroidJUnit4::class)
class BinaryScreenTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    /** The match clock follows the test's frame clock (ADR-T04-1, ADR-T15-1). */
    private val clock = Clock { compose.mainClock.currentTime }
    private val records = mutableListOf<MatchRecord>()

    /** Level and seed of the match on screen; changing them starts a new match. */
    private var level by mutableIntStateOf(1)
    private var seed by mutableLongStateOf(0L)

    private fun startMatch(
        firstLevel: Int,
        firstSeed: Long,
    ) {
        level = firstLevel
        seed = firstSeed
        compose.mainClock.autoAdvance = false
        compose.setContent {
            MatchScreen(
                playable = binaryBlitzPlayable,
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

    private fun tap(text: String) {
        compose.onNodeWithText(text).performClick()
        frame()
    }

    private fun type(text: String) {
        text.forEach { tap(it.toString()) }
    }

    private fun shows(text: String) {
        compose.onNodeWithText(text).assertIsDisplayed()
    }

    /** The first seed whose first question at [level] satisfies [wanted]. */
    private fun seedWhere(
        level: Int,
        wanted: (BinaryQuestion) -> Boolean,
    ): Long = (0L..1_000L).first { wanted(BinaryBlitzGame.questionAt(level, it, index = 0)) }

    @Test
    fun `correct answer advances without enter`() {
        val first = BinaryBlitzGame.questionAt(level = 1, seed = 3L, index = 0)
        startMatch(firstLevel = 1, firstSeed = 3L)
        shows("Acertos: 0 de 10")
        shows("Resposta: _")
        val answer = first.canonicalAnswer()

        type(answer.dropLast(1))
        if (answer.length > 1) shows("Resposta: ${answer.dropLast(1)}")
        type(answer.takeLast(1))

        shows("Acertos: 1 de 10")
        shows("Resposta: _")
    }

    @Test
    fun `keypad matches answer base`() {
        startMatch(firstLevel = 1, firstSeed = 0L)
        shows("binário → decimal")
        (0..9).forEach { shows("$it") }
        compose.onNodeWithText("A").assertDoesNotExist()

        level = 2
        frame()
        shows("decimal → binário")
        shows("0")
        shows("1")
        compose.onNodeWithText("2").assertDoesNotExist()

        level = 3
        seed = seedWhere(level = 3) { it.answerBase == Base.HEX }
        frame()
        shows("decimal → hexadecimal")
        "0123456789ABCDEF".forEach { shows("$it") }

        level = 4
        seed = 0L
        frame()
        shows("resposta em binário")
    }

    @Test
    fun `erase removes the last digit`() {
        val firstSeed = seedWhere(level = 2) { it.answer >= 4 }
        val question = BinaryBlitzGame.questionAt(level = 2, seed = firstSeed, index = 0)
        val wrong = Base.BINARY.format(question.answer + 1)
        startMatch(firstLevel = 2, firstSeed = firstSeed)

        type(wrong)
        shows("Resposta: $wrong")
        tap("Apagar")

        shows("Resposta: ${wrong.dropLast(1)}")
        shows("Acertos: 0 de 10")
    }

    @Test
    fun `round ends when time runs out`() {
        startMatch(firstLevel = 1, firstSeed = 0L)
        shows("Tempo: 1:00")

        compose.mainClock.advanceTimeBy(18_000L)
        shows("Tempo: 0:42")
        assertEquals(emptyList<MatchRecord>(), records)

        compose.mainClock.advanceTimeBy(42_000L)
        frame()

        assertEquals(listOf(MatchResult.Lost), records.map { it.result })
        assertEquals(0, records.single().metrics["Acertos"])
    }
}
