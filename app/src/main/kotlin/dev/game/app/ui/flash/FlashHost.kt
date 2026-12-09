package dev.game.app.ui.flash

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import dev.game.core.flash.FlashInput
import dev.game.core.flash.FlashPhase
import dev.game.core.flash.FlashPhases

/**
 * Follows [phases] frame by frame from their clock and draws [content]
 * for the current phase; `onInput` hands an input to the phases and says
 * what it did (ADR-T04-1).
 */
@Composable
fun FlashHost(
    phases: FlashPhases,
    content: @Composable (phase: FlashPhase, onInput: () -> FlashInput) -> Unit,
) {
    var phase by remember(phases) { mutableStateOf(phases.phase()) }

    // Asks for frames only while the clock can change the phase; each change restarts the wait.
    LaunchedEffect(phases, phase) {
        val shown = phase
        if (phases.millisToNextChange() != null) {
            var now = shown
            while (now == shown) {
                withFrameNanos { }
                now = phases.phase()
            }
            phase = now
        }
    }

    content(phase) {
        val result = phases.input()
        phase = phases.phase()
        result
    }
}
