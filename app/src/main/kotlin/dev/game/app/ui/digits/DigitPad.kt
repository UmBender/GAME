package dev.game.app.ui.digits

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.game.app.R

/**
 * The common digit entry (T25): one button for each of `1..[digits]`, a
 * "Notas" toggle that makes a digit call [onNote] instead of [onDigit],
 * and an erase button.
 */
@Composable
fun DigitPad(
    digits: Int,
    onDigit: (Int) -> Unit,
    onNote: (Int) -> Unit,
    onErase: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var noting by rememberSaveable { mutableStateOf(false) }
    // Many digits take two rows, so every button stays wide enough to tap.
    val perRow = if (digits > MAX_IN_ONE_ROW) (digits + 1) / 2 else digits
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        List(digits) { it + 1 }.chunked(perRow).forEach { row ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                row.forEach { digit ->
                    DigitButton(digit, Modifier.weight(1f)) { if (noting) onNote(digit) else onDigit(digit) }
                }
                repeat(perRow - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FilterChip(
                selected = noting,
                onClick = { noting = !noting },
                label = { Text(stringResource(R.string.digit_pad_notes)) },
            )
            OutlinedButton(onClick = onErase) {
                Text(stringResource(R.string.digit_pad_erase))
            }
        }
    }
}

@Composable
private fun DigitButton(
    digit: Int,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    val description = stringResource(R.string.digit_pad_digit, digit)
    FilledTonalButton(
        onClick = onClick,
        modifier = modifier.semantics { contentDescription = description },
        contentPadding = PaddingValues(0.dp),
    ) {
        Text(text = digit.toString(), style = MaterialTheme.typography.titleLarge)
    }
}

private const val MAX_IN_ONE_ROW = 5
