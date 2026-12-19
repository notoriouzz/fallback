package io.github.notoriouzz.fallback.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// The only red in the app: reserved for the 112 button.
val EmergencyRed = Color(0xFFC62828)

/** Calm accent per app section (docs/DESIGN_SPEC.md §2). All pairs meet WCAG AA. */
enum class Section { EMERGENCY, TOOLS, HEALTH, CATEGORIES, PREPARED }

data class SectionColors(val accent: Color, val container: Color, val onContainer: Color)

val LocalDarkTheme = staticCompositionLocalOf { false }

@Composable
@ReadOnlyComposable
fun sectionColors(section: Section): SectionColors {
    val dark = LocalDarkTheme.current
    return when (section) {
        Section.EMERGENCY -> if (dark) SectionColors(Color(0xFFFFB870), Color(0xFF5A3200), Color(0xFFFFDDB8))
        else SectionColors(Color(0xFF8A4B00), Color(0xFFFFE3C2), Color(0xFF4A2500))
        Section.TOOLS -> if (dark) SectionColors(Color(0xFF9CC3EC), Color(0xFF1C3A5A), Color(0xFFD6E4F5))
        else SectionColors(Color(0xFF2F5D8A), Color(0xFFD6E4F5), Color(0xFF0F2B47))
        Section.HEALTH -> if (dark) SectionColors(Color(0xFFA5D29A), Color(0xFF25432A), Color(0xFFD2EBC8))
        else SectionColors(Color(0xFF3F6B3A), Color(0xFFDCEBD3), Color(0xFF15301A))
        Section.CATEGORIES -> if (dark) SectionColors(Color(0xFF7FD1C5), Color(0xFF004B46), Color(0xFF9CF0E4))
        else SectionColors(Color(0xFF1F5F5B), Color(0xFFB2DFDB), Color(0xFF00332F))
        Section.PREPARED -> if (dark) SectionColors(Color(0xFFE2C48F), Color(0xFF4A3A1C), Color(0xFFF2E2C4))
        else SectionColors(Color(0xFF7A5C2E), Color(0xFFEFE3CC), Color(0xFF3A2A0E))
    }
}

/** Evidence grade badge colors (white text on all three). */
val EvidenceA = Color(0xFF1E6B3A)
val EvidenceB = Color(0xFF2F5D8A)
val EvidenceC = Color(0xFF5F6368)
