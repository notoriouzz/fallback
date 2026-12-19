package io.github.notoriouzz.fallback.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color

// Custom, fixed color scheme. Dynamic color (Material You) is intentionally off
// so the app looks the same everywhere. Primary is a deep teal.
private val LightColors = lightColorScheme(
    primary = Color(0xFF1F5F5B),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFB2DFDB),
    onPrimaryContainer = Color(0xFF00332F),
    secondary = Color(0xFF59665F),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFDCE5DE),
    onSecondaryContainer = Color(0xFF161D19),
    tertiary = Color(0xFF456179),
    onTertiary = Color(0xFFFFFFFF),
    background = Color(0xFFFBFDF9),
    onBackground = Color(0xFF191C1B),
    surface = Color(0xFFFBFDF9),
    onSurface = Color(0xFF191C1B),
    surfaceVariant = Color(0xFFDCE5DE),
    onSurfaceVariant = Color(0xFF404944),
    outline = Color(0xFF707974),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF4F7F3),
    surfaceContainer = Color(0xFFEEF2EE),
    surfaceContainerHigh = Color(0xFFE8ECE8),
    surfaceContainerHighest = Color(0xFFE1E6E1),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF7FD1C5),
    onPrimary = Color(0xFF00332F),
    primaryContainer = Color(0xFF004B46),
    onPrimaryContainer = Color(0xFF9CF0E4),
    secondary = Color(0xFFBCC9C0),
    onSecondary = Color(0xFF272F2A),
    secondaryContainer = Color(0xFF3D453F),
    onSecondaryContainer = Color(0xFFD8E5DC),
    tertiary = Color(0xFFAFC9DE),
    onTertiary = Color(0xFF163143),
    background = Color(0xFF111312),
    onBackground = Color(0xFFE2E3E0),
    surface = Color(0xFF111312),
    onSurface = Color(0xFFE2E3E0),
    surfaceVariant = Color(0xFF404944),
    onSurfaceVariant = Color(0xFFC0C9C1),
    outline = Color(0xFF8A938C),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    surfaceContainerLowest = Color(0xFF0C0F0E),
    surfaceContainerLow = Color(0xFF191C1B),
    surfaceContainer = Color(0xFF1D201F),
    surfaceContainerHigh = Color(0xFF272B29),
    surfaceContainerHighest = Color(0xFF323634),
)

@Composable
fun FallbackTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors
    CompositionLocalProvider(LocalDarkTheme provides darkTheme) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
