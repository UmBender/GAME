package dev.game.app.ui.games.digitspan

import androidx.compose.runtime.Composable
import dev.game.app.ui.match.PlayableGame
import dev.game.core.games.digitspan.DigitSpanGame
import dev.game.core.games.digitspan.DigitSpanParams
import dev.game.core.games.digitspan.DigitSpanState
import dev.game.core.games.digitspan.SpanAnswer

/** The digit span and its screen. */
val digitSpanPlayable: PlayableGame<DigitSpanParams, DigitSpanState, SpanAnswer> =
    PlayableGame(DigitSpanGame()) { state, onAction -> DigitSpanScreen(state, onAction) }

/**
 * Shows the digits one at a time through the flash phases (ADR-T04-1),
 * then a keypad 0–9 with erase; the answer is sent when its last digit is
 * typed.
 */
@Composable
fun DigitSpanScreen(
    state: DigitSpanState,
    onAnswer: (SpanAnswer) -> Unit,
): Unit = TODO()
