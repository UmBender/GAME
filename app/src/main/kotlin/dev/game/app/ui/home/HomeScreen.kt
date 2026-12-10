package dev.game.app.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.game.app.R
import dev.game.app.ui.icon.GameIcon
import dev.game.core.game.Category
import dev.game.core.game.FakeGame
import dev.game.core.game.GameInfo
import dev.game.core.game.GameRegistry
import dev.game.core.progress.GameProgress

/**
 * Home screen: the app title and the games of [registry], grouped by
 * category, each with the icon [iconOf] gives for its id (ADR-T21-1).
 */
@Composable
fun HomeScreen(
    registry: GameRegistry,
    modifier: Modifier = Modifier,
    progressOf: (gameId: String) -> GameProgress = { GameProgress() },
    iconOf: (gameId: String) -> Int? = { null },
    onGameClick: (GameInfo) -> Unit = {},
) {
    val groups = registry.byCategory()
    Surface(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.safeDrawingPadding().padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineLarge,
                    modifier = Modifier.padding(top = 24.dp),
                )
            }
            if (groups.isEmpty()) {
                item {
                    Text(
                        text = stringResource(R.string.home_empty),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
            }
            groups.forEach { (category, games) ->
                item(key = category) {
                    Text(
                        text = stringResource(category.label),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(top = 12.dp),
                    )
                }
                items(games, key = { it.id }) { info ->
                    GameCard(info, progressOf(info.id), iconOf(info.id), onClick = { onGameClick(info) })
                }
            }
        }
    }
}

@Composable
private fun GameCard(
    info: GameInfo,
    progress: GameProgress,
    @DrawableRes icon: Int?,
    onClick: () -> Unit,
) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (icon != null) GameIcon(icon)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(text = info.name, style = MaterialTheme.typography.bodyLarge)
                Text(
                    text = stringResource(R.string.home_progress, progress.level, progress.best),
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }
}

private val Category.label: Int
    get() =
        when (this) {
            Category.MEMORY -> R.string.category_memory
            Category.LOGIC -> R.string.category_logic
        }

@Preview
@Composable
private fun HomeScreenPreview() {
    val registry =
        GameRegistry(
            listOf(
                FakeGame(GameInfo("span", "Span de dígitos", Category.MEMORY, maxLevel = 1)),
                FakeGame(),
            ),
        )
    MaterialTheme { HomeScreen(registry) }
}
