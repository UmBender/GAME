package dev.game.app.ui.games.hiddencode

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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.game.app.R
import dev.game.app.ui.match.PlayableGame
import dev.game.core.games.hiddencode.CodeRules
import dev.game.core.games.hiddencode.HiddenCodeGame
import dev.game.core.games.hiddencode.HiddenCodeGuess
import dev.game.core.games.hiddencode.HiddenCodeParams
import dev.game.core.games.hiddencode.HiddenCodeState
import dev.game.core.games.hiddencode.LastGuess

/** The hidden code game and its screen; the result reveals the secret (ADR-T10-1). */
val hiddenCodePlayable: PlayableGame<HiddenCodeParams, HiddenCodeState, HiddenCodeGuess> =
    PlayableGame(
        HiddenCodeGame(),
        icon = R.drawable.ic_game_hidden_code,
        reveal = { params -> stringResource(R.string.hidden_code_reveal, codeText(params.secret)) },
    ) { state, onAction -> HiddenCodeScreen(state, onAction) }

/**
 * The rules of the level, the guesses left, the last guess with its
 * feedback, the code being typed and a keypad of one colored key per
 * symbol. Earlier guesses are never drawn.
 */
@Composable
fun HiddenCodeScreen(
    state: HiddenCodeState,
    onGuess: (HiddenCodeGuess) -> Unit,
) {
    val rules = state.rules
    val palette = symbolPalette()
    var entry by remember { mutableStateOf(emptyList<Int>()) }

    // Scrolls only on screens shorter than a small phone.
    Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(text = rulesText(rules), style = MaterialTheme.typography.bodyMedium)
        Text(
            text = stringResource(R.string.hidden_code_left, state.guessesLeft),
            style = MaterialTheme.typography.bodyLarge,
        )
        LastGuessPanel(state.last, palette)
        Text(text = entryText(entry, rules.length, palette), style = codeStyle())
        Keypad(palette.take(rules.alphabet), enabled = entry.size < rules.length) { entry = entry + it }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = { entry = entry.dropLast(1) }, enabled = entry.isNotEmpty()) {
                Text(stringResource(R.string.hidden_code_erase))
            }
            Button(
                onClick = {
                    onGuess(HiddenCodeGuess(entry))
                    entry = emptyList()
                },
                enabled = entry.size == rules.length,
            ) {
                Text(stringResource(R.string.hidden_code_send))
            }
        }
    }
}

@Composable
private fun rulesText(rules: CodeRules): String =
    stringResource(
        R.string.hidden_code_rules,
        pluralStringResource(R.plurals.hidden_code_places, rules.length, rules.length),
        pluralStringResource(R.plurals.hidden_code_symbols, rules.alphabet, rules.alphabet),
        stringResource(if (rules.repeats) R.string.hidden_code_repeats else R.string.hidden_code_no_repeats),
    )

/** The last guess and its feedback, or a note that there is none yet; never older guesses. */
@Composable
private fun LastGuessPanel(
    last: LastGuess?,
    palette: List<Color>,
) {
    if (last == null) {
        Text(stringResource(R.string.hidden_code_none))
        return
    }
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text = stringResource(R.string.hidden_code_last), style = MaterialTheme.typography.labelLarge)
            Text(text = coloredCode(last.symbols, palette), style = codeStyle())
        }
        Text(stringResource(R.string.hidden_code_feedback, last.feedback.exact, last.feedback.misplaced))
    }
}

/** One key per color of [keys] (symbol `i` has `keys[i]`), five per row. */
@Composable
private fun Keypad(
    keys: List<Color>,
    enabled: Boolean,
    onSymbol: (Int) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(KEY_GAP.dp)) {
        keys.indices.chunked(KEYS_PER_ROW).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(KEY_GAP.dp)) {
                row.forEach { symbol ->
                    Button(
                        onClick = { onSymbol(symbol) },
                        enabled = enabled,
                        modifier = Modifier.size(KEY_SIZE.dp),
                        colors =
                            ButtonDefaults.buttonColors(
                                containerColor = keys[symbol],
                                contentColor = onColor(keys[symbol]),
                            ),
                        contentPadding = ButtonDefaults.TextButtonContentPadding,
                    ) {
                        Text(text = symbolLabel(symbol), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

private const val KEYS_PER_ROW = 5
private const val KEY_SIZE = 48
private const val KEY_GAP = 6
