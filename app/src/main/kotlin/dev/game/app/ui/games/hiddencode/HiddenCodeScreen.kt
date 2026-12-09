package dev.game.app.ui.games.hiddencode

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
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
    var entry by remember { mutableStateOf(emptyList<Int>()) }

    Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(text = rulesText(rules), style = MaterialTheme.typography.bodyMedium)
        Text(
            text = stringResource(R.string.hidden_code_left, state.guessesLeft),
            style = MaterialTheme.typography.bodyLarge,
        )
        LastGuessPanel(state.last)
        Text(text = entryText(entry, rules.length), style = codeStyle())
        Keypad(alphabet = rules.alphabet, enabled = entry.size < rules.length) { entry = entry + it }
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
        rules.length,
        rules.alphabet,
        stringResource(if (rules.repeats) R.string.hidden_code_repeats else R.string.hidden_code_no_repeats),
    )

/** The last guess and its feedback, or a note that there is none yet; never older guesses. */
@Composable
private fun LastGuessPanel(last: LastGuess?) {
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
            Text(text = coloredCode(last.symbols), style = codeStyle())
        }
        Text(stringResource(R.string.hidden_code_feedback, last.feedback.exact, last.feedback.misplaced))
    }
}

/** One colored key per symbol, five per row. */
@Composable
private fun Keypad(
    alphabet: Int,
    enabled: Boolean,
    onSymbol: (Int) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(KEY_GAP.dp)) {
        (0 until alphabet).chunked(KEYS_PER_ROW).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(KEY_GAP.dp)) {
                row.forEach { symbol ->
                    val color = symbolColor(symbol)
                    Button(
                        onClick = { onSymbol(symbol) },
                        enabled = enabled,
                        modifier = Modifier.size(KEY_SIZE.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = color, contentColor = onColor(color)),
                        contentPadding = ButtonDefaults.TextButtonContentPadding,
                    ) {
                        Text(text = symbolLabel(symbol), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun codeStyle() = MaterialTheme.typography.titleLarge.copy(fontFamily = FontFamily.Monospace)

/** The code being typed: its symbols, then `_` for each empty place, as in "1 2 _". */
private fun entryText(
    entry: List<Int>,
    length: Int,
): AnnotatedString =
    buildAnnotatedString {
        (0 until length).forEach { index ->
            if (index > 0) append(' ')
            val symbol = entry.getOrNull(index)
            if (symbol == null) append('_') else appendSymbol(symbol)
        }
    }

/** A code as colored digits separated by spaces, as in "3 1 4". */
private fun coloredCode(symbols: List<Int>): AnnotatedString =
    buildAnnotatedString {
        symbols.forEachIndexed { index, symbol ->
            if (index > 0) append(' ')
            appendSymbol(symbol)
        }
    }

private fun AnnotatedString.Builder.appendSymbol(symbol: Int) {
    val color = symbolColor(symbol)
    withStyle(SpanStyle(color = onColor(color), background = color)) { append(symbolLabel(symbol)) }
}

/** A code as plain digits separated by spaces, as in "3 1 4". */
internal fun codeText(symbols: List<Int>): String = symbols.joinToString(" ", transform = ::symbolLabel)

/** Symbol `s` shows as the digit `(s + 1) % 10`: 1 to 9, then 0, as on a phone keypad. */
internal fun symbolLabel(symbol: Int): String = "${(symbol + 1) % DIGITS}"

private fun symbolColor(symbol: Int): Color = SYMBOL_COLORS[symbol]

private fun onColor(background: Color): Color = if (background.luminance() > LIGHT) Color.Black else Color.White

private const val DIGITS = 10
private const val KEYS_PER_ROW = 5
private const val KEY_SIZE = 48
private const val KEY_GAP = 6
private const val LIGHT = 0.4f

/** One color per symbol, so the keys and the codes read at a glance. */
private val SYMBOL_COLORS =
    listOf(
        Color(0xFFE53935),
        Color(0xFFFB8C00),
        Color(0xFFFDD835),
        Color(0xFF43A047),
        Color(0xFF00ACC1),
        Color(0xFF1E88E5),
        Color(0xFF8E24AA),
        Color(0xFFD81B60),
        Color(0xFF6D4C41),
        Color(0xFF546E7A),
    )
