package io.github.notoriouzz.fallback.ui.tools

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.notoriouzz.fallback.R
import io.github.notoriouzz.fallback.tools.BreathPhase
import io.github.notoriouzz.fallback.tools.Breathing
import io.github.notoriouzz.fallback.ui.components.ToolScreen
import io.github.notoriouzz.fallback.ui.theme.Section
import io.github.notoriouzz.fallback.ui.theme.sectionColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun BreathingScreen(onBack: () -> Unit) {
    var patternIndex by rememberSaveable { mutableIntStateOf(0) }
    var running by rememberSaveable { mutableStateOf(false) }
    var phase by remember { mutableStateOf(BreathPhase.HOLD_EMPTY) }
    var secondsLeft by remember { mutableIntStateOf(0) }
    var round by remember { mutableIntStateOf(0) }
    val scale = remember { Animatable(0f) }
    val haptics = LocalHapticFeedback.current
    val colors = sectionColors(Section.HEALTH)
    val pattern = if (patternIndex == 0) Breathing.BOX else Breathing.FOUR_SEVEN_EIGHT

    LaunchedEffect(running, patternIndex) {
        if (!running) {
            scale.animateTo(0f, tween(300))
            round = 0
            return@LaunchedEffect
        }
        round = 0
        while (true) {
            round++
            for (step in pattern) {
                phase = step.phase
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                launch { scale.animateTo(step.phase.targetScale, tween(step.seconds * 1000, easing = LinearEasing)) }
                for (s in step.seconds downTo 1) {
                    secondsLeft = s
                    delay(1000)
                }
            }
        }
    }

    ToolScreen(title = stringResource(R.string.breathing_title), onBack = onBack) {
        Text(stringResource(R.string.breathing_intro), style = MaterialTheme.typography.bodyLarge)
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            listOf(R.string.breathing_box, R.string.breathing_478).forEachIndexed { i, label ->
                SegmentedButton(
                    selected = patternIndex == i,
                    onClick = { patternIndex = i },
                    shape = SegmentedButtonDefaults.itemShape(i, 2),
                    modifier = Modifier.height(56.dp)
                ) { Text(stringResource(label)) }
            }
        }
        Box(Modifier.size(260.dp), contentAlignment = Alignment.Center) {
            Box(
                Modifier
                    .size(240.dp)
                    .graphicsLayer {
                        val s = 0.5f + 0.5f * scale.value
                        scaleX = s
                        scaleY = s
                    }
                    .background(colors.container, CircleShape)
                    .border(4.dp, colors.accent, CircleShape)
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }) {
                if (running) {
                    Text(
                        stringResource(
                            when (phase) {
                                BreathPhase.IN -> R.string.breath_in
                                BreathPhase.OUT -> R.string.breath_out
                                else -> R.string.breath_hold
                            }
                        ),
                        fontSize = 28.sp, fontWeight = FontWeight.SemiBold, color = colors.onContainer
                    )
                    Text("$secondsLeft", fontSize = 48.sp, fontWeight = FontWeight.Bold, color = colors.onContainer)
                }
            }
        }
        if (running) Text(stringResource(R.string.breathing_round, round), style = MaterialTheme.typography.titleMedium)
        Button(onClick = { running = !running }, modifier = Modifier.fillMaxWidth().height(56.dp)) {
            Text(stringResource(if (running) R.string.stop else R.string.start), fontSize = 18.sp)
        }
        Text(
            stringResource(R.string.breathing_dizzy),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
