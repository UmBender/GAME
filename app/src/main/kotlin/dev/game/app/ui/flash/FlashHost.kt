package dev.game.app.ui.flash

import androidx.compose.runtime.Composable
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
    TODO("$phases $content")
}
