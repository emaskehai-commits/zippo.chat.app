package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

enum class ThemeMode {
    SYSTEM,
    DARK,
    LIGHT
}

@Immutable
data class ZippoExtendedColors(
    val storyRingBrush: Brush,
    val subtleDivider: Color,
    val heartRed: Color,
    val verifiedBlue: Color,
    val elevatedSurface: Color,
    val mutedText: Color,
    val isDark: Boolean
)

val LocalZippoColors = staticCompositionLocalOf {
    ZippoExtendedColors(
        storyRingBrush = Brush.linearGradient(listOf(ZippoAmber, ZippoCoral, ZippoMagenta)),
        subtleDivider = DarkOutline,
        heartRed = ZippoHeartRed,
        verifiedBlue = ZippoVerifiedBlue,
        elevatedSurface = DarkSurfaceElevated,
        mutedText = DarkTextSecondary,
        isDark = true
    )
}

private val ZippoDarkColorScheme = darkColorScheme(
    primary = ZippoCoral,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF3B1221),
    onPrimaryContainer = Color(0xFFFFD9E0),
    secondary = ZippoAmber,
    onSecondary = Color(0xFF1A1000),
    secondaryContainer = Color(0xFF332100),
    onSecondaryContainer = Color(0xFFFFDDB3),
    tertiary = ZippoMagenta,
    onTertiary = Color.White,
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkOutline,
    outlineVariant = Color(0xFF1F1F2B)
)

private val ZippoLightColorScheme = lightColorScheme(
    primary = ZippoCoral,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFECEF),
    onPrimaryContainer = Color(0xFF4D0014),
    secondary = ZippoAmber,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFF0DB),
    onSecondaryContainer = Color(0xFF3D2200),
    tertiary = ZippoMagenta,
    onTertiary = Color.White,
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightTextSecondary,
    outline = LightOutline,
    outlineVariant = Color(0xFFECECF4)
)

@Composable
fun ZippoTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }

    val colorScheme = if (isDark) ZippoDarkColorScheme else ZippoLightColorScheme
    val extendedColors = ZippoExtendedColors(
        storyRingBrush = Brush.linearGradient(listOf(ZippoAmber, ZippoCoral, ZippoMagenta)),
        subtleDivider = if (isDark) DarkOutline else LightOutline,
        heartRed = ZippoHeartRed,
        verifiedBlue = ZippoVerifiedBlue,
        elevatedSurface = if (isDark) DarkSurfaceElevated else LightSurfaceElevated,
        mutedText = if (isDark) DarkTextSecondary else LightTextSecondary,
        isDark = isDark
    )

    CompositionLocalProvider(LocalZippoColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = ZippoTypography,
            content = content
        )
    }
}
