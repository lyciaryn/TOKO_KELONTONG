package com.example.toko_kelontong.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp

enum class Elevation(val blur: Dp, val spread: Dp, val offsetY: Dp, val alpha: Float) {
    Card(blur = 20.dp, spread = (-4).dp, offsetY = 6.dp, alpha = 0.07f),
    Floating(blur = 36.dp, spread = (-6).dp, offsetY = 14.dp, alpha = 0.16f),
    Primary(blur = 22.dp, spread = (-6).dp, offsetY = 12.dp, alpha = 0.40f),
}

@Composable
fun Modifier.softShadow(shape: Shape, elevation: Elevation = Elevation.Card): Modifier {
    val strength = LarisTheme.colors.shadowStrength
    return dropShadow(
        shape = shape,
        shadow = Shadow(
            radius = elevation.blur,
            spread = elevation.spread,
            offset = DpOffset(0.dp, elevation.offsetY),
            color = Color.Black.copy(alpha = (elevation.alpha * strength).coerceAtMost(1f)),
        ),
    )
}
