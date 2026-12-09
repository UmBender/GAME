package dev.game.app.ui.home

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.game.core.game.GameInfo
import dev.game.core.game.GameRegistry

/** Home screen: the app title and the games of [registry], grouped by category. */
@Composable
fun HomeScreen(
    registry: GameRegistry,
    modifier: Modifier = Modifier,
    onGameClick: (GameInfo) -> Unit = {},
): Unit = TODO()
