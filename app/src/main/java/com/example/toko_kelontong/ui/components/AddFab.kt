package com.example.toko_kelontong.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.toko_kelontong.ui.theme.Elevation
import com.example.toko_kelontong.ui.theme.LarisDimens
import com.example.toko_kelontong.ui.theme.LarisIcons
import com.example.toko_kelontong.ui.theme.LarisTheme
import com.example.toko_kelontong.ui.theme.softShadow

@Composable
fun BoxScope.AddFab(
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    /** Label di samping ikon (".fab" di prototype, mis. "+ Produk"). Kosong = tombol kotak ikon saja. */
    label: String? = null,
) {
    val colors = LarisTheme.colors
    val shape = RoundedCornerShape(19.dp)
    Surface(
        onClick = onClick,
        modifier = modifier
            .align(Alignment.BottomEnd)
            .padding(end = LarisDimens.screenPadding, bottom = LocalScreenBottomInset.current - FAB_LIFT_OFFSET)
            .height(54.dp)
            .then(if (label == null) Modifier.width(54.dp) else Modifier)
            .softShadow(shape, Elevation.Floating),
        shape = shape,
        color = colors.primary,
        contentColor = colors.primaryIcon,
    ) {
        if (label == null) {
            Icon(LarisIcons.Plus, contentDescription, modifier = Modifier.padding(15.dp))
        } else {
            Row(
                Modifier.padding(start = 16.dp, end = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(LarisIcons.Plus, contentDescription, Modifier.size(20.dp), tint = colors.primaryIcon)
                Text(label, color = colors.paper, style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp, fontWeight = FontWeight.ExtraBold))
            }
        }
    }
}

private val FAB_LIFT_OFFSET = 12.dp
