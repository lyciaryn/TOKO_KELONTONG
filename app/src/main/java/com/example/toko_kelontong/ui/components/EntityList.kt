package com.example.toko_kelontong.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.toko_kelontong.ui.theme.LarisTheme
import com.example.toko_kelontong.ui.theme.softShadow

@Composable
fun ListHeader(countText: String, actionText: String?, onAction: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            countText,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 2.dp),
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.5.sp),
            color = LarisTheme.colors.ink3,
        )
        if (actionText != null) SmallButton(actionText, onAction, icon = Icons.Outlined.Add)
    }
}

@Composable
fun EntityRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    tone: Color,
    onEdit: (() -> Unit)?,
    onDelete: (() -> Unit)?,
) {
    val colors = LarisTheme.colors
    val shape = RoundedCornerShape(19.dp)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .softShadow(shape),
        shape = shape,
        color = colors.card,
    ) {
        Row(
            Modifier.padding(start = 10.dp, end = 12.dp, top = 10.dp, bottom = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .size(42.dp)
                    .background(tone, RoundedCornerShape(13.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = colors.onAccent, modifier = Modifier.size(20.dp))
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                    color = colors.ink3,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (onEdit != null) RowAction(Icons.Outlined.Edit, "Ubah $title", onEdit)
            if (onDelete != null) RowAction(Icons.Outlined.Delete, "Hapus $title", onDelete)
        }
    }
}

@Composable
private fun RowAction(icon: ImageVector, description: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier.size(36.dp),
        shape = RoundedCornerShape(12.dp),
        color = LarisTheme.colors.paper,
        contentColor = LarisTheme.colors.ink,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = description, modifier = Modifier.size(17.dp))
        }
    }
}
