package io.github.notoriouzz.fallback.ui.about

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.notoriouzz.fallback.FallbackApp
import io.github.notoriouzz.fallback.R
import io.github.notoriouzz.fallback.ui.components.FallbackTopBar
import io.github.notoriouzz.fallback.ui.components.SourceList

@Composable
fun AboutScreen(onBack: () -> Unit) {
    val container = (LocalContext.current.applicationContext as FallbackApp).container
    val context = LocalContext.current
    val versionName = remember {
        runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull() ?: ""
    }
    val sources = remember {
        val repo = container.contentRepository
        (repo.allCards.flatMap { it.sources } +
            repo.checklists().flatMap { it.sources } +
            repo.infoCards().flatMap { it.sources })
            .distinctBy { "${it.name}|${it.url}" }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        FallbackTopBar(title = stringResource(R.string.about), onBack = onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(24.dp)
        ) {
            Text(stringResource(R.string.version, versionName), style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(16.dp))
            Text(stringResource(R.string.disclaimer_text), style = MaterialTheme.typography.bodyLarge)
            Spacer(Modifier.height(16.dp))
            Text(stringResource(R.string.no_internet), style = MaterialTheme.typography.bodyLarge)
            Spacer(Modifier.height(8.dp))
            Text(stringResource(R.string.works_offline), style = MaterialTheme.typography.bodyLarge)
            Spacer(Modifier.height(16.dp))
            Text(stringResource(R.string.license_text), style = MaterialTheme.typography.bodyLarge)
            Text(
                stringResource(R.string.github_link),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(24.dp))
            Text(stringResource(R.string.all_sources), style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(8.dp))
            SourceList(sources)
        }
    }
}
