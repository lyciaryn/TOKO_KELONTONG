package com.example.toko_kelontong.ui.components

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.drawBehind
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.toko_kelontong.ui.theme.LarisTheme

@Composable
fun ImageUploader(
    model: Any?,
    onPick: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
    title: String = "Unggah foto",
    hint: String = "JPG atau PNG, maksimal 2 MB",
    error: String? = null,
) {
    val colors = LarisTheme.colors
    FieldFrame(label = null, modifier = modifier, error = error) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(178.dp),
            shape = MaterialTheme.shapes.large,
            color = colors.card,
            border = BorderStroke(2.dp, if (error != null) colors.danger else colors.line),
        ) {
            if (model == null) {
                EmptyUploader(title, hint, onPick)
            } else {
                Box(Modifier.fillMaxSize().clip(MaterialTheme.shapes.large)) {
                    AsyncImage(
                        model = model,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Row(
                        Modifier
                            .align(Alignment.BottomEnd)
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        UploaderAction("Ganti foto", Icons.Outlined.Image, onPick)
                        UploaderAction(null, Icons.Outlined.Delete, onRemove)
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyUploader(title: String, hint: String, onPick: () -> Unit) {
    val colors = LarisTheme.colors
    Surface(onClick = onPick, color = colors.card) {
        Column(
            Modifier
                .fillMaxSize()
                .diagonalStripes(colors.track),
            verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(colors.primary),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Outlined.PhotoCamera, contentDescription = null, tint = colors.primaryIcon)
            }
            Text(title, style = MaterialTheme.typography.titleMedium, color = colors.ink)
            Text(hint, style = MaterialTheme.typography.bodySmall, color = colors.ink3, textAlign = TextAlign.Center)
        }
    }
}

private fun Modifier.diagonalStripes(color: Color, band: Dp = 14.dp): Modifier = drawBehind {
    val width = band.toPx()
    val period = width * 2 * SQRT_TWO
    var start = width * SQRT_TWO
    while (start < size.width + size.height) {
        val end = start + width * SQRT_TWO
        val stripe = Path().apply {
            moveTo(start, 0f)
            lineTo(end, 0f)
            lineTo(end - size.height, size.height)
            lineTo(start - size.height, size.height)
            close()
        }
        drawPath(stripe, color)
        start += period
    }
}

private const val SQRT_TWO = 1.4142135f

@Composable
private fun UploaderAction(label: String?, icon: ImageVector, onClick: () -> Unit) {
    val colors = LarisTheme.colors
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.small,
        color = colors.card,
        contentColor = colors.ink,
    ) {
        Row(
            Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(icon, contentDescription = label ?: "Hapus foto", modifier = Modifier.size(16.dp))
            if (label != null) {
                Text(label, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold))
            }
        }
    }
}
