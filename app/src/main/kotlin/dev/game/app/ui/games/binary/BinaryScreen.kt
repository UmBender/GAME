package dev.game.app.ui.games.binary

import androidx.compose.runtime.Composable
import dev.game.app.ui.match.PlayableGame
import dev.game.core.games.binary.BinaryAction
import dev.game.core.games.binary.BinaryBlitzGame
import dev.game.core.games.binary.BinaryParams
import dev.game.core.games.binary.BinaryState

/** The binary blitz and its screen. */
val binaryBlitzPlayable: PlayableGame<BinaryParams, BinaryState, BinaryAction> =
    PlayableGame(BinaryBlitzGame()) { state, onAction -> BinaryScreen(state, onAction) }

/**
 * Time left, right answers and target, the question, the answer typed so
 * far and a keypad for the answer base. A right answer is taken without
 * enter; the round ends by itself when time runs out (ADR-T15-1).
 */
@Composable
fun BinaryScreen(
    state: BinaryState,
    onAction: (BinaryAction) -> Unit,
): Unit = TODO()
