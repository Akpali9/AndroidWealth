package com.goalgetter.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Color Palette
val PrimaryLight = Color(0xFF3B82F6)
val PrimaryDark = Color(0xFF60A5FA)

val SecondaryLight = Color(0xFF10B981)
val SecondaryDark = Color(0xFF34D399)

val TertiaryLight = Color(0xFFF59E0B)
val TertiaryDark = Color(0xFFFCD34D)

val ErrorLight = Color(0xFFEF4444)
val ErrorDark = Color(0xFFFCA5A5)

val SurfaceLight = Color(0xFFFFFFFF)
val SurfaceDark = Color(0xFF1F2937)

val BackgroundLight = Color(0xFFF9FAFB)
val BackgroundDark = Color(0xFF111827)

val OutlineLight = Color(0xFFD1D5DB)
val OutlineDark = Color(0xFF4B5563)

private val LightColors = lightColorScheme(
    primary = PrimaryLight,
    secondary = SecondaryLight,
    tertiary = TertiaryLight,
    error = ErrorLight,
    surface = SurfaceLight,
    background = BackgroundLight,
    outline = OutlineLight
)

private val DarkColors = darkColorScheme(
    primary = PrimaryDark,
    secondary = SecondaryDark,
    tertiary = TertiaryDark,
    error = ErrorDark,
    surface = SurfaceDark,
    background = BackgroundDark,
    outline = OutlineDark
)

@Composable
fun GoalGetterTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        darkTheme -> DarkColors
        else -> LightColors
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
