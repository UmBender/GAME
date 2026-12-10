package dev.game.app.ui.icon

import androidx.annotation.DrawableRes
import androidx.compose.ui.test.SemanticsMatcher

/** Matches the [GameIcon] that draws [icon]. */
fun hasGameIcon(
    @DrawableRes icon: Int,
): SemanticsMatcher = SemanticsMatcher.expectValue(GameIconKey, icon)
