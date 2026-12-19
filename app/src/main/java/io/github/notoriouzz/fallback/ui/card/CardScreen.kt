package io.github.notoriouzz.fallback.ui.card

import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.animation.animateContentSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Surface
import androidx.compose.ui.graphics.Color
import io.github.notoriouzz.fallback.ui.theme.EvidenceA
import io.github.notoriouzz.fallback.ui.theme.EvidenceB
import io.github.notoriouzz.fallback.ui.theme.EvidenceC
import android.view.WindowManager
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import io.github.notoriouzz.fallback.R
import io.github.notoriouzz.fallback.content.Card
import io.github.notoriouzz.fallback.content.Step
import io.github.notoriouzz.fallback.ui.components.FallbackTopBar
import io.github.notoriouzz.fallback.ui.components.SourceList
import io.github.notoriouzz.fallback.ui.components.WarningBox

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CardScreen(
    card: Card,
    onBack: () -> Unit,
    onTool: (String) -> Unit
) {
    val activity = LocalActivity.current
    // A first step about calling 112 (or the GP/112 red flags) is pinned above the steps instead of being step 1.
    val pinned = card.steps.firstOrNull()?.takeIf { card.steps.size > 1 && "112" in it.title + " " + it.body }
    val steps = if (pinned != null) card.steps.drop(1) else card.steps
    val pagerState = rememberPagerState(pageCount = { steps.size + 1 })
    val coroutineScope = rememberCoroutineScope()
    val totalPages = steps.size + 1

    // Keep the screen on while a card is open (FLAG_KEEP_SCREEN_ON).
    DisposableEffect(Unit) {
        val window = activity?.window
        window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose { window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        FallbackTopBar(title = card.title, onBack = onBack)
        pinned?.let { PinnedEmergencyStep(it) }

        val current = pagerState.currentPage
        val displayStep = (current + 1).coerceAtMost(steps.size)
        Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp)) {
            Text(
                text = stringResource(R.string.step_x_of_y, displayStep, steps.size),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
            )
            Spacer(Modifier.height(8.dp))
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Box(
                    Modifier
                        .fillMaxWidth((current + 1f) / totalPages)
                        .fillMaxHeight()
                        .background(MaterialTheme.colorScheme.primary)
                )
            }
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier.weight(1f)
        ) { page ->
            if (page < steps.size) {
                StepPage(step = steps[page])
            } else {
                LastPage(card = card, onTool = onTool)
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = {
                    coroutineScope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
                },
                enabled = pagerState.currentPage > 0,
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.previous))
            }
            val isLast = pagerState.currentPage == steps.size
            Button(
                onClick = {
                    if (isLast) onBack()
                    else coroutineScope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                },
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp)
            ) {
                Text(if (isLast) stringResource(R.string.done) else stringResource(R.string.next))
                if (!isLast) {
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                }
            }
        }
    }
}

/** Trailing "(A)", "(B)" or "(C)" in a natural-remedy step title is its evidence grade. */
private val GradeRegex = Regex("""\s*\(([ABC])\)\s*$""")

@Composable
private fun StepPage(step: Step) {
    val grade = GradeRegex.find(step.title)?.groupValues?.get(1)
    val title = step.title.replace(GradeRegex, "")
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        if (grade != null) {
            EvidenceBadge(grade)
            Spacer(Modifier.height(12.dp))
        }
        Text(text = title, fontSize = 24.sp, fontWeight = FontWeight.SemiBold, lineHeight = 32.sp)
        Spacer(Modifier.height(16.dp))
        Text(text = step.body, fontSize = 20.sp, lineHeight = 30.sp)
        step.warning?.let { warning ->
            Spacer(Modifier.height(24.dp))
            WarningBox(text = warning)
        }
    }
}

/** Always-visible "call 112 if…" box above the steps. Tap to show the full text. */
@Composable
private fun PinnedEmergencyStep(step: Step) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    Surface(
        onClick = { expanded = !expanded },
        color = MaterialTheme.colorScheme.errorContainer,
        contentColor = MaterialTheme.colorScheme.onErrorContainer,
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)
    ) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp).animateContentSize()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Flag, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(step.title, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Icon(
                    if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = null
                )
            }
            Text(
                step.body,
                fontSize = 17.sp,
                lineHeight = 24.sp,
                maxLines = if (expanded) Int.MAX_VALUE else 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun EvidenceBadge(grade: String) {
    val (color, label) = when (grade) {
        "A" -> EvidenceA to R.string.evidence_a
        "B" -> EvidenceB to R.string.evidence_b
        else -> EvidenceC to R.string.evidence_c
    }
    Surface(color = color, contentColor = Color.White, shape = MaterialTheme.shapes.small) {
        Row(Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Verified, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("$grade  ${stringResource(label)}", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
    }
}

@Composable
private fun LastPage(card: Card, onTool: (String) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        Text(stringResource(R.string.done), style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(8.dp))
        Text(card.summary, style = MaterialTheme.typography.bodyLarge)

        card.toolShortcut?.let { shortcut ->
            Spacer(Modifier.height(24.dp))
            ToolShortcutButton(shortcut = shortcut, onTool = onTool)
        }

        Spacer(Modifier.height(24.dp))
        Text(stringResource(R.string.sources), style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(8.dp))
        SourceList(card.sources)
        Spacer(Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.last_reviewed, card.lastReviewed),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ToolShortcutButton(shortcut: String, onTool: (String) -> Unit) {
    val label = when (shortcut) {
        "location" -> stringResource(R.string.open_my_location)
        "cpr-metronome" -> stringResource(R.string.open_cpr_metronome)
        "flashlight" -> stringResource(R.string.open_flashlight_sos)
        "breathing" -> stringResource(R.string.open_breathing)
        "burn-timer" -> stringResource(R.string.open_burn_timer)
        else -> shortcut
    }
    val icon: ImageVector? = when (shortcut) {
        "location" -> Icons.Filled.MyLocation
        "cpr-metronome" -> Icons.Filled.MonitorHeart
        "flashlight" -> Icons.Filled.FlashlightOn
        "breathing" -> Icons.Filled.SelfImprovement
        "burn-timer" -> Icons.Filled.Timer
        else -> null
    }
    Button(
        onClick = { onTool(shortcut) },
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null)
            Spacer(Modifier.width(8.dp))
        }
        Text(label)
    }
}


