package io.github.notoriouzz.fallback.ui.tools

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Spacer
import io.github.notoriouzz.fallback.R
import io.github.notoriouzz.fallback.tools.Compass
import io.github.notoriouzz.fallback.ui.components.ToolScreen
import io.github.notoriouzz.fallback.ui.theme.Section
import io.github.notoriouzz.fallback.ui.theme.sectionColors
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.roundToInt
import kotlin.math.sqrt

/** Listens to [sensorType] while on screen. Returns false when the phone has no such sensor. */
@Composable
private fun rememberSensor(sensorType: Int, onEvent: (SensorEvent) -> Unit, onAccuracy: (Int) -> Unit = {}): Boolean {
    val context = LocalContext.current
    val manager = remember { context.getSystemService(Context.SENSOR_SERVICE) as SensorManager }
    val sensor = remember { manager.getDefaultSensor(sensorType) } ?: return false
    DisposableEffect(sensor) {
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) = onEvent(event)
            override fun onAccuracyChanged(s: Sensor, accuracy: Int) = onAccuracy(accuracy)
        }
        manager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)
        onDispose { manager.unregisterListener(listener) }
    }
    return true
}

@Composable
fun CompassScreen(onBack: () -> Unit) {
    var azimuth by remember { mutableFloatStateOf(0f) }
    var accuracy by remember { mutableIntStateOf(SensorManager.SENSOR_STATUS_ACCURACY_HIGH) }
    val rotation = remember { FloatArray(9) }
    val orientation = remember { FloatArray(3) }
    val available = rememberSensor(
        Sensor.TYPE_ROTATION_VECTOR,
        onEvent = { e ->
            SensorManager.getRotationMatrixFromVector(rotation, e.values)
            SensorManager.getOrientation(rotation, orientation)
            azimuth = Compass.smooth(azimuth, Math.toDegrees(orientation[0].toDouble()).toFloat())
        },
        onAccuracy = { accuracy = it }
    )
    val dirs = stringArrayResource(R.array.compass_dirs)
    val tools = sectionColors(Section.TOOLS)
    val onSurface = MaterialTheme.colorScheme.onSurface
    val dialColor = MaterialTheme.colorScheme.surfaceContainerHigh

    ToolScreen(title = stringResource(R.string.compass_title), onBack = onBack) {
        if (!available) {
            Text(stringResource(R.string.compass_unavailable), style = MaterialTheme.typography.bodyLarge)
            return@ToolScreen
        }
        if (accuracy <= SensorManager.SENSOR_STATUS_ACCURACY_LOW) {
            Card(colors = CardDefaults.cardColors(containerColor = tools.container, contentColor = tools.onContainer)) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.ScreenRotation, contentDescription = null)
                    Spacer(Modifier.width(12.dp))
                    Text(stringResource(R.string.compass_calibrate))
                }
            }
        }
        val heading = azimuth.roundToInt() % 360
        Text(
            "$heading° ${dirs[Compass.directionIndex(azimuth)]}",
            fontSize = 44.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
        )
        Box(Modifier.size(290.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.size(280.dp)) {
                val r = size.minDimension / 2
                drawCircle(dialColor, r)
                drawCircle(tools.accent, r, style = Stroke(4.dp.toPx()))
                // Fixed heading marker at the top.
                drawLine(onSurface, Offset(center.x, 0f), Offset(center.x, 28.dp.toPx()), 6.dp.toPx())
                rotate(-azimuth) {
                    for (deg in 0 until 360 step 30) {
                        rotate(deg.toFloat()) {
                            drawLine(onSurface, Offset(center.x, 12.dp.toPx()), Offset(center.x, 26.dp.toPx()), 2.dp.toPx())
                        }
                    }
                    // Needle: accent half points north (red stays reserved for 112).
                    val needle = Path().apply {
                        moveTo(center.x, center.y - r * 0.7f); lineTo(center.x - 14.dp.toPx(), center.y); lineTo(center.x + 14.dp.toPx(), center.y); close()
                    }
                    drawPath(needle, tools.accent)
                    val south = Path().apply {
                        moveTo(center.x, center.y + r * 0.7f); lineTo(center.x - 14.dp.toPx(), center.y); lineTo(center.x + 14.dp.toPx(), center.y); close()
                    }
                    drawPath(south, onSurface.copy(alpha = 0.6f))
                }
            }
        }
        Text(stringResource(R.string.compass_magnetic), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun LevelScreen(onBack: () -> Unit) {
    var x by remember { mutableFloatStateOf(0f) }
    var y by remember { mutableFloatStateOf(0f) }
    val available = rememberSensor(Sensor.TYPE_ACCELEROMETER, onEvent = { e ->
        x = x + 0.2f * (e.values[0] - x)
        y = y + 0.2f * (e.values[1] - y)
    })
    val tools = sectionColors(Section.TOOLS)
    val dial = MaterialTheme.colorScheme.surfaceContainerHigh
    val line = MaterialTheme.colorScheme.onSurfaceVariant

    ToolScreen(title = stringResource(R.string.level_title), onBack = onBack) {
        if (!available) {
            Text(stringResource(R.string.level_unavailable), style = MaterialTheme.typography.bodyLarge)
            return@ToolScreen
        }
        // Tilt angles in degrees from gravity components.
        val g = sqrt(x * x + y * y + 9.81f * 9.81f)
        val angleX = Math.toDegrees(atan2(x.toDouble(), g.toDouble())).toFloat()
        val angleY = Math.toDegrees(atan2(y.toDouble(), g.toDouble())).toFloat()
        val level = abs(angleX) < 1f && abs(angleY) < 1f
        Text(
            if (level) "✓ " + stringResource(R.string.level_ok) else "%.1f°  /  %.1f°".format(angleX, angleY),
            fontSize = 40.sp,
            fontWeight = FontWeight.Bold,
            color = if (level) tools.accent else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
        )
        Canvas(Modifier.size(280.dp)) {
            val r = size.minDimension / 2
            drawCircle(dial, r)
            drawCircle(line, r * 0.15f, style = Stroke(2.dp.toPx()))
            drawLine(line, Offset(0f, center.y), Offset(size.width, center.y), 1.dp.toPx())
            drawLine(line, Offset(center.x, 0f), Offset(center.x, size.height), 1.dp.toPx())
            // Bubble moves opposite to the tilt, like a real level.
            val max = r * 0.85f
            val bx = (-x / 9.81f * max * 2).coerceIn(-max, max)
            val by = (y / 9.81f * max * 2).coerceIn(-max, max)
            drawCircle(tools.accent, r * 0.13f, Offset(center.x + bx, center.y + by))
            drawCircle(Color.Black.copy(alpha = 0.3f), r * 0.13f, Offset(center.x + bx, center.y + by), style = Stroke(2.dp.toPx()))
        }
        Text(stringResource(R.string.level_hint), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.fillMaxWidth())
    }
}
