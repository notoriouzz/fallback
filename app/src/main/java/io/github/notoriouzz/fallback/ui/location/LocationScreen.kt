package io.github.notoriouzz.fallback.ui.location

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import java.util.Locale
import io.github.notoriouzz.fallback.FallbackApp
import io.github.notoriouzz.fallback.R
import io.github.notoriouzz.fallback.tools.LocationTracker
import io.github.notoriouzz.fallback.ui.components.FallbackTopBar

@Composable
fun LocationScreen(onBack: () -> Unit) {
    val app = LocalContext.current.applicationContext as FallbackApp
    val vm: LocationViewModel = viewModel { LocationViewModel(LocationTracker(app)) }
    val state by vm.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    fun permissionGranted(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        vm.setPermission(granted)
        vm.start()
    }

    LaunchedEffect(Unit) {
        vm.setPermission(permissionGranted())
        vm.start()
    }

    DisposableEffect(Unit) {
        onDispose { vm.stop() }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        FallbackTopBar(title = stringResource(R.string.my_location), onBack = onBack)

        Column(Modifier.weight(1f).fillMaxWidth()) {
            when {
                !state.hasPermission -> PermissionContent(
                    onRequest = {
                        launcher.launch(
                            arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
                        )
                    },
                    onOpenSettings = {
                        runCatching {
                            context.startActivity(
                                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}"))
                            )
                        }
                    }
                )
                !state.gpsEnabled -> GpsOffContent(
                    onOpenSettings = {
                        runCatching { context.startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)) }
                    }
                )
                state.location == null -> SearchingContent(lastKnown = state.lastKnown)
                else -> FixContent(location = state.location!!)
            }
        }
    }
}

@Composable
private fun PermissionContent(onRequest: () -> Unit, onOpenSettings: () -> Unit) {
    CenteredColumn {
        Text(stringResource(R.string.location_permission_title), style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(16.dp))
        Text(stringResource(R.string.location_permission_text), style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.height(24.dp))
        Button(onClick = onRequest, modifier = Modifier.fillMaxWidth().height(56.dp)) {
            Text(stringResource(R.string.grant_permission))
        }
        Spacer(Modifier.height(8.dp))
        OutlinedButton(onClick = onOpenSettings, modifier = Modifier.fillMaxWidth().height(56.dp)) {
            Text(stringResource(R.string.open_settings))
        }
    }
}

@Composable
private fun GpsOffContent(onOpenSettings: () -> Unit) {
    CenteredColumn {
        Text(stringResource(R.string.gps_off_text), style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.height(24.dp))
        Button(onClick = onOpenSettings, modifier = Modifier.fillMaxWidth().height(56.dp)) {
            Text(stringResource(R.string.open_location_settings))
        }
    }
}

@Composable
private fun SearchingContent(lastKnown: Location?) {
    CenteredColumn {
        Text(stringResource(R.string.searching_satellites), style = MaterialTheme.typography.bodyLarge)
        lastKnown?.let { location ->
            Spacer(Modifier.height(24.dp))
            Text(stringResource(R.string.last_known_location), style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(8.dp))
            LocationValues(location)
        }
    }
}

@Composable
private fun FixContent(location: Location) {
    val context = LocalContext.current
    var copied by remember { mutableStateOf(false) }
    val copyText = "${formatDecimal(location.latitude)}, ${formatDecimal(location.longitude)}\n" +
        "${toDms(location.latitude, 'N', 'S')}\n${toDms(location.longitude, 'E', 'W')}"

    CenteredColumn {
        Text(
            text = stringResource(R.string.read_to_operator),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(24.dp))
        LocationValues(location)
        Spacer(Modifier.height(24.dp))
        Button(
            onClick = {
                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                clipboard?.setPrimaryClip(ClipData.newPlainText("coordinates", copyText))
                copied = true
            },
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) {
            Icon(Icons.Filled.ContentCopy, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(stringResource(if (copied) R.string.copied else R.string.copy))
        }
    }
}

@Composable
private fun LocationValues(location: Location) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ValueRow(stringResource(R.string.latitude), formatDecimal(location.latitude))
        ValueRow(stringResource(R.string.longitude), formatDecimal(location.longitude))
        ValueRow(
            stringResource(R.string.accuracy),
            stringResource(R.string.meters_unit, String.format(Locale.US, "%.0f", location.accuracy))
        )
        if (location.hasAltitude()) {
            ValueRow(
                stringResource(R.string.altitude),
                stringResource(R.string.meters_unit, String.format(Locale.US, "%.0f", location.altitude))
            )
        }
        ValueRow(
            stringResource(R.string.fix_time),
            stringResource(R.string.seconds_ago, ageSeconds(location))
        )
    }
}

@Composable
private fun ValueRow(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontSize = 26.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun CenteredColumn(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        content()
    }
}

private fun formatDecimal(value: Double): String = String.format(Locale.US, "%.5f", value)

private fun toDms(value: Double, positive: Char, negative: Char): String {
    val abs = kotlin.math.abs(value)
    val degrees = kotlin.math.floor(abs).toInt()
    val minutesFloat = (abs - degrees) * 60
    val minutes = kotlin.math.floor(minutesFloat).toInt()
    val seconds = (minutesFloat - minutes) * 60
    val direction = if (value >= 0) positive else negative
    return String.format(Locale.US, "%d° %d' %.1f\" %c", degrees, minutes, seconds, direction)
}

private fun ageSeconds(location: Location): Long =
    ((System.currentTimeMillis() - location.time) / 1000).coerceAtLeast(0)


