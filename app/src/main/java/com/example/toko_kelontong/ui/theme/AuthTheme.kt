package com.example.toko_kelontong.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Surface
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

private val AuthLightColors = lightColorScheme(
    primary = Color(0xFF2E7D32),
    secondary = Color(0xFFEF6C00),
)

private val AuthDarkColors = darkColorScheme(
    primary = Color(0xFF81C784),
    secondary = Color(0xFFFFB74D),
)

@Composable
fun AuthTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) AuthDarkColors else AuthLightColors,
        typography = Typography(),
        shapes = Shapes(),
    ) {
        Surface(modifier = Modifier.fillMaxSize(), content = content)
    }
}
