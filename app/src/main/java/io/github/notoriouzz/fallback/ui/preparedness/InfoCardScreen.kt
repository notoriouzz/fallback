package io.github.notoriouzz.fallback.ui.preparedness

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
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.notoriouzz.fallback.R
import io.github.notoriouzz.fallback.content.InfoCard
import io.github.notoriouzz.fallback.ui.components.FallbackTopBar
import io.github.notoriouzz.fallback.ui.components.SourceList

@Composable
fun InfoCardScreen(info: InfoCard, onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        FallbackTopBar(title = info.title, onBack = onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(24.dp)
        ) {
            Text(
                info.summary,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            info.sections.forEach { section ->
                Spacer(Modifier.height(20.dp))
                Text(section.title, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                Text(section.body, fontSize = 18.sp, lineHeight = 28.sp)
            }
            if (info.sources.isNotEmpty()) {
                Spacer(Modifier.height(24.dp))
                Text(stringResource(R.string.sources), style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(8.dp))
                SourceList(info.sources)
            }
        }
    }
}
