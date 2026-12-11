package dev.game.app.ui.games.trios

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.game.app.R
import dev.game.app.ui.match.LocalMatchClock
import dev.game.app.ui.match.PlayableGame
import dev.game.core.games.trios.TrioCard
import dev.game.core.games.trios.TrioColor
import dev.game.core.games.trios.TrioFilling
import dev.game.core.games.trios.TrioShape
import dev.game.core.games.trios.TriosAction
import dev.game.core.games.trios.TriosGame
import dev.game.core.games.trios.TriosParams
import dev.game.core.games.trios.TriosState

/** The trios game and its screen. */
val triosPlayable: PlayableGame<TriosParams, TriosState, TriosAction> =
    PlayableGame(
        TriosGame(),
        icon = R.drawable.ic_game_trios,
    ) { state, onAction -> TriosScreen(state, onAction) }

/** Time left, trios found and target, the table in three columns and the give up button. */
@Composable
fun TriosScreen(
    state: TriosState,
    onAction: (TriosAction) -> Unit,
) {
    val clock = LocalMatchClock.current
    val startedAt = remember(state.level, state.seed) { clock.nowMillis() }
    val elapsed = { clock.nowMillis() - startedAt }
    val act by rememberUpdatedState(onAction)
    var now by remember(startedAt) { mutableLongStateOf(elapsed()) }

    // Follows the clock frame by frame while the round runs, then ends it (ADR-T15-1).
    LaunchedEffect(startedAt) {
        while (now < state.roundMillis) {
            now = withFrameNanos { elapsed() }
        }
        act(TriosAction.Tick(now))
    }

    // Whole seconds left, rounded up: "0:00" only when the time is over.
    val seconds = ((state.roundMillis - now).coerceAtLeast(0) + SECOND_MILLIS - 1) / SECOND_MILLIS
    Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = stringResource(R.string.trios_found, state.found, state.target),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = stringResource(R.string.trios_time, seconds / MINUTE_SECONDS, seconds % MINUTE_SECONDS),
                style = MaterialTheme.typography.titleMedium,
            )
        }
        state.deal.table.withIndex().chunked(COLUMNS).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { (index, card) ->
                    CardTile(
                        card = card,
                        selected = index in state.selected,
                        modifier = Modifier.weight(1f).aspectRatio(CARD_RATIO),
                    ) { act(TriosAction.Pick(index, elapsed())) }
                }
            }
        }
        OutlinedButton(onClick = { act(TriosAction.GiveUp(elapsed())) }) {
            Text(stringResource(R.string.trios_give_up))
        }
    }
}

/** A white card with its symbols side by side; a thick border and a tint mark it as [selected]. */
@Composable
private fun CardTile(
    card: TrioCard,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val description = cardDescription(card)
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(CARD_CORNER.dp)
    Canvas(
        modifier =
            modifier
                .clip(shape)
                .background(if (selected) Color(SELECTED_BACKGROUND_ARGB) else Color.White)
                .border(
                    width = if (selected) SELECTED_BORDER.dp else BORDER.dp,
                    color = if (selected) colors.primary else colors.outline,
                    shape = shape,
                ).selectable(selected = selected, onClick = onClick)
                .semantics { contentDescription = description }
                .fillMaxSize(),
    ) {
        val side = minOf(size.width * SYMBOL_WIDTH, size.height * SYMBOL_HEIGHT)
        val gap = side * SYMBOL_GAP
        val start = (size.width - card.count * side - (card.count - 1) * gap) / 2
        repeat(card.count) { index ->
            val topLeft = Offset(start + index * (side + gap), (size.height - side) / 2)
            drawSymbol(card, Rect(topLeft, Size(side, side)))
        }
    }
}

private fun DrawScope.drawSymbol(
    card: TrioCard,
    bounds: Rect,
) {
    val color =
        when (card.color) {
            TrioColor.BLUE -> Color(BLUE_ARGB)
            TrioColor.ORANGE -> Color(ORANGE_ARGB)
            TrioColor.BLACK -> Color(BLACK_ARGB)
        }
    val path =
        Path().apply {
            when (card.shape) {
                TrioShape.CIRCLE -> {
                    addOval(bounds)
                }

                TrioShape.SQUARE -> {
                    addRect(bounds)
                }

                TrioShape.TRIANGLE -> {
                    moveTo(bounds.center.x, bounds.top)
                    lineTo(bounds.right, bounds.bottom)
                    lineTo(bounds.left, bounds.bottom)
                    close()
                }
            }
        }
    val line = STROKE.dp.toPx()
    when (card.filling) {
        TrioFilling.SOLID -> {
            drawPath(path, color)
        }

        TrioFilling.STRIPED -> {
            clipPath(path) {
                var y = bounds.top + line
                while (y < bounds.bottom) {
                    drawLine(color, Offset(bounds.left, y), Offset(bounds.right, y), line)
                    y += line * 2
                }
            }
            drawPath(path, color, style = Stroke(line))
        }

        TrioFilling.OUTLINE -> {
            drawPath(path, color, style = Stroke(line))
        }
    }
}

private const val BLUE_ARGB = 0xFF0057B8
private const val ORANGE_ARGB = 0xFFE06C00
private const val BLACK_ARGB = 0xFF111111
private const val SELECTED_BACKGROUND_ARGB = 0xFFD6E4FF

private const val COLUMNS = 3
private const val CARD_RATIO = 1.4f
private const val CARD_CORNER = 10
private const val BORDER = 1
private const val SELECTED_BORDER = 4
private const val SYMBOL_WIDTH = 0.26f
private const val SYMBOL_HEIGHT = 0.6f
private const val SYMBOL_GAP = 0.2f
private const val STROKE = 2
private const val SECOND_MILLIS = 1_000L
private const val MINUTE_SECONDS = 60L
