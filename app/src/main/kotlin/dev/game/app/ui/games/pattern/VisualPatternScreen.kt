package dev.game.app.ui.games.pattern

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import dev.game.app.R
import dev.game.app.ui.flash.FlashHost
import dev.game.app.ui.grid.GridBoard
import dev.game.app.ui.match.LocalMatchClock
import dev.game.app.ui.match.PlayableGame
import dev.game.core.flash.Exposure
import dev.game.core.flash.FlashConfig
import dev.game.core.flash.FlashPhase
import dev.game.core.flash.FlashPhases
import dev.game.core.games.pattern.VisualPatternAction
import dev.game.core.games.pattern.VisualPatternGame
import dev.game.core.games.pattern.VisualPatternParams
import dev.game.core.games.pattern.VisualPatternState
import dev.game.core.grid.Cell
import dev.game.core.grid.Grid

/** Visual pattern and its screen. */
val visualPatternPlayable: PlayableGame<VisualPatternParams, VisualPatternState, VisualPatternAction> =
    PlayableGame(VisualPatternGame(), icon = R.drawable.ic_game_pattern) { state, onAction ->
        VisualPatternScreen(state, onAction)
    }

/**
 * The pattern while memorizing; then the board to paint and "Pronto"; after
 * a wrong answer, the right cells over the painted ones and "Continuar".
 */
@Composable
fun VisualPatternScreen(
    state: VisualPatternState,
    onAction: (VisualPatternAction) -> Unit,
) {
    val clock = LocalMatchClock.current
    val phases =
        remember(state.pattern) {
            FlashPhases(FlashConfig(Exposure.Whole(state.exposureMillis)), clock)
        }

    FlashHost(phases) { phase, _ ->
        val memorizing = phase is FlashPhase.Memorize
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Controls(state, memorizing, onAction)
            GridBoard(
                grid = Grid.of(state.side, state.side) { lookAt(state, it, memorizing) },
                onTap = { onAction(VisualPatternAction.Toggle(it)) },
                modifier = Modifier.fillMaxWidth(),
                enabled = !memorizing && !state.confirmed,
            ) { _, look -> PatternCell(look) }
        }
    }
}

/** "Pronto" while painting; the error count and "Continuar" in the review. */
@Composable
private fun Controls(
    state: VisualPatternState,
    memorizing: Boolean,
    onAction: (VisualPatternAction) -> Unit,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (state.confirmed) {
            Text(
                text = stringResource(R.string.pattern_errors, state.errors),
                style = MaterialTheme.typography.titleMedium,
            )
            Button(onClick = { onAction(VisualPatternAction.Finish) }) {
                Text(stringResource(R.string.pattern_continue))
            }
        } else {
            Button(onClick = { onAction(VisualPatternAction.Confirm) }, enabled = !memorizing) {
                Text(stringResource(R.string.pattern_done))
            }
        }
    }
}

/** How a cell looks; the review adds a [mark] so it does not rely on color alone. */
private enum class CellLook(
    @param:StringRes val description: Int,
    val mark: String = "",
) {
    PAINTED(R.string.pattern_painted),
    EMPTY(R.string.pattern_empty),
    HIT(R.string.pattern_hit, "✓"),
    MISSED(R.string.pattern_missed, "○"),
    EXTRA(R.string.pattern_extra, "✕"),
}

private fun lookAt(
    state: VisualPatternState,
    cell: Cell,
    memorizing: Boolean,
): CellLook {
    val right = cell in state.pattern
    val painted = cell in state.painted
    return when {
        memorizing -> if (right) CellLook.PAINTED else CellLook.EMPTY
        !state.confirmed -> if (painted) CellLook.PAINTED else CellLook.EMPTY
        right && painted -> CellLook.HIT
        right -> CellLook.MISSED
        painted -> CellLook.EXTRA
        else -> CellLook.EMPTY
    }
}

@Composable
private fun PatternCell(look: CellLook) {
    val colors = MaterialTheme.colorScheme
    val (fill, ink) =
        when (look) {
            CellLook.PAINTED, CellLook.HIT -> colors.primary to colors.onPrimary
            CellLook.EXTRA -> colors.error to colors.onError
            CellLook.EMPTY, CellLook.MISSED -> colors.surfaceVariant to colors.primary
        }
    val outline = if (look == CellLook.MISSED) colors.primary else Color.Transparent
    val description = stringResource(look.description)
    val shape = RoundedCornerShape(CELL_CORNER.dp)
    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .clip(shape)
                .background(fill)
                .border(OUTLINE_WIDTH.dp, outline, shape)
                .semantics { stateDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Text(text = look.mark, color = ink, style = MaterialTheme.typography.titleMedium)
    }
}

private const val CELL_CORNER = 6
private const val OUTLINE_WIDTH = 3
