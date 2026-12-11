package dev.game.app.ui.games.twentyfour

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import dev.game.app.R
import dev.game.app.ui.match.LocalMatchClock
import dev.game.app.ui.match.PlayableGame
import dev.game.core.games.twentyfour.Combination
import dev.game.core.games.twentyfour.Fraction
import dev.game.core.games.twentyfour.Operator
import dev.game.core.games.twentyfour.TwentyFourAction
import dev.game.core.games.twentyfour.TwentyFourGame
import dev.game.core.games.twentyfour.TwentyFourParams
import dev.game.core.games.twentyfour.TwentyFourSolver
import dev.game.core.games.twentyfour.TwentyFourState

/** The 24 game and its screen; the result screen shows a solution of every round. */
val twentyFourPlayable: PlayableGame<TwentyFourParams, TwentyFourState, TwentyFourAction> =
    PlayableGame(
        TwentyFourGame(),
        icon = R.drawable.ic_game_twenty_four,
        reveal = { params -> twentyFourSolutions(params) },
    ) { state, onAction -> TwentyFourScreen(state, onAction) }

/**
 * The round counter, the cards in a row, the four operators and the undo,
 * restart, skip and give-up buttons. A card, an operator and another card
 * make a move.
 */
@Composable
fun TwentyFourScreen(
    state: TwentyFourState,
    onAction: (TwentyFourAction) -> Unit,
) {
    val clock = LocalMatchClock.current
    val startedAt = remember(state.level, state.seed) { clock.nowMillis() }
    val elapsed = { clock.nowMillis() - startedAt }
    var first by remember(state.round, state.cards) { mutableStateOf<Int?>(null) }
    var operator by remember(state.round, state.cards) { mutableStateOf<Operator?>(null) }

    fun tap(index: Int) {
        val chosen = first
        val joining = operator
        if (chosen != null && chosen != index && joining != null) {
            onAction(TwentyFourAction.Combine(Combination(chosen, joining, index), elapsed()))
            first = null
        } else {
            first = index.takeIf { it != chosen }
        }
        operator = null
    }

    Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(GAP.dp),
    ) {
        Text(
            text =
                stringResource(
                    R.string.twenty_four_round,
                    minOf(state.round + 1, state.rounds),
                    state.rounds,
                ),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(CARD_GAP.dp)) {
            state.cards.forEachIndexed { index, card ->
                Card(index, card, isSelected = index == first, isWrong = state.wrong) { tap(index) }
            }
        }
        Operators(chosen = operator, enabled = first != null) { operator = it }
        Row(horizontalArrangement = Arrangement.spacedBy(GAP.dp)) {
            Action(R.string.twenty_four_undo) { onAction(TwentyFourAction.Undo) }
            Action(R.string.twenty_four_restart) { onAction(TwentyFourAction.Restart) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(GAP.dp)) {
            Action(R.string.twenty_four_skip) { onAction(TwentyFourAction.Skip(elapsed())) }
            Action(R.string.twenty_four_give_up) { onAction(TwentyFourAction.GiveUp) }
        }
    }
}

@Composable
private fun Card(
    index: Int,
    value: Fraction,
    isSelected: Boolean,
    isWrong: Boolean,
    onClick: () -> Unit,
) {
    val description = stringResource(R.string.twenty_four_card, index + 1)
    val wrong = stringResource(R.string.twenty_four_wrong)
    val colors = MaterialTheme.colorScheme
    OutlinedButton(
        onClick = onClick,
        modifier =
            Modifier.size(width = CARD_WIDTH.dp, height = CARD_HEIGHT.dp).semantics {
                contentDescription = description
                selected = isSelected
                if (isWrong) stateDescription = wrong
            },
        shape = MaterialTheme.shapes.medium,
        colors =
            when {
                isWrong -> {
                    ButtonDefaults.outlinedButtonColors(
                        containerColor = colors.errorContainer,
                        contentColor = colors.onErrorContainer,
                    )
                }

                isSelected -> {
                    ButtonDefaults.outlinedButtonColors(
                        containerColor = colors.primary,
                        contentColor = colors.onPrimary,
                    )
                }

                else -> {
                    ButtonDefaults.outlinedButtonColors()
                }
            },
        contentPadding = PaddingValues(0.dp),
    ) {
        Text(text = value.toString(), style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
private fun Operators(
    chosen: Operator?,
    enabled: Boolean,
    onChoose: (Operator) -> Unit,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(CARD_GAP.dp)) {
        Operator.entries.forEach { operator ->
            val modifier = Modifier.size(CARD_WIDTH.dp, KEY_HEIGHT.dp).semantics { selected = operator == chosen }
            val label: @Composable RowScope.() -> Unit = {
                Text(text = operator.symbol, style = MaterialTheme.typography.titleLarge)
            }
            if (operator == chosen) {
                Button(onClick = { onChoose(operator) }, modifier = modifier, content = label)
            } else {
                FilledTonalButton(
                    onClick = { onChoose(operator) },
                    modifier = modifier,
                    enabled = enabled,
                    content = label,
                )
            }
        }
    }
}

@Composable
private fun Action(
    @StringRes label: Int,
    onClick: () -> Unit,
) {
    OutlinedButton(onClick = onClick) { Text(stringResource(label)) }
}

@Composable
private fun twentyFourSolutions(params: TwentyFourParams): String {
    val solutions =
        remember(params) {
            List(params.rounds) { round ->
                val numbers = TwentyFourGame.roundAt(params.level, params.seed, round)
                val steps = checkNotNull(TwentyFourSolver.solve(numbers)) { "no solution for $numbers" }
                TwentyFourSolver.expression(numbers, steps)
            }
        }
    val lines =
        solutions.mapIndexed {
            i,
            solution,
            ->
            stringResource(R.string.twenty_four_reveal_line, i + 1, solution)
        }
    return stringResource(R.string.twenty_four_reveal, lines.joinToString("\n"))
}

private const val GAP = 12
private const val CARD_GAP = 8
private const val CARD_WIDTH = 68
private const val CARD_HEIGHT = 88
private const val KEY_HEIGHT = 56
