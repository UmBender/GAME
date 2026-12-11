package dev.game.app.ui.games.binary

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import dev.game.app.R
import dev.game.app.ui.match.LocalMatchClock
import dev.game.app.ui.match.PlayableGame
import dev.game.core.games.binary.BinaryAction
import dev.game.core.games.binary.BinaryBlitzGame
import dev.game.core.games.binary.BinaryParams
import dev.game.core.games.binary.BinaryState

/** The binary blitz and its screen. */
val binaryBlitzPlayable: PlayableGame<BinaryParams, BinaryState, BinaryAction> =
    PlayableGame(
        BinaryBlitzGame(),
        icon = R.drawable.ic_game_binary_blitz,
    ) { state, onAction -> BinaryScreen(state, onAction) }

/**
 * Time left, right answers and target, the question, the answer typed so
 * far and a keypad for the answer base. A right answer is taken without
 * enter; the round ends by itself when time runs out (ADR-T15-1).
 */
@Composable
fun BinaryScreen(
    state: BinaryState,
    onAction: (BinaryAction) -> Unit,
) {
    val clock = LocalMatchClock.current
    val startedAt = remember(state.level, state.seed) { clock.nowMillis() }
    val elapsed = { clock.nowMillis() - startedAt }
    val act by rememberUpdatedState(onAction)
    var secondsLeft by remember(startedAt) { mutableLongStateOf(secondsLeftAt(elapsed(), state.roundMillis)) }

    // Follows the clock frame by frame while the round runs, then ends it.
    LaunchedEffect(startedAt) {
        var now = elapsed()
        while (now < state.roundMillis) {
            now = withFrameNanos { elapsed() }
            secondsLeft = secondsLeftAt(now, state.roundMillis)
        }
        act(BinaryAction.Tick(now))
    }

    Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(text = stringResource(R.string.binary_time, formatSeconds(secondsLeft)))
            Text(text = stringResource(R.string.binary_score, state.correct, state.target))
        }
        Text(text = promptText(state.question), style = MaterialTheme.typography.bodyMedium)
        Text(
            text = questionText(state.question),
            style = MaterialTheme.typography.headlineSmall.copy(fontFamily = FontFamily.Monospace),
        )
        Text(
            text = stringResource(R.string.binary_typed, state.typed.ifEmpty { "_" }),
            style = MaterialTheme.typography.titleLarge.copy(fontFamily = FontFamily.Monospace),
        )
        Keypad(keys = keysFor(state.question.answerBase)) { key ->
            act(BinaryAction.Type(state.typed + key, elapsed()))
        }
        OutlinedButton(
            onClick = { act(BinaryAction.Type(state.typed.dropLast(1), elapsed())) },
            enabled = state.typed.isNotEmpty(),
        ) {
            Text(stringResource(R.string.binary_erase))
        }
    }
}

/** One key per digit, [KEYS_PER_ROW] per row (four rows of four for hexadecimal). */
@Composable
private fun Keypad(
    keys: List<Char>,
    onKey: (Char) -> Unit,
) {
    val perRow = if (keys.size > DECIMAL_KEYS) HEX_KEYS_PER_ROW else KEYS_PER_ROW
    Column(verticalArrangement = Arrangement.spacedBy(KEY_GAP.dp)) {
        keys.chunked(perRow).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(KEY_GAP.dp)) {
                row.forEach { key ->
                    Button(
                        onClick = { onKey(key) },
                        modifier = Modifier.size(KEY_SIZE.dp),
                        contentPadding = ButtonDefaults.TextButtonContentPadding,
                    ) {
                        Text(text = key.toString(), style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }
    }
}

private const val KEYS_PER_ROW = 5
private const val HEX_KEYS_PER_ROW = 4
private const val DECIMAL_KEYS = 10
private const val KEY_SIZE = 52
private const val KEY_GAP = 6
