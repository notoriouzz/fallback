package io.github.notoriouzz.fallback.ui.personal

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import io.github.notoriouzz.fallback.R
import io.github.notoriouzz.fallback.data.PersonalRepository
import io.github.notoriouzz.fallback.data.PlanField
import io.github.notoriouzz.fallback.data.SavedNumber
import io.github.notoriouzz.fallback.tools.PlanImage
import io.github.notoriouzz.fallback.ui.components.ToolScreen
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch

@Composable
private fun LocalOnlyNote() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Filled.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            "  " + stringResource(R.string.numbers_local_note),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun NumbersScreen(repository: PersonalRepository, onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val saved by repository.numbers.collectAsState(initial = emptyList())
    var label by rememberSaveable { mutableStateOf("") }
    var number by rememberSaveable { mutableStateOf("") }
    val dial = { tel: String -> context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + Uri.encode(tel)))) }

    ToolScreen(title = stringResource(R.string.numbers_title), onBack = onBack, keepScreenOn = false) {
        Text(stringResource(R.string.numbers_official), style = MaterialTheme.typography.titleLarge, modifier = Modifier.fillMaxWidth())
        listOf(
            "112" to stringResource(R.string.n_112),
            "0900-8844" to stringResource(R.string.n_police),
            "113" to stringResource(R.string.n_113)
        ).forEach { (tel, text) -> NumberRow(tel, text, onCall = { dial(tel) }) }

        Text(stringResource(R.string.numbers_own), style = MaterialTheme.typography.titleLarge, modifier = Modifier.fillMaxWidth())
        saved.forEachIndexed { i, entry ->
            NumberRow(entry.number, entry.label, onCall = { dial(entry.number) }, onDelete = {
                scope.launch { repository.setNumbers(saved.toMutableList().apply { removeAt(i) }) }
            })
        }
        OutlinedTextField(
            value = label, onValueChange = { label = it.take(40) },
            label = { Text(stringResource(R.string.number_label)) },
            singleLine = true, modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = number, onValueChange = { v -> number = v.filter { it.isDigit() || it in "+-() " }.take(20) },
            label = { Text(stringResource(R.string.number_value)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = {
                val entry = SavedNumber(label.trim(), number.trim()) // capture before the fields are cleared
                scope.launch { repository.setNumbers(saved + entry) }
                label = ""; number = ""
            },
            enabled = label.isNotBlank() && number.any { it.isDigit() },
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) { Text(stringResource(R.string.add)) }
        LocalOnlyNote()
    }
}

@Composable
private fun NumberRow(tel: String, text: String, onCall: () -> Unit, onDelete: (() -> Unit)? = null) {
    Card(Modifier.fillMaxWidth()) {
        Row(Modifier.padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(tel, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (onDelete != null) {
                IconButton(onClick = onDelete, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.delete) + " " + text)
                }
            }
            FilledTonalIconButton(onClick = onCall, modifier = Modifier.size(56.dp)) {
                Icon(Icons.Filled.Call, contentDescription = stringResource(R.string.call) + " " + text)
            }
        }
    }
}

@Composable
fun PlanScreen(repository: PersonalRepository, onBack: () -> Unit) {
    val labels = mapOf(
        PlanField.MEET_NEAR to R.string.plan_meet_near,
        PlanField.MEET_FAR to R.string.plan_meet_far,
        PlanField.CONTACT_AWAY to R.string.plan_contact_away,
        PlanField.KIDS_PETS to R.string.plan_kids_pets,
        PlanField.MEDICAL to R.string.plan_medical,
        PlanField.OTHER to R.string.plan_other
    )
    // Local edit state, loaded once; every change is saved right away (NonCancellable: leaving the screen never drops an edit).
    val scope = rememberCoroutineScope()
    val values = remember { PlanField.entries.associateWith { mutableStateOf("") } }
    var loaded by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        repository.plan.first().forEach { (field, text) -> values.getValue(field).value = text }
        loaded = true
    }

    ToolScreen(title = stringResource(R.string.plan_title), onBack = onBack, keepScreenOn = false) {
        Text(stringResource(R.string.plan_intro), style = MaterialTheme.typography.bodyLarge)
        PlanField.entries.forEach { field ->
            OutlinedTextField(
                value = values.getValue(field).value,
                onValueChange = { text ->
                    val v = text.take(500)
                    values.getValue(field).value = v
                    scope.launch(NonCancellable) { repository.setPlanField(field, v) }
                },
                label = { Text(stringResource(labels.getValue(field))) },
                enabled = loaded,
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )
        }
        val context = LocalContext.current
        val title = stringResource(R.string.plan_title)
        val footer = stringResource(R.string.plan_image_footer)
        val fieldLabels = PlanField.entries.associateWith { stringResource(labels.getValue(it)) }
        val filled = PlanField.entries.mapNotNull { f ->
            values.getValue(f).value.trim().takeIf { it.isNotEmpty() }?.let { fieldLabels.getValue(f) to it }
        }
        Button(
            onClick = { PlanImage.share(context, PlanImage.render(title, filled, footer), title) },
            enabled = filled.isNotEmpty(),
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) {
            Icon(Icons.Filled.Share, contentDescription = null)
            Text("  " + stringResource(R.string.plan_export))
        }
        if (filled.isEmpty()) {
            Text(stringResource(R.string.plan_export_empty), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        LocalOnlyNote()
    }
}
