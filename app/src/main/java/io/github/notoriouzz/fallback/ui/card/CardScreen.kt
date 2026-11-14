package io.github.notoriouzz.fallback.ui.card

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
    val pagerState = rememberPagerState(pageCount = { card.steps.size + 1 })
    val coroutineScope = rememberCoroutineScope()
    val totalPages = card.steps.size + 1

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

        val current = pagerState.currentPage
        val displayStep = (current + 1).coerceAtMost(card.steps.size)
        Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp)) {
            Text(
                text = stringResource(R.string.step_x_of_y, displayStep, card.steps.size),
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
            if (page < card.steps.size) {
                StepPage(step = card.steps[page], pageIndex = page, stepCount = card.steps.size)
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
            val isLast = pagerState.currentPage == card.steps.size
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

@Composable
private fun StepPage(step: Step, pageIndex: Int, stepCount: Int) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = stringResource(R.string.step_x_of_y, pageIndex + 1, stepCount),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = step.title,
            fontSize = 24.sp,
            fontWeight = FontWeight.SemiBold,
            lineHeight = 32.sp
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = step.body,
            fontSize = 20.sp,
            lineHeight = 30.sp
        )
        step.warning?.let { warning ->
            Spacer(Modifier.height(24.dp))
            WarningBox(text = warning)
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
        else -> shortcut
    }
    val icon: ImageVector? = when (shortcut) {
        "location" -> Icons.Filled.MyLocation
        "cpr-metronome" -> Icons.Filled.MonitorHeart
        "flashlight" -> Icons.Filled.FlashlightOn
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


