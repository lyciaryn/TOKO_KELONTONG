package com.example.toko_kelontong.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.toko_kelontong.ui.theme.LarisTheme

enum class PillTone { Positive, Warning, Critical, Neutral, Strong }

@Composable
fun StatusPill(text: String, tone: PillTone, modifier: Modifier = Modifier) {
    val colors = LarisTheme.colors
    val (container, content) = when (tone) {
        PillTone.Positive -> colors.sage to colors.onSage
        PillTone.Warning -> colors.accent to colors.onLime
        PillTone.Critical -> colors.dangerSoft to colors.danger
        PillTone.Neutral -> colors.mist to colors.onAccent
        PillTone.Strong -> colors.primary to colors.primaryIcon
    }
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.extraSmall,
        color = container,
        contentColor = content,
    ) {
        Text(
            text,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
        )
    }
}
