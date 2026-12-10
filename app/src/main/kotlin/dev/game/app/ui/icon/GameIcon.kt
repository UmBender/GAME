package dev.game.app.ui.icon

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsPropertyKey
import androidx.compose.ui.semantics.SemanticsPropertyReceiver
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** The drawable a [GameIcon] draws, for tests to tell the icons apart (ADR-T21-1). */
val GameIconKey = SemanticsPropertyKey<Int>("GameIcon")

/** Sets [GameIconKey]. */
var SemanticsPropertyReceiver.gameIcon by GameIconKey

/** Default size of a [GameIcon]. */
val GameIconSize: Dp = 40.dp

/**
 * The icon of a game (ADR-T21-1): the vector [icon], at [size]. It is
 * decorative: the game name always sits beside it.
 */
@Composable
fun GameIcon(
    @DrawableRes icon: Int,
    modifier: Modifier = Modifier,
    size: Dp = GameIconSize,
) {
    TODO("T21 behaviour: draw $icon at $size with $modifier")
}
