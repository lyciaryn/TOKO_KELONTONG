package com.example.toko_kelontong.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.toko_kelontong.ui.theme.LarisTheme

@Composable
fun FieldFrame(
    label: String?,
    modifier: Modifier = Modifier,
    error: String? = null,
    hint: String? = null,
    labelAction: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val colors = LarisTheme.colors
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(7.dp)) {
        if (label != null) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(label, Modifier.weight(1f), style = MaterialTheme.typography.labelMedium, color = colors.ink2)
                labelAction?.invoke()
            }
        }
        content()
        when {
            error != null -> FieldError(error)
            hint != null -> Text(hint, style = MaterialTheme.typography.bodySmall, color = colors.ink3)
        }
    }
}

@Composable
fun FieldLink(text: String, onClick: () -> Unit, icon: ImageVector? = null, modifier: Modifier = Modifier) {
    val colors = LarisTheme.colors
    Row(
        modifier = modifier.clickable(role = Role.Button, onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = colors.ink, modifier = Modifier.size(13.dp))
        }
        Text(
            text,
            modifier = Modifier.drawBehind {
                val thickness = 3.dp.toPx()
                drawRect(
                    color = colors.accent,
                    topLeft = Offset(0f, size.height - thickness),
                    size = Size(size.width, thickness),
                )
            },
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
            color = colors.ink,
        )
    }
}

@Composable
fun FieldError(message: String, modifier: Modifier = Modifier) {
    val colors = LarisTheme.colors
    Row(
        modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Icon(Icons.Outlined.ErrorOutline, contentDescription = null, tint = colors.danger, modifier = Modifier.size(14.dp))
        Text(message, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = colors.danger)
    }
}

@Composable
fun PickerBox(
    text: String?,
    placeholder: String,
    trailingIcon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    hasError: Boolean = false,
    enabled: Boolean = true,
) {
    val colors = LarisTheme.colors
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 54.dp),
        shape = MaterialTheme.shapes.medium,
        color = if (enabled) colors.card else colors.track,
        border = BorderStroke(1.dp, if (hasError) colors.danger else colors.line),
    ) {
        Row(
            Modifier.padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text ?: placeholder,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                color = if (text == null) colors.ink3 else colors.ink,
                maxLines = 1,
            )
            Icon(trailingIcon, contentDescription = null, tint = colors.ink3, modifier = Modifier.size(20.dp))
        }
    }
}

fun Modifier.focusRing(
    active: Boolean,
    color: Color,
    cornerRadius: Dp = 16.dp,
    thickness: Dp = 4.dp,
): Modifier = if (!active) this else drawBehind {
    val tebal = thickness.toPx()
    val radius = cornerRadius.toPx() + tebal
    drawRoundRect(
        color = color,
        topLeft = Offset(-tebal, -tebal),
        size = Size(size.width + tebal * 2, size.height + tebal * 2),
        cornerRadius = CornerRadius(radius, radius),
    )
}
