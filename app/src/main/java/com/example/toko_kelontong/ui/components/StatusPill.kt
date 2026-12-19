package com.example.toko_kelontong.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.background
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.example.toko_kelontong.ui.theme.LarisTheme

enum class PillTone { Positive, Warning, Critical, Neutral, Strong }

@Composable
fun StatusPill(
    text: String,
    tone: PillTone,
    modifier: Modifier = Modifier,
    /** true = pil sedikit timbul (bayangan dalam atas-bawah), dipakai di kartu 3D. */
    timbul: Boolean = false,
) {
    val colors = LarisTheme.colors
    val (container, content) = when (tone) {
        PillTone.Positive -> colors.sage to colors.onSage
        PillTone.Warning -> colors.accent to colors.onLime
        PillTone.Critical -> colors.dangerSoft to colors.danger
        PillTone.Neutral -> colors.mist to colors.onAccent
        PillTone.Strong -> colors.primary to colors.primaryIcon
    }
    val bentuk = MaterialTheme.shapes.extraSmall
    Text(
        text,
        style = MaterialTheme.typography.labelSmall,
        color = content,
        modifier = modifier
            .clip(bentuk)
            .background(container)
            .then(
                if (timbul) {
                    Modifier
                        .innerShadow(bentuk, Shadow(radius = 0.dp, offset = DpOffset(0.dp, (-2).dp), color = Color(0x17212121)))
                        .innerShadow(bentuk, Shadow(radius = 0.dp, offset = DpOffset(0.dp, 1.dp), color = Color.White.copy(alpha = 0.45f)))
                } else Modifier,
            )
            .padding(horizontal = 9.dp, vertical = 5.dp),
    )
}
