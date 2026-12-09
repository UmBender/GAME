package dev.game.app.ui.games.nim

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.game.app.ui.match.MatchScreen
import dev.game.core.Clock
import dev.game.core.Rng
import dev.game.core.game.MatchRecord
import dev.game.core.game.MatchResult
import dev.game.core.game.Outcome
import dev.game.core.games.nim.NimAction
import dev.game.core.games.nim.NimGame
import dev.game.core.games.nim.NimMove
import dev.game.core.games.nim.NimState
import dev.game.core.games.nim.NimStrategy
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** The smallest common phone, as in the hidden code screen test (T10). */
@Config(qualifiers = "w360dp-h640dp")
@RunWith(AndroidJUnit4::class)
class NimScreenTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    /** The match clock follows the test's frame clock (ADR-T04-1, ADR-T15-1). */
    private val clock = Clock { compose.mainClock.currentTime }
    private val records = mutableListOf<MatchRecord>()
    private val game = NimGame()

    /** Level 1, with a first pile of at least three sticks. */
    private val seed = (0L..1_000L).first { game.generate(level = 1, seed = it).piles[0] >= 3 }
    private val params = game.generate(level = 1, seed = seed)

    private fun startMatch() {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            MatchScreen(
                playable = nimPlayable,
                level = 1,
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

    /** The description of stick [stick] of pile [pile], both counted from 1 on screen. */
    private fun stickName(
        pile: Int,
        stick: Int,
    ): String = "Pilha $pile, palito $stick"

    /** Taps the stick that makes [move] (pile and sticks counted from 0 in `:core`). */
    private fun tapMove(
        piles: List<Int>,
        move: NimMove,
    ) {
        val first = piles[move.pile] - move.count + 1
        compose.onNodeWithContentDescription(stickName(move.pile + 1, first)).performScrollTo().performClick()
        frame()
    }

    private fun shows(text: String) {
        compose.onNodeWithText(text).performScrollTo().assertIsDisplayed()
    }

    private fun showsPiles(state: NimState) {
        state.piles.forEachIndexed { index, sticks -> shows("Pilha ${index + 1}: $sticks") }
    }

    @Test
    fun `tapping a stick removes it and the rest`() {
        startMatch()
        showsPiles(params.initialState)
        shows("Sua vez")

        tapMove(params.piles, NimMove(pile = 0, count = params.piles[0] - 1))

        shows("Pilha 1: 1")
        compose.onNodeWithContentDescription(stickName(1, 1)).assertExists()
        compose.onNodeWithContentDescription(stickName(1, 2)).assertDoesNotExist()
        compose.onNodeWithContentDescription(stickName(1, params.piles[0])).assertDoesNotExist()
        shows("Pilha 2: ${params.piles[1]}")
        shows("Pilha 3: ${params.piles[2]}")
        shows("O app está pensando…")
    }

    @Test
    fun `app replies after its pause`() {
        val move = NimMove(pile = 0, count = params.piles[0] - 1)
        val afterPlayer = game.apply(params.initialState, NimAction.Take(move))
        val afterApp = game.apply(afterPlayer, NimAction.Reply)
        val reply = checkNotNull(afterApp.lastReply)
        startMatch()

        tapMove(params.piles, move)
        compose.mainClock.advanceTimeBy(700L)
        compose.onNodeWithContentDescription(stickName(2, 1)).performScrollTo().performClick()
        frame()

        showsPiles(afterPlayer)
        shows("O app está pensando…")
        compose.onNodeWithText("Sua vez").assertDoesNotExist()

        compose.mainClock.advanceTimeBy(200L)
        frame()

        showsPiles(afterApp)
        shows("O app tirou ${reply.count} da pilha ${reply.pile + 1}")
        shows("Sua vez")
        assertEquals(emptyList<MatchRecord>(), records)
    }

    @Test
    fun `following the strategy wins the match`() {
        startMatch()
        var state = params.initialState

        while (game.outcome(state) == Outcome.Playing) {
            showsPiles(state)
            val move = NimStrategy.reply(state.piles, Rng(0L))
            tapMove(state.piles, move)
            state = game.apply(state, NimAction.Take(move))
            if (game.outcome(state) != Outcome.Playing) break
            compose.mainClock.advanceTimeBy(900L)
            frame()
            state = game.apply(state, NimAction.Reply)
        }

        assertEquals(listOf(MatchResult.Won), records.map { it.result })
        assertEquals(0, records.single().metrics["Primeiro erro"])
    }
}
