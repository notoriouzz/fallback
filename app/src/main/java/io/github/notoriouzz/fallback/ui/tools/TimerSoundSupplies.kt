package io.github.notoriouzz.fallback.ui.tools

import android.media.AudioManager
import android.media.ToneGenerator
import android.os.SystemClock
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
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
import io.github.notoriouzz.fallback.tools.SoundSynth
import io.github.notoriouzz.fallback.ui.components.ToolScreen
import io.github.notoriouzz.fallback.ui.theme.Section
import io.github.notoriouzz.fallback.ui.theme.sectionColors
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext

/** 10 minutes, matching the sourced burns card (FALLBACK.md 2.2; NHS says up to 20 — see CONTENT_REVIEW). */
private const val BURN_COOL_MS = 10 * 60 * 1000L

@Composable
fun BurnTimerScreen(onBack: () -> Unit) {
    // Elapsed time is kept as "banked" + (now - startedAt) so it survives rotation and pauses.
    var banked by rememberSaveable { mutableLongStateOf(0L) }
    var startedAt by rememberSaveable { mutableLongStateOf(0L) }
    var now by rememberSaveable { mutableLongStateOf(SystemClock.elapsedRealtime()) }
    val running = startedAt != 0L
    val elapsed = (banked + if (running) now - startedAt else 0L).coerceAtMost(BURN_COOL_MS)
    val done = elapsed >= BURN_COOL_MS
    val haptics = LocalHapticFeedback.current
    val tools = sectionColors(Section.TOOLS)

    LaunchedEffect(running) {
        while (running) {
            now = SystemClock.elapsedRealtime()
            if (banked + now - startedAt >= BURN_COOL_MS) {
                banked = BURN_COOL_MS
                startedAt = 0L
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                runCatching {
                    ToneGenerator(AudioManager.STREAM_ALARM, 100).apply {
                        startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 1500)
                        delay(1600)
                        release()
                    }
                }
            }
            delay(250)
        }
    }

    ToolScreen(title = stringResource(R.string.burn_timer_title), onBack = onBack) {
        Text(stringResource(R.string.burn_timer_hint), fontSize = 22.sp, fontWeight = FontWeight.SemiBold, lineHeight = 28.sp)
        Box(Modifier.size(260.dp), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(
                progress = { elapsed.toFloat() / BURN_COOL_MS },
                color = tools.accent,
                trackColor = tools.container,
                strokeWidth = 14.dp,
                modifier = Modifier.size(250.dp)
            )
            val left = (BURN_COOL_MS - elapsed + 999) / 1000
            Text(
                "%d:%02d".format(left / 60, left % 60),
                fontSize = 56.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
            )
        }
        if (done) {
            Card(colors = CardDefaults.cardColors(containerColor = tools.container, contentColor = tools.onContainer)) {
                Text(stringResource(R.string.burn_timer_done), fontSize = 20.sp, modifier = Modifier.padding(16.dp))
            }
        }
        Button(
            onClick = {
                val t = SystemClock.elapsedRealtime()
                if (running) {
                    banked += t - startedAt; startedAt = 0L
                } else if (!done) {
                    startedAt = t; now = t
                }
            },
            enabled = !done,
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) { Text(stringResource(if (running) R.string.pause else R.string.start), fontSize = 18.sp) }
        OutlinedButton(
            onClick = { banked = 0L; startedAt = 0L },
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) { Text(stringResource(R.string.reset), fontSize = 18.sp) }
    }
}

private enum class SoundMode { NONE, SOS, SIREN }

