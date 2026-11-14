package io.github.notoriouzz.fallback.ui.flashlight

import android.view.WindowManager
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.notoriouzz.fallback.FallbackApp
import io.github.notoriouzz.fallback.R
import io.github.notoriouzz.fallback.tools.TorchController
import io.github.notoriouzz.fallback.ui.components.FallbackTopBar

@Composable
fun FlashlightScreen(onBack: () -> Unit) {
    val app = LocalContext.current.applicationContext as FallbackApp
    val vm: FlashlightViewModel = viewModel { FlashlightViewModel(TorchController(app)) }
    val torchOn by vm.torchOn.collectAsStateWithLifecycle()
    val sosRunning by vm.sosRunning.collectAsStateWithLifecycle()
    val screenLightOn by vm.screenLightOn.collectAsStateWithLifecycle()
    val screenSosRunning by vm.screenSosRunning.collectAsStateWithLifecycle()
    val screenSosPhase by vm.screenSosPhase.collectAsStateWithLifecycle()
    val activity = LocalActivity.current

    // Turn everything off when the screen closes (torch off, brightness restored).
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) {
        vm.stopSos()
        vm.stopScreenSos()
        vm.turnOffTorch()
    }

    // Force maximum screen brightness while the screen light or screen SOS is active.
    DisposableEffect(screenLightOn || screenSosRunning) {
        val window = activity?.window
        val previous = window?.attributes?.screenBrightness
        window?.attributes = window?.attributes?.apply { screenBrightness = 1f }
        onDispose {
            val w = activity?.window
            w?.attributes = w?.attributes?.apply {
                screenBrightness = previous ?: WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            FallbackTopBar(title = stringResource(R.string.flashlight_sos), onBack = onBack)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(24.dp)
            ) {
                if (vm.hasTorch) {
                    SectionLabel(stringResource(R.string.flashlight))
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = vm::toggleTorch, modifier = Modifier.fillMaxWidth().height(56.dp)) {
                        Text(stringResource(if (torchOn) R.string.flashlight_off else R.string.flashlight_on))
                    }
                    Spacer(Modifier.height(24.dp))
                    SectionLabel(stringResource(R.string.sos))
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = { if (sosRunning) vm.stopSos() else vm.startSos() },
                        modifier = Modifier.fillMaxWidth().height(56.dp)
                    ) {
                        Text(stringResource(if (sosRunning) R.string.stop_sos else R.string.start_sos))
                    }
                } else {
                    Text(stringResource(R.string.no_torch), style = MaterialTheme.typography.bodyLarge)
                }

                Spacer(Modifier.height(24.dp))
                SectionLabel(stringResource(R.string.screen_light))
                Spacer(Modifier.height(8.dp))
                Button(onClick = vm::toggleScreenLight, modifier = Modifier.fillMaxWidth().height(56.dp)) {
                    Text(stringResource(R.string.screen_light_on))
                }
                Spacer(Modifier.height(24.dp))
                SectionLabel(stringResource(R.string.screen_sos))
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = { if (screenSosRunning) vm.stopScreenSos() else vm.startScreenSos() },
                    modifier = Modifier.fillMaxWidth().height(56.dp)
                ) {
                    Text(stringResource(if (screenSosRunning) R.string.stop else R.string.start_screen_sos))
                }
            }
        }

        if (screenLightOn) {
            FullScreenOverlay(color = Color.White, onTap = vm::toggleScreenLight)
        } else if (screenSosRunning) {
            FullScreenOverlay(color = if (screenSosPhase) Color.White else Color.Black, onTap = vm::stopScreenSos)
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(text, style = MaterialTheme.typography.titleLarge)
}

@Composable
private fun FullScreenOverlay(color: Color, onTap: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(color)
            .clickable { onTap() },
        contentAlignment = Alignment.BottomCenter
    ) {
        Text(
            text = stringResource(R.string.tap_to_exit),
            fontSize = 16.sp,
            color = if (color == Color.White) Color.Black else Color.White,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = 48.dp)
        )
    }
}

