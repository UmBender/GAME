package dev.game.app.ui.games.digitspan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import dev.game.app.R
import dev.game.app.ui.flash.FlashHost
import dev.game.app.ui.match.LocalMatchClock
import dev.game.app.ui.match.PlayableGame
import dev.game.core.flash.FlashInput
import dev.game.core.flash.FlashPhase
import dev.game.core.flash.FlashPhases
import dev.game.core.games.digitspan.DigitSpanGame
import dev.game.core.games.digitspan.DigitSpanParams
import dev.game.core.games.digitspan.DigitSpanState
import dev.game.core.games.digitspan.SpanAnswer
import dev.game.core.games.digitspan.SpanMode

/** The digit span and its screen. */
val digitSpanPlayable: PlayableGame<DigitSpanParams, DigitSpanState, SpanAnswer> =
    PlayableGame(
        DigitSpanGame(),
        icon = R.drawable.ic_game_digit_span,
    ) { state, onAction -> DigitSpanScreen(state, onAction) }

/**
 * Shows the digits one at a time through the flash phases (ADR-T04-1),
 * then a keypad 0–9 with erase; the answer is sent when its last digit is
 * typed.
 */
@Composable
fun DigitSpanScreen(
    state: DigitSpanState,
    onAnswer: (SpanAnswer) -> Unit,
) {
    val clock = LocalMatchClock.current
    val phases = remember(state.digits, state.flash) { FlashPhases(state.flash, clock) }
    var entry by remember(phases) { mutableStateOf(emptyList<Int>()) }
    val length = state.digits.size

    FlashHost(phases) { phase, onInput ->
        val recalling = phase == FlashPhase.Recall
        Column(
            modifier = Modifier.verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text =
                    stringResource(
                        if (state.mode == SpanMode.REVERSE) R.string.digit_span_reverse else R.string.digit_span_direct,
                    ),
                style = MaterialTheme.typography.titleMedium,
            )
            Box(modifier = Modifier.height(LIT_HEIGHT.dp)) {
                val lit = (phase as? FlashPhase.Memorize)?.visibleItem
                if (lit != null) {
                    Text(text = "${state.digits[lit]}", style = MaterialTheme.typography.displayLarge)
                }
            }
            Text(
                text = (0 until length).joinToString(" ") { entry.getOrNull(it)?.toString() ?: "_" },
                style = MaterialTheme.typography.titleLarge.copy(fontFamily = FontFamily.Monospace),
            )
            Keypad(enabled = recalling) { digit ->
                if (onInput() == FlashInput.Accepted) {
                    entry = entry + digit
                    if (entry.size == length) onAnswer(SpanAnswer(entry))
                }
            }
            OutlinedButton(onClick = { entry = entry.dropLast(1) }, enabled = recalling && entry.isNotEmpty()) {
                Text(stringResource(R.string.digit_span_erase))
            }
        }
    }
}

/** Keys 1 to 9 and then 0, five per row. */
@Composable
private fun Keypad(
    enabled: Boolean,
    onDigit: (Int) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(KEY_GAP.dp)) {
        KEYS.chunked(KEYS_PER_ROW).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(KEY_GAP.dp)) {
                row.forEach { digit ->
                    Button(
                        onClick = { onDigit(digit) },
                        enabled = enabled,
                        modifier = Modifier.size(KEY_SIZE.dp),
                        contentPadding = ButtonDefaults.TextButtonContentPadding,
                    ) {
                        Text(text = "$digit", style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }
    }
}

/** The phone keypad order: 1 to 9, then 0. */
private val KEYS = (1..LAST_DIGIT).toList() + 0
private const val LAST_DIGIT = 9
private const val KEYS_PER_ROW = 5
private const val KEY_SIZE = 52
private const val KEY_GAP = 6
private const val LIT_HEIGHT = 72
