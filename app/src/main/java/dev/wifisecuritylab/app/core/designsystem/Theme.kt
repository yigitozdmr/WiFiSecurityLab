package dev.wifisecuritylab.app.core.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

internal val LightColors = lightColorScheme(
    primary = Color(0xFF2457E6),
    onPrimary = Color(0xFFFFFFFF),
    secondary = Color(0xFF12338F),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFDFE7FF),
    onSecondaryContainer = Color(0xFF12338F),
    tertiary = Color(0xFFA65300),
    background = Color(0xFFF5F7FC),
    onBackground = Color(0xFF141B2B),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF141B2B),
    onSurfaceVariant = Color(0xFF5B657C),
    surfaceVariant = Color(0xFFE3E8F2),
    surfaceContainer = Color(0xFFFFFFFF),
    surfaceContainerHigh = Color(0xFFFFFFFF),
    surfaceContainerHighest = Color(0xFFE3E8F2),
    outline = Color(0xFF7A849B),
    outlineVariant = Color(0xFFE3E8F2),
)

internal val DarkColors = darkColorScheme(
    primary = Color(0xFF9DB8FF),
    onPrimary = Color(0xFF0B245F),
    secondary = Color(0xFFDCE6FF),
    onSecondary = Color(0xFF0B245F),
    secondaryContainer = Color(0xFF26365F),
    onSecondaryContainer = Color(0xFFDCE6FF),
    tertiary = Color(0xFFFFC27A),
    background = Color(0xFF0F1420),
    onBackground = Color(0xFFEFF3FB),
    surface = Color(0xFF1A2132),
    onSurface = Color(0xFFEFF3FB),
    onSurfaceVariant = Color(0xFFA9B4CA),
    surfaceVariant = Color(0xFF2A3347),
    surfaceContainer = Color(0xFF1A2132),
    surfaceContainerHigh = Color(0xFF1A2132),
    surfaceContainerHighest = Color(0xFF2A3347),
    outline = Color(0xFF7C88A3),
    outlineVariant = Color(0xFF2A3347),
)

/** Result colours that Material has no role for. Always shown together with an icon and words. */
@Immutable
data class StatusColors(
    val good: Color,
    val goodContainer: Color,
    val warn: Color,
    val warnContainer: Color,
    val warnDisc: Color,
)

internal val LightStatus = StatusColors(
    good = Color(0xFF0E6B4B),
    goodContainer = Color(0xFFD6F3E6),
    warn = Color(0xFFA65300),
    warnContainer = Color(0xFFFFE7CC),
    warnDisc = Color(0xFFD96A00),
)

internal val DarkStatus = StatusColors(
    good = Color(0xFF63DBA6),
    goodContainer = Color(0xFF153A2E),
    warn = Color(0xFFFFC27A),
    warnContainer = Color(0xFF44301A),
    warnDisc = Color(0xFFFFC27A),
)

val LocalStatusColors = staticCompositionLocalOf { LightStatus }

/** Follows the system setting. Keep the window colours in values and values-night in step. */
@Composable
fun LabTheme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalStatusColors provides if (dark) DarkStatus else LightStatus) {
        MaterialTheme(colorScheme = if (dark) DarkColors else LightColors, content = content)
    }
}
