package dev.game.app.ui.games.cornerqueen

import androidx.activity.ComponentActivity
import androidx.compose.material3.Text
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.game.app.ui.match.MatchScreen
import dev.game.core.Clock
import dev.game.core.game.MatchRecord
import dev.game.core.game.MatchResult
import dev.game.core.game.Outcome
import dev.game.core.games.cornerqueen.CornerQueenAction
import dev.game.core.games.cornerqueen.CornerQueenGame
import dev.game.core.games.cornerqueen.CornerQueenRules
import dev.game.core.games.cornerqueen.CornerQueenStrategy
import dev.game.core.games.cornerqueen.CornerQueenTheory
import dev.game.core.games.cornerqueen.QueenPos
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** The smallest common phone, as in the other game screen tests. */
@Config(qualifiers = "w360dp-h640dp")
@RunWith(AndroidJUnit4::class)
class CornerQueenScreenTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    /** The match clock follows the test's frame clock (ADR-T04-1, ADR-T15-1). */
    private val clock = Clock { compose.mainClock.currentTime }
    private val records = mutableListOf<MatchRecord>()
    private val game = CornerQueenGame()

    private val seed =
        (0L..1_000L).first { s ->
            val start = game.generate(level = 1, seed = s).start
            CornerQueenRules.reachableMoves(start).any { it != QueenPos(0, 0) }
        }

    private fun startMatch(
        level: Int = 1,
        matchSeed: Long = seed,
    ) {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            MatchScreen(
                playable = cornerQueenPlayable,
                level = level,
                seed = matchSeed,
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

    private fun cellNode(
        pos: QueenPos,
        side: Int,
    ) = pos.toCell(side).let { cell ->
        compose.onNodeWithContentDescription("Linha ${cell.row + 1}, coluna ${cell.col + 1}")
    }

    private fun stateContains(text: String): SemanticsMatcher =
        SemanticsMatcher("StateDescription contains '$text'") { node ->
            node.config.getOrNull(SemanticsProperties.StateDescription)?.contains(text) == true
        }

    @Test
    fun `tapping a reachable cell moves the queen`() {
        val params = game.generate(level = 1, seed = seed)
        val start = params.start
        val reachable = CornerQueenRules.reachableMoves(start)
        val target = reachable.first { it != QueenPos(0, 0) }
        val unreachable =
            (0 until params.side)
                .flatMap { x -> (0 until params.side).map { y -> QueenPos(x, y) } }
                .first { it != start && it !in reachable }
        val expectedReply = CornerQueenStrategy.reply(target)

        startMatch(level = 1, matchSeed = seed)

        compose.onNodeWithText("Sua vez").assertIsDisplayed()
        cellNode(start, params.side).assert(stateContains("Rainha"))
        cellNode(target, params.side).assert(stateContains("Alcançável"))

        // Tapping an unreachable cell does nothing.
        cellNode(unreachable, params.side).performScrollTo().performClick()
        frame()
        compose.onNodeWithText("Sua vez").assertIsDisplayed()
        cellNode(start, params.side).assert(stateContains("Rainha"))

        // Tapping a reachable cell moves the queen and passes the turn to the app.
        cellNode(target, params.side).performScrollTo().performClick()
        frame()
        cellNode(target, params.side).assert(stateContains("Rainha"))
        compose.onNodeWithText("Vez do app").assertIsDisplayed()
        compose.onNodeWithText("Sua vez").assertDoesNotExist()

        // Tapping during the app's pause is ignored.
        advance(APP_REPLY_PAUSE_MILLIS - 100L)
        cellNode(QueenPos(0, 0), params.side).performScrollTo().performClick()
        frame()
        compose.onNodeWithText("Vez do app").assertIsDisplayed()

        // After the pause elapses, the app replies.
        advance(200L)
        cellNode(expectedReply, params.side).assert(stateContains("Rainha"))
        compose.onNodeWithText("Sua vez").assertIsDisplayed()
        assertEquals(emptyList<MatchRecord>(), records)
    }

    @Test
    fun `hint shows cold cells for three seconds on early levels`() {
        val params = game.generate(level = 2, seed = seed)
        val coldCell = CornerQueenTheory.coldPositions(params.side).first { it != QueenPos(0, 0) }

        startMatch(level = 2, matchSeed = seed)
        cellNode(coldCell, params.side).assert(stateContains("Casa fria"))

        advance(HINT_DURATION_MILLIS - 100L)
        cellNode(coldCell, params.side).assert(stateContains("Casa fria"))

        advance(200L)
        cellNode(coldCell, params.side).assert(stateContains("Casa fria").not())
    }

    @Test
    fun `hint is not shown on level three and above`() {
        val params = game.generate(level = 3, seed = seed)
        val coldCell = CornerQueenTheory.coldPositions(params.side).first { it != QueenPos(0, 0) }

        startMatch(level = 3, matchSeed = seed)

        cellNode(coldCell, params.side).assert(stateContains("Casa fria").not())
    }

    @Test
    fun `winning by reaching the corner finishes the match`() {
        val params = game.generate(level = 1, seed = seed)
        startMatch(level = 1, matchSeed = seed)
        var state = params.initialState

        while (game.outcome(state) == Outcome.Playing) {
            val move = CornerQueenStrategy.reply(state.queen)
            cellNode(move, params.side).performScrollTo().performClick()
            frame()
            state = game.apply(state, CornerQueenAction.Move(move))
            if (game.outcome(state) != Outcome.Playing) break
            advance(APP_REPLY_PAUSE_MILLIS + 100L)
            state = game.apply(state, CornerQueenAction.Reply)
        }

        assertEquals(listOf(MatchResult.Won), records.map { it.result })
        assertEquals(0, records.single().metrics["Primeiro erro"])
    }

    @Test
    fun `giving up finishes the match as lost`() {
        startMatch(level = 1, matchSeed = seed)

        compose.onNodeWithText("Desistir").performClick()
        frame()

        assertEquals(listOf(MatchResult.Lost), records.map { it.result })
    }

    @Test
    fun `large board renders on level five`() {
        val params = game.generate(level = 5, seed = seed)
        startMatch(level = 5, matchSeed = seed)

        compose.onNodeWithText("Sua vez").assertIsDisplayed()
        cellNode(params.start, params.side).assert(stateContains("Rainha"))
    }

    @Test
    fun `reveal shows winning move from initial position`() {
        val params = game.generate(level = 1, seed = seed)
        val best = CornerQueenStrategy.reply(params.start)
        var revealed = ""

        compose.setContent {
            revealed = cornerQueenPlayable.reveal(params).orEmpty()
            Text(revealed)
        }

        assertEquals(
            "Da posição (${params.start.x}, ${params.start.y}), um lance vencedor era (${best.x}, ${best.y}).",
            revealed,
        )
    }
}
