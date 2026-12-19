package com.example.toko_kelontong.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf

val LocalDarkTheme = staticCompositionLocalOf { false }

object FavrTheme {
    val colors: FavrColors
        @Composable @ReadOnlyComposable get() = LocalFavrColors.current
}

private fun FavrColors.toColorScheme(base: ColorScheme): ColorScheme = base.copy(
    primary = primary,
    onPrimary = paper,
    primaryContainer = accent,
    onPrimaryContainer = onAccent,
    secondary = primary,
    onSecondary = paper,
    secondaryContainer = accent,
    onSecondaryContainer = onAccent,
    background = paper,
    onBackground = ink,
    surface = paper,
    onSurface = ink,
    surfaceVariant = track,
    onSurfaceVariant = ink2,
    surfaceContainerLowest = card,
    surfaceContainerLow = card,
    surfaceContainer = card,
    surfaceContainerHigh = card,
    surfaceContainerHighest = card,
    outline = line,
    outlineVariant = line,
    error = danger,
    errorContainer = dangerSoft,
    onErrorContainer = danger,
)

@Composable
fun TokoKelontongTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colors = if (darkTheme) DarkFavrColors else LightFavrColors
    val baseScheme = if (darkTheme) darkColorScheme() else lightColorScheme()

    CompositionLocalProvider(
        LocalFavrColors provides colors,
        LocalDarkTheme provides darkTheme,
    ) {
        MaterialTheme(
            colorScheme = colors.toColorScheme(baseScheme),
            typography = FavrTypography,
            shapes = FavrShapes,
            content = content,
        )
    }
}
