package io.github.notoriouzz.fallback.ui.preparedness

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.notoriouzz.fallback.FallbackApp
import io.github.notoriouzz.fallback.R
import io.github.notoriouzz.fallback.ui.components.FallbackTopBar

@Composable
fun PreparednessScreen(
    onBack: () -> Unit,
    onChecklist: (String) -> Unit,
    onInfoCard: (String) -> Unit
) {
    val container = (LocalContext.current.applicationContext as FallbackApp).container
    val vm: ChecklistViewModel = viewModel { ChecklistViewModel(container.checklistRepository) }
    val checkedKeys by vm.checkedKeys.collectAsStateWithLifecycle()
    val checklists = remember { container.contentRepository.checklists() }
    val infoCards = remember { container.contentRepository.infoCards() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        FallbackTopBar(title = stringResource(R.string.preparedness), onBack = onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(16.dp)
        ) {
            SectionLabel(stringResource(R.string.checklists))
            Spacer(Modifier.height(8.dp))
            checklists.forEach { checklist ->
                val checked = checklist.items.count { "${checklist.id}:${it.id}" in checkedKeys }
                ChecklistTile(
                    title = checklist.title,
                    checkedCount = checked,
                    totalCount = checklist.items.size,
                    onClick = { onChecklist(checklist.id) }
                )
                Spacer(Modifier.height(12.dp))
            }
            Spacer(Modifier.height(16.dp))
            SectionLabel(stringResource(R.string.good_to_know))
            Spacer(Modifier.height(8.dp))
            infoCards.forEach { info ->
                InfoTile(title = info.title, summary = info.summary, onClick = { onInfoCard(info.id) })
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(text, style = MaterialTheme.typography.titleLarge)
}

@Composable
private fun ChecklistTile(title: String, checkedCount: Int, totalCount: Int, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(4.dp))
            Text(
                stringResource(R.string.progress_x_of_y, checkedCount, totalCount),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun InfoTile(title: String, summary: String, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(4.dp))
            Text(
                summary,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
