package io.github.notoriouzz.fallback.ui.metronome

import android.view.WindowManager
import androidx.activity.compose.LocalActivity
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlin.math.roundToInt
import io.github.notoriouzz.fallback.FallbackApp
import io.github.notoriouzz.fallback.R
import io.github.notoriouzz.fallback.ui.components.FallbackTopBar

@Composable
fun MetronomeScreen(onBack: () -> Unit, onOpenCprCard: () -> Unit) {
    val app = LocalContext.current.applicationContext as FallbackApp
    val vm: MetronomeViewModel = viewModel { MetronomeViewModel(app) }
    val bpm by vm.bpm.collectAsStateWithLifecycle()
    val running by vm.running.collectAsStateWithLifecycle()
    val beat by vm.beat.collectAsStateWithLifecycle()
    val vibration by vm.vibrationEnabled.collectAsStateWithLifecycle()
    val breathPrompt by vm.breathPromptEnabled.collectAsStateWithLifecycle()
    val activity = LocalActivity.current

    // Keep the screen on while the metronome is running.
    DisposableEffect(running) {
        val window = activity?.window
        if (running) window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        else window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose { window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        FallbackTopBar(title = stringResource(R.string.cpr_metronome), onBack = onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(24.dp)
        ) {
            Text(stringResource(R.string.metronome_instructions), style = MaterialTheme.typography.bodyLarge)
            Spacer(Modifier.height(24.dp))
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                PulseCircle(beat = beat, running = running)
            }
            Spacer(Modifier.height(24.dp))

            Text(stringResource(R.string.beats_per_minute, bpm), style = MaterialTheme.typography.titleLarge)
            Slider(
                value = bpm.toFloat(),
                onValueChange = { vm.setBpm(it.roundToInt()) },
                valueRange = 100f..120f,
                steps = 3
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.vibration), modifier = Modifier.weight(1f))
                Switch(checked = vibration, onCheckedChange = vm::setVibrationEnabled)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.rescue_breath_prompt), modifier = Modifier.weight(1f))
                Switch(checked = breathPrompt, onCheckedChange = vm::setBreathPromptEnabled)
            }
            if (running && breathPrompt && beat == 30) {
                Spacer(Modifier.height(8.dp))
                Text(
                    stringResource(R.string.rescue_breaths_2),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(Modifier.height(24.dp))
            Button(
                onClick = vm::toggle,
                modifier = Modifier.fillMaxWidth().height(72.dp)
            ) {
                Text(
                    text = stringResource(if (running) R.string.stop else R.string.start),
                    style = MaterialTheme.typography.titleLarge
                )
            }
            Spacer(Modifier.height(12.dp))
            OutlinedButton(
                onClick = onOpenCprCard,
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) {
                Text(stringResource(R.string.open_cpr_card))
            }
        }
    }
}

@Composable
private fun PulseCircle(beat: Int, running: Boolean) {
    val scale = remember { Animatable(1f) }
    LaunchedEffect(beat) {
        if (running) {
            scale.snapTo(0.86f)
            scale.animateTo(1.15f, tween(90))
            scale.animateTo(1f, tween(180))
        }
    }
    Box(
        modifier = Modifier
            .size(220.dp)
            .scale(scale.value),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(200.dp)
        ) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = if (running) beat.toString() else "—",
                    fontSize = 64.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}

