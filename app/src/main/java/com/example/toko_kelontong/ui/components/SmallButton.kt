package com.example.toko_kelontong.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.toko_kelontong.ui.theme.LarisTheme

enum class SmallButtonStyle { Lime, Outline, Translucent, Ink }

@Composable
fun SmallButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: SmallButtonStyle = SmallButtonStyle.Lime,
    icon: ImageVector? = null,
    enabled: Boolean = true,
) {
    val colors = LarisTheme.colors
    val container = when (style) {
        SmallButtonStyle.Lime -> colors.accent
        SmallButtonStyle.Outline -> colors.card
        SmallButtonStyle.Translucent -> Color.White.copy(alpha = 0.55f)
        SmallButtonStyle.Ink -> colors.onAccent
    }
    val content = when (style) {
        SmallButtonStyle.Lime, SmallButtonStyle.Translucent -> colors.onAccent
        SmallButtonStyle.Outline -> colors.ink
        SmallButtonStyle.Ink -> Color(0xFFF6F5FA)
    }
    val iconTint = if (style == SmallButtonStyle.Ink) colors.accent else content
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(38.dp),
        shape = RoundedCornerShape(12.dp),
        color = container,
        contentColor = content,
        border = if (style == SmallButtonStyle.Outline) BorderStroke(1.5.dp, colors.line) else null,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (icon != null) Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(16.dp))
            Text(
                text,
                style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.5.sp, fontWeight = FontWeight.ExtraBold),
                maxLines = 1,
            )
        }
    }
}
