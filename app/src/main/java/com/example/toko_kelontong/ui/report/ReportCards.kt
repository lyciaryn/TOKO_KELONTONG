package com.example.toko_kelontong.ui.report

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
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
import com.example.toko_kelontong.ui.theme.softShadow

@Composable
fun ReportCard(
    modifier: Modifier = Modifier,
    color: Color = LarisTheme.colors.card,
    elevated: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(22.dp)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .then(if (elevated) Modifier.softShadow(shape) else Modifier),
        shape = shape,
        color = color,
        contentColor = LarisTheme.colors.ink,
    ) {
        Column(Modifier.padding(16.dp), content = content)
    }
}

@Composable
fun CardHeader(
    title: String,
    subtitle: String? = null,
    titleColor: Color = LarisTheme.colors.ink,
    subtitleColor: Color = LarisTheme.colors.ink2,
    trailing: @Composable RowScope.() -> Unit = {},
) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp, fontWeight = FontWeight.ExtraBold),
                color = titleColor,
            )
            if (subtitle != null) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp), color = subtitleColor)
            }
        }
        trailing()
    }
}

@Composable
fun FileChip(
    icon: ImageVector,
    title: String,
    subtitle: String,
    iconColor: Color = LarisTheme.colors.sage,
    footer: @Composable ColumnScope.() -> Unit = {},
) {
    val colors = LarisTheme.colors
    val shape = RoundedCornerShape(18.dp)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .softShadow(shape),
        shape = shape,
        color = colors.card,
        contentColor = colors.ink,
    ) {
        Row(
            Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .size(42.dp)
                    .background(iconColor, RoundedCornerShape(13.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = colors.onAccent, modifier = Modifier.size(20.dp))
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(subtitle, style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp), color = colors.ink3)
                footer()
            }
        }
    }
}