@Composable
fun SosSoundScreen(onBack: () -> Unit, onFlashlight: () -> Unit) {
    var mode by rememberSaveable { mutableStateOf(SoundMode.NONE) }
    val tools = sectionColors(Section.TOOLS)
    // Stop when the app goes to the background: a sound with no visible control would be confusing.
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { mode = SoundMode.NONE }

    LaunchedEffect(mode) {
        if (mode == SoundMode.NONE) return@LaunchedEffect
        val samples = if (mode == SoundMode.SOS) SoundSynth.sos() else SoundSynth.sirenSweep()
        withContext(Dispatchers.Default) {
            val track = SoundSynth.newTrack()
            try {
                track.play()
                val chunk = SoundSynth.SAMPLE_RATE / 10 // write 100 ms at a time so Stop reacts fast
                while (isActive) {
                    var i = 0
                    while (i < samples.size && isActive) {
                        val n = minOf(chunk, samples.size - i)
                        track.write(samples, i, n)
                        i += n
                    }
                }
            } finally {
                runCatching { track.pause(); track.flush(); track.release() }
            }
        }
    }

    ToolScreen(title = stringResource(R.string.sos_sound_title), onBack = onBack) {
        Text(stringResource(R.string.sos_sound_intro), style = MaterialTheme.typography.bodyLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            SoundTile(stringResource(R.string.sos_morse), Icons.Filled.NotificationsActive, mode == SoundMode.SOS, Modifier.weight(1f)) {
                mode = if (mode == SoundMode.SOS) SoundMode.NONE else SoundMode.SOS
            }
            SoundTile(stringResource(R.string.siren), Icons.Filled.Campaign, mode == SoundMode.SIREN, Modifier.weight(1f)) {
                mode = if (mode == SoundMode.SIREN) SoundMode.NONE else SoundMode.SIREN
            }
        }
        Text(
            stringResource(R.string.sos_sound_warning),
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold,
            color = tools.accent
        )
        OutlinedButton(onClick = onFlashlight, modifier = Modifier.fillMaxWidth().height(56.dp)) {
            Text(stringResource(R.string.open_flashlight_sos))
        }
    }
}

@Composable
private fun SoundTile(label: String, icon: ImageVector, active: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val tools = sectionColors(Section.TOOLS)
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = if (active) tools.accent else tools.container,
            contentColor = if (active) MaterialTheme.colorScheme.surface else tools.onContainer
        ),
        // Thick border when playing, so state never depends on color alone.
        border = if (active) BorderStroke(4.dp, MaterialTheme.colorScheme.onSurface) else null,
        modifier = modifier.heightIn(min = 140.dp)
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(48.dp))
            Text(label, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text(
                if (active) stringResource(R.string.playing) else stringResource(R.string.start),
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

@Composable
fun SuppliesScreen(onBack: () -> Unit, onOpenKit: () -> Unit) {
    var people by rememberSaveable { mutableIntStateOf(2) }
    var days by rememberSaveable { mutableIntStateOf(3) }
    val prep = sectionColors(Section.PREPARED)

    ToolScreen(title = stringResource(R.string.supplies_title), onBack = onBack, keepScreenOn = false) {
        Stepper(stringResource(R.string.people), people, 1..12) { people = it }
        Stepper(stringResource(R.string.days), days, 1..14) { days = it }
        ResultCard(stringResource(R.string.water_result, people * days * 3), stringResource(R.string.water_detail), prep.container, prep.onContainer)
        ResultCard(stringResource(R.string.food_result, days), stringResource(R.string.food_detail), prep.container, prep.onContainer)
        Button(onClick = onOpenKit, modifier = Modifier.fillMaxWidth().height(56.dp)) {
            Text(stringResource(R.string.open_home_kit))
        }
    }
}

@Composable
private fun Stepper(label: String, value: Int, range: IntRange, onChange: (Int) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
        FilledTonalIconButton(onClick = { onChange((value - 1).coerceIn(range)) }, modifier = Modifier.size(56.dp)) {
            Icon(Icons.Filled.Remove, contentDescription = stringResource(R.string.decrease) + " " + label)
        }
        Text(
            "$value",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 16.dp).semantics { liveRegion = LiveRegionMode.Polite }
        )
        FilledTonalIconButton(onClick = { onChange((value + 1).coerceIn(range)) }, modifier = Modifier.size(56.dp)) {
            Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.increase) + " " + label)
        }
    }
}

@Composable
private fun ResultCard(title: String, detail: String, container: androidx.compose.ui.graphics.Color, onContainer: androidx.compose.ui.graphics.Color) {
    Card(
        colors = CardDefaults.cardColors(containerColor = container, contentColor = onContainer),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(title, fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Text(detail, fontSize = 18.sp)
        }
    }
}
