package io.github.notoriouzz.fallback.ui.triage

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.notoriouzz.fallback.R
import io.github.notoriouzz.fallback.content.TriageQuestion
import io.github.notoriouzz.fallback.ui.components.ToolScreen
import io.github.notoriouzz.fallback.ui.theme.EmergencyRed
import io.github.notoriouzz.fallback.ui.theme.Section
import io.github.notoriouzz.fallback.ui.theme.sectionColors

/** Severity-ordered yes/no questions; "yes" opens the matching card. */
@Composable
fun TriageScreen(
    questions: List<TriageQuestion>,
    onBack: () -> Unit,
    onCard: (String) -> Unit,
    onSearch: () -> Unit
) {
    var index by rememberSaveable { mutableIntStateOf(0) }
    val context = LocalContext.current
    val nood = sectionColors(Section.EMERGENCY)

    ToolScreen(title = stringResource(R.string.triage_button), onBack = { if (index > 0) index-- else onBack() }) {
        if (index < questions.size) {
            LinearProgressIndicator(
                progress = { (index + 1f) / questions.size },
                color = nood.accent,
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                stringResource(R.string.triage_question_x, index + 1, questions.size),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(16.dp))
            Text(
                questions[index].question,
                fontSize = 26.sp,
                lineHeight = 34.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
            )
            Spacer(Modifier.height(24.dp))
            Button(
                onClick = { onCard(questions[index].cardId) },
                colors = ButtonDefaults.buttonColors(containerColor = nood.container, contentColor = nood.onContainer),
                modifier = Modifier.fillMaxWidth().height(72.dp)
            ) { Text(stringResource(R.string.triage_yes), fontSize = 22.sp, fontWeight = FontWeight.Bold) }
            OutlinedButton(
                onClick = { index++ },
                modifier = Modifier.fillMaxWidth().height(72.dp)
            ) { Text(stringResource(R.string.triage_no), fontSize = 22.sp) }
        } else {
            Spacer(Modifier.height(24.dp))
            Text(stringResource(R.string.triage_end), fontSize = 22.sp, lineHeight = 30.sp)
            Button(onClick = onSearch, modifier = Modifier.fillMaxWidth().height(56.dp)) {
                Text(stringResource(R.string.triage_search))
            }
            OutlinedButton(onClick = { index = 0 }, modifier = Modifier.fillMaxWidth().height(56.dp)) {
                Text(stringResource(R.string.triage_restart))
            }
        }
        Spacer(Modifier.height(8.dp))
        // Filled red (white text 5.6:1): red is reserved for 112 actions.
        Button(
            onClick = { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:112"))) },
            colors = ButtonDefaults.buttonColors(containerColor = EmergencyRed, contentColor = Color.White),
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) {
            Icon(Icons.Filled.Call, contentDescription = null)
            Text("  " + stringResource(R.string.triage_not_sure), fontWeight = FontWeight.Bold, fontSize = 18.sp)
        }
    }
}
