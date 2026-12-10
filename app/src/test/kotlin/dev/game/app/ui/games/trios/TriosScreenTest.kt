package dev.game.app.ui.games.trios

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.game.app.ui.match.MatchScreen
import dev.game.core.Clock
import dev.game.core.games.trios.TrioCard
import dev.game.core.games.trios.TrioChecker
import dev.game.core.games.trios.TrioColor
import dev.game.core.games.trios.TrioFilling
import dev.game.core.games.trios.TrioShape
import dev.game.core.games.trios.TriosDealer
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** The smallest common phone, as in the other screen tests. */
@Config(qualifiers = "w360dp-h640dp")
@RunWith(AndroidJUnit4::class)
class TriosScreenTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    /** The match clock follows the test's frame clock (ADR-T04-1, ADR-T15-1). */
    private val clock = Clock { compose.mainClock.currentTime }

    private fun startMatch() {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            MatchScreen(playable = triosPlayable, level = 1, seed = SEED, clock = clock, onFinished = {})
        }
        frame()
    }

    private fun frame() {
        compose.mainClock.advanceTimeByFrame()
    }

    private fun card(card: TrioCard) = compose.onNodeWithContentDescription(cardDescription(card))

    private fun tap(card: TrioCard) {
        card(card).performScrollTo()
        frame()
        card(card).performClick()
        frame()
    }

    @Test
    fun `picking a trio replaces it`() {
        val table = TriosDealer.deal(level = 1, seed = SEED).table
        val trio =
            table.indices
                .flatMap { i ->
                    (i + 1 until table.size).flatMap { j -> (j + 1 until table.size).map { listOf(i, j, it) } }
                }.first { (i, j, k) -> TrioChecker.isTrio(table[i], table[j], table[k]) }
                .map(table::get)
        startMatch()
        compose.onNodeWithText("Trincas: 0 / 4").assertIsDisplayed()
        compose.onNodeWithText("Tempo: 1:00").assertIsDisplayed()

        tap(trio[0])
        card(trio[0]).assertIsSelected()
        card(trio[1]).assertIsNotSelected()
        tap(trio[1])
        tap(trio[2])

        compose.onNodeWithText("Trincas: 1 / 4").assertExists()
        trio.forEach { card(it).assertDoesNotExist() }
    }

    @Test
    fun `card describes its attributes`() {
        assertEquals(
            "2 quadrados azuis listrados",
            cardDescription(TrioCard(TrioShape.SQUARE, TrioColor.BLUE, 2, TrioFilling.STRIPED)),
        )
        assertEquals(
            "1 círculo laranja em contorno",
            cardDescription(TrioCard(TrioShape.CIRCLE, TrioColor.ORANGE, 1, TrioFilling.OUTLINE)),
        )
        assertEquals(
            "3 triângulos pretos cheios",
            cardDescription(TrioCard(TrioShape.TRIANGLE, TrioColor.BLACK, 3)),
        )
        val first = TriosDealer.deal(level = 1, seed = SEED).table.first()
        startMatch()

        card(first).assertExists()
    }

    private companion object {
        const val SEED = 3L
    }
}
