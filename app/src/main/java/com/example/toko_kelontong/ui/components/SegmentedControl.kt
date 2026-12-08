package com.example.toko_kelontong.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.toko_kelontong.ui.theme.LarisTheme
import com.example.toko_kelontong.ui.theme.softShadow

data class SegmentOption<T>(
    val value: T,
    val label: String,
    val icon: ImageVector? = null,
    /** Tampil pudar tapi tetap bisa diketuk, mis. metode bayar yang dimatikan pemilik (ketukan memunculkan alasannya). */
    val redup: Boolean = false,
)

@Composable
fun <T> SegmentedControl(
    options: List<SegmentOption<T>>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    /** Versi kecil (".seg.sm"), mis. pilihan "7 hari / 30 hari" di kartu grafik Beranda. */
    compact: Boolean = false,
) {
    Row(
        modifier = modifier
            .then(if (compact) Modifier else Modifier.fillMaxWidth())
            .background(LarisTheme.colors.track, MaterialTheme.shapes.medium)
            .padding(4.dp)
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        options.forEach { option ->
            Segment(
                option = option,
                selected = option.value == selected,
                onClick = { onSelect(option.value) },
                compact = compact,
                modifier = if (compact) Modifier else Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun <T> Segment(
    option: SegmentOption<T>,
    selected: Boolean,
    onClick: () -> Unit,
    compact: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = LarisTheme.colors
    val shape = MaterialTheme.shapes.small
    Surface(
        selected = selected,
        onClick = onClick,
        modifier = modifier
            .alpha(if (option.redup) 0.45f else 1f)
            .height(if (compact) 32.dp else 44.dp)
            .then(if (selected) Modifier.softShadow(shape) else Modifier),
        shape = shape,
        color = if (selected) colors.segmentOn else Color.Transparent,
        contentColor = if (selected) colors.ink else colors.ink2,
    ) {
        Row(
            modifier = if (compact) Modifier.padding(horizontal = 12.dp) else Modifier,
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            option.icon?.let { Icon(it, null, Modifier.size(18.dp)) }
            Text(option.label, style = MaterialTheme.typography.labelMedium, maxLines = 1)
        }
    }
}
