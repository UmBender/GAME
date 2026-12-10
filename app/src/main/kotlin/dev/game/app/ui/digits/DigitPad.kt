package dev.game.app.ui.digits

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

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
): Unit = TODO()
