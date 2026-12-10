package dev.game.app.ui.games.pairs

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import dev.game.app.R

/** A card: the plain back when [symbol] is null, else its shape on a white face. */
@Composable
internal fun PairsCard(symbol: Int?) {
    val description =
        if (symbol == null) {
            stringResource(R.string.pairs_face_down)
        } else {
            stringArrayResource(R.array.pairs_symbols)[symbol]
        }
    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(CARD_CORNER.dp))
                .background(if (symbol == null) MaterialTheme.colorScheme.primary else Color.White)
                .semantics { stateDescription = description },
    ) {
        if (symbol != null) {
            val shape = Shape.entries[symbol % Shape.entries.size]
            // The color shifts with each round of shapes, so no shape and color repeat.
            val round = symbol / Shape.entries.size + symbol % Shape.entries.size
            val color = Drawing.COLORS[round % Drawing.COLORS.size]
            Canvas(modifier = Modifier.fillMaxSize().padding(SYMBOL_PADDING.dp)) { drawSymbol(shape, color) }
        }
    }
}

/** The shapes, in symbol order. */
private enum class Shape { CIRCLE, SQUARE, TRIANGLE, DIAMOND, STAR, CROSS }

private fun DrawScope.drawSymbol(
    shape: Shape,
    color: Color,
) {
    when (shape) {
        Shape.CIRCLE -> {
            drawCircle(color)
        }

        Shape.SQUARE -> {
            drawRect(
                color = color,
                topLeft = Offset(size.width * SQUARE_INSET, size.height * SQUARE_INSET),
                size = Size(size.width * (1 - 2 * SQUARE_INSET), size.height * (1 - 2 * SQUARE_INSET)),
            )
        }

        Shape.TRIANGLE -> {
            drawPath(polygon(Drawing.TRIANGLE_POINTS), color)
        }

        Shape.DIAMOND -> {
            drawPath(polygon(Drawing.DIAMOND_POINTS), color)
        }

        Shape.STAR -> {
            drawPath(polygon(Drawing.STAR_POINTS), color)
        }

        Shape.CROSS -> {
            drawPath(polygon(Drawing.CROSS_POINTS), color)
        }
    }
}

/** A closed path over [points], given as fractions of the canvas. */
private fun DrawScope.polygon(points: List<Pair<Float, Float>>): Path =
    Path().apply {
        points.forEachIndexed { index, (x, y) ->
            if (index == 0) {
                moveTo(x * size.width, y * size.height)
            } else {
                lineTo(x * size.width, y * size.height)
            }
        }
        close()
    }

/** Colors and outline corners: drawing data, where a name per number would say nothing. */
@Suppress("MagicNumber")
private object Drawing {
    /** Blue, orange and green, all strong on the white face. */
    val COLORS = listOf(Color(0xFF1565C0), Color(0xFFE65100), Color(0xFF2E7D32))

    val TRIANGLE_POINTS = listOf(0.5f to 0.02f, 0.98f to 0.9f, 0.02f to 0.9f)
    val DIAMOND_POINTS = listOf(0.5f to 0f, 0.85f to 0.5f, 0.5f to 1f, 0.15f to 0.5f)
    val STAR_POINTS =
        listOf(
            0.5f to 0f,
            0.62f to 0.35f,
            1f to 0.36f,
            0.7f to 0.59f,
            0.81f to 0.95f,
            0.5f to 0.74f,
            0.19f to 0.95f,
            0.3f to 0.59f,
            0f to 0.36f,
            0.38f to 0.35f,
        )
    val CROSS_POINTS =
        listOf(
            0.34f to 0f,
            0.66f to 0f,
            0.66f to 0.34f,
            1f to 0.34f,
            1f to 0.66f,
            0.66f to 0.66f,
            0.66f to 1f,
            0.34f to 1f,
            0.34f to 0.66f,
            0f to 0.66f,
            0f to 0.34f,
            0.34f to 0.34f,
        )
}

private const val SQUARE_INSET = 0.08f
private const val CARD_CORNER = 6
private const val SYMBOL_PADDING = 6
