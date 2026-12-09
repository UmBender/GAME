package dev.game.app.ui.games.hiddencode

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.withStyle
import dev.game.app.R

/** Symbol `s` shows as the digit `(s + 1) % 10`: 1 to 9, then 0, as on a phone keypad. */
internal fun symbolLabel(symbol: Int): String = "${(symbol + 1) % DIGITS}"

/** A code as plain digits separated by spaces, as in "3 1 4". */
internal fun codeText(symbols: List<Int>): String = symbols.joinToString(" ", transform = ::symbolLabel)

/** One color per symbol, from `colors.xml`, so the keys and the codes read at a glance. */
@Composable
internal fun symbolPalette(): List<Color> = SYMBOL_COLORS.map { colorResource(it) }

/** Black or white, whichever reads better on [background]. */
internal fun onColor(background: Color): Color = if (background.luminance() > LIGHT) Color.Black else Color.White

@Composable
internal fun codeStyle(): TextStyle = MaterialTheme.typography.titleLarge.copy(fontFamily = FontFamily.Monospace)

/** The code being typed: its symbols, then `_` for each empty place, as in "1 2 _". */
internal fun entryText(
    entry: List<Int>,
    length: Int,
    palette: List<Color>,
): AnnotatedString =
    buildAnnotatedString {
        for (index in 0 until length) {
            if (index > 0) append(' ')
            val symbol = entry.getOrNull(index)
            if (symbol == null) append('_') else appendSymbol(symbol, palette)
        }
    }

/** A code as colored digits separated by spaces, as in "3 1 4". */
internal fun coloredCode(
    symbols: List<Int>,
    palette: List<Color>,
): AnnotatedString =
    buildAnnotatedString {
        symbols.forEachIndexed { index, symbol ->
            if (index > 0) append(' ')
            appendSymbol(symbol, palette)
        }
    }

private fun AnnotatedString.Builder.appendSymbol(
    symbol: Int,
    palette: List<Color>,
) {
    val color = palette[symbol]
    withStyle(SpanStyle(color = onColor(color), background = color)) { append(symbolLabel(symbol)) }
}

private const val DIGITS = 10
private const val LIGHT = 0.4f

private val SYMBOL_COLORS =
    listOf(
        R.color.hidden_code_symbol_1,
        R.color.hidden_code_symbol_2,
        R.color.hidden_code_symbol_3,
        R.color.hidden_code_symbol_4,
        R.color.hidden_code_symbol_5,
        R.color.hidden_code_symbol_6,
        R.color.hidden_code_symbol_7,
        R.color.hidden_code_symbol_8,
        R.color.hidden_code_symbol_9,
        R.color.hidden_code_symbol_0,
    )
