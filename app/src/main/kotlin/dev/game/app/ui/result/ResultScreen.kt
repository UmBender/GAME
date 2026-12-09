package dev.game.app.ui.result

import androidx.compose.runtime.Composable
import dev.game.core.game.MatchRecord

/** The outcome of a finished match, with buttons to play again or go back home. */
@Composable
fun ResultScreen(
    record: MatchRecord,
    gameName: String,
    onAgain: () -> Unit,
    onBack: () -> Unit,
): Unit = TODO()
