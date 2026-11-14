package io.github.notoriouzz.fallback.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.notoriouzz.fallback.R
import io.github.notoriouzz.fallback.ui.Categories
import io.github.notoriouzz.fallback.ui.CategoryMeta
import io.github.notoriouzz.fallback.ui.components.FallbackTopBar

@Composable
fun HomeScreen(
    onSearch: () -> Unit,
    onCategory: (String) -> Unit,
    onMyLocation: () -> Unit,
    onMetronome: () -> Unit,
    onFlashlight: () -> Unit,
    onAbout: () -> Unit,
    onSettings: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        FallbackTopBar(title = stringResource(R.string.app_name), onSettings = onSettings)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
        ) {
            Spacer(Modifier.height(8.dp))
            SearchField(onClick = onSearch)
            Spacer(Modifier.height(20.dp))
            SectionTitle(stringResource(R.string.quick_tools))
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                QuickToolTile(stringResource(R.string.my_location), Icons.Filled.MyLocation, Modifier.weight(1f), onMyLocation)
                QuickToolTile(stringResource(R.string.cpr_metronome), Icons.Filled.MonitorHeart, Modifier.weight(1f), onMetronome)
                QuickToolTile(stringResource(R.string.flashlight_sos), Icons.Filled.FlashlightOn, Modifier.weight(1f), onFlashlight)
            }
            Spacer(Modifier.height(24.dp))
            SectionTitle(stringResource(R.string.categories))
            Spacer(Modifier.height(12.dp))
            CategoriesGrid(onCategory)
            Spacer(Modifier.height(16.dp))
            TextButton(onClick = onAbout, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.about_sources))
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun SearchField(onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
    ) {
        Row(
            Modifier.padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Filled.Search,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.width(12.dp))
            Text(
                text = stringResource(R.string.search_hint),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, style = MaterialTheme.typography.titleLarge)
}

@Composable
private fun QuickToolTile(label: String, icon: ImageVector, modifier: Modifier, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = modifier) {
        Column(
            Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
            Spacer(Modifier.height(8.dp))
            Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
private fun CategoriesGrid(onCategory: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Categories.chunked(2).forEach { rowItems ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                rowItems.forEach { meta ->
                    CategoryTile(meta, Modifier.weight(1f), onCategory)
                }
                if (rowItems.size == 1) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun CategoryTile(meta: CategoryMeta, modifier: Modifier, onClick: (String) -> Unit) {
    Card(onClick = { onClick(meta.id) }, modifier = modifier) {
        Column(Modifier.padding(16.dp)) {
            Icon(meta.icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
            Spacer(Modifier.height(8.dp))
            Text(stringResource(meta.titleRes), style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(4.dp))
            Text(
                stringResource(meta.subtitleRes),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

