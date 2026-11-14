package io.github.notoriouzz.fallback.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import io.github.notoriouzz.fallback.content.Source

/**
 * Renders source organisation names with tappable URLs. The URL opens in an
 * external browser (ACTION_VIEW) — the app itself never touches the network.
 */
@Composable
fun SourceList(sources: List<Source>, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        sources.forEach { source ->
            Column {
                Text("• ${source.name}", style = MaterialTheme.typography.bodyLarge)
                Text(
                    text = source.url,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .padding(start = 12.dp, top = 2.dp)
                        .clickable {
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(source.url)))
                            }
                        }
                )
            }
        }
    }
}
