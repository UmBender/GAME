package dev.game.app.ui.flash

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.remember
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.game.core.Clock
import dev.game.core.flash.Exposure
import dev.game.core.flash.FlashConfig
import dev.game.core.flash.FlashInput
import dev.game.core.flash.FlashPhase
import dev.game.core.flash.FlashPhases
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FlashHostTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    /** The injected clock follows the test's frame clock (ADR-T04-1). */
    private val clock = Clock { compose.mainClock.currentTime }
    private val inputs = mutableListOf<FlashInput>()

    private fun show(config: FlashConfig) {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            val phases = remember { FlashPhases(config, clock) }
            FlashHost(phases) { phase, onInput ->
                Column {
                    when (phase) {
                        is FlashPhase.Memorize -> Text(phase.visibleItem?.let { "Item $it" } ?: "Intervalo")
                        FlashPhase.Transform -> Text("Transformando")
                        FlashPhase.Recall -> Text("Recordar")
                    }
                    Button(onClick = { inputs += onInput() }) { Text("Tocar") }
                }
            }
        }
    }

    private fun shows(text: String) {
        compose.onNodeWithText(text).assertIsDisplayed()
    }

    @Test
    fun `host hides content when recall starts`() {
        show(FlashConfig(Exposure.Whole(millis = 1_500L)))
        shows("Item 0")
        compose.onNodeWithText("Recordar").assertDoesNotExist()

        compose.mainClock.advanceTimeBy(1_400L)
        shows("Item 0")
        compose.mainClock.advanceTimeBy(200L)

        compose.onNodeWithText("Item 0").assertDoesNotExist()
        shows("Recordar")
    }

    @Test
    fun `host shows sequence items as the clock advances`() {
        show(FlashConfig(Exposure.Sequence(count = 3, onMillis = 500L, gapMillis = 250L), transformMillis = 300L))
        val steps =
            listOf(
                600L to "Intervalo",
                300L to "Item 1",
                400L to "Intervalo",
                300L to "Item 2",
                500L to "Transformando",
                300L to "Recordar",
            )
        shows("Item 0")

        for ((millis, text) in steps) {
            compose.mainClock.advanceTimeBy(millis)
            shows(text)
        }

        compose.onNodeWithText("Item 2").assertDoesNotExist()
    }

    @Test
    fun `host input ends memorize when configured`() {
        show(FlashConfig(Exposure.Whole(), endsOnInput = true))
        compose.mainClock.advanceTimeBy(5_000L)
        shows("Item 0")

        compose.onNodeWithText("Tocar").performClick()
        // The paused frame clock recomposes only on the next frame.
        compose.mainClock.advanceTimeByFrame()
        shows("Recordar")
        compose.onNodeWithText("Tocar").performClick()

        assertEquals(listOf(FlashInput.EndsMemorize, FlashInput.Accepted), inputs)
    }

    @Test
    fun `host ignores input while memorizing`() {
        show(FlashConfig(Exposure.Whole(millis = 1_000L)))

        compose.onNodeWithText("Tocar").performClick()

        assertEquals(listOf(FlashInput.Ignored), inputs)
        shows("Item 0")
        compose.mainClock.advanceTimeBy(1_100L)
        shows("Recordar")
    }
}
